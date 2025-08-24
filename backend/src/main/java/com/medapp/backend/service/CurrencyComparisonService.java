package com.medapp.backend.service;

import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.entity.CurrencyComparisonEntity;
import com.medapp.backend.entity.ProviderRateEntity;
import com.medapp.backend.mapper.CurrencyComparisonMapper;
import com.medapp.backend.repository.CurrencyComparisonRepository;
import com.medapp.backend.service.strategy.comparison.ScrapingComparisonStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyComparisonService {

    private final List<ScrapingComparisonStrategy> scrapingStrategies;
    private final CurrencyComparisonRepository comparisonRepository;
    private final CurrencyComparisonMapper currencyComparisonMapper;

    @Cacheable(value = "currencyComparison", key = "#request.amount + '-' + #request.sourceCurrency + '-' + #request.targetCurrency")
    public List<ProviderComparisonResult> getAllComparisons(CurrencyComparisonRequest request) {
        log.info("Getting currency comparison for {} {} to {}",
                request.getAmount(), request.getSourceCurrency(), request.getTargetCurrency());

        List<ProviderComparisonResult> databaseResults = getFromDatabase(request);

        if (!databaseResults.isEmpty()) {
            log.info("Returning database results for {} {} to {}",
                    request.getAmount(), request.getSourceCurrency(), request.getTargetCurrency());
            return databaseResults;
        }

        log.info("No database data found, scraping live data for {} {} to {}",
                request.getAmount(), request.getSourceCurrency(), request.getTargetCurrency());
        List<ProviderComparisonResult> liveResults = scrapeLiveData(request);

        if (!liveResults.isEmpty()) {
            saveAmountData(request, liveResults);
        }

        return liveResults;
    }

    private List<ProviderComparisonResult> getFromDatabase(CurrencyComparisonRequest request) {
        try {
            List<CurrencyComparisonEntity> dataList = comparisonRepository.findValidComparisonByAmount(
                    request.getAmount(),
                    request.getSourceCurrency(),
                    request.getTargetCurrency(),
                    LocalDateTime.now());

            if (!dataList.isEmpty()) {
                CurrencyComparisonEntity data = dataList.getFirst();
                return currencyComparisonMapper.convertToDtoList(data, request.getAmount());
            }

            return new ArrayList<>();
        } catch (Exception e) {
            log.warn("Error retrieving from database: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    @Transactional
    public void saveAmountData(CurrencyComparisonRequest request, List<ProviderComparisonResult> results) {
        saveAmountData(request, results, false);
    }

    @Transactional
    public void saveAmountData(CurrencyComparisonRequest request, List<ProviderComparisonResult> results,
            boolean isStandardAmount) {
        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime expiresAt = now.plusHours(1);

            List<CurrencyComparisonEntity> existingDataList = comparisonRepository.findValidComparisonByAmount(
                    request.getAmount(),
                    request.getSourceCurrency(),
                    request.getTargetCurrency(),
                    now);

            CurrencyComparisonEntity data;

            if (!existingDataList.isEmpty()) {
                data = existingDataList.getFirst();
                data.setExpiresAt(expiresAt);
                data.setUpdatedAt(now);
                data.setIsStandardAmount(isStandardAmount);

                if (data.getProviderRates() != null) {
                    data.getProviderRates().clear();
                }

                List<ProviderRateEntity> newEntities = new ArrayList<>();
                for (ProviderComparisonResult result : results) {
                    ProviderRateEntity entity = ProviderRateEntity.builder()
                            .currencyComparison(data)
                            .provider(result.getProvider())
                            .rate(result.getRate())
                            .fee(result.getFee())
                            .logoUrl(result.getLogoUrl())
                            .build();
                    newEntities.add(entity);
                }

                if (data.getProviderRates() == null) {
                    data.setProviderRates(new ArrayList<>());
                }
                data.getProviderRates().addAll(newEntities);

            } else {
                data = CurrencyComparisonEntity.builder()
                        .amount(request.getAmount())
                        .isStandardAmount(isStandardAmount)
                        .sourceCurrency(request.getSourceCurrency())
                        .targetCurrency(request.getTargetCurrency())
                        .expiresAt(expiresAt)
                        .isActive(true)
                        .build();

                List<ProviderRateEntity> entities = currencyComparisonMapper.convertToEntityList(results, data);
                data.setProviderRates(entities);
            }

            comparisonRepository.save(data);
            log.debug("Saved/updated data for amount {} ({}-{}) with {} provider rates",
                    request.getAmount(), request.getSourceCurrency(), request.getTargetCurrency(),
                    data.getProviderRates().size());

        } catch (Exception e) {
            log.error("Error saving/updating data for amount {} ({}-{}): {}",
                    request.getAmount(), request.getSourceCurrency(),
                    request.getTargetCurrency(), e.getMessage(), e);
        }
    }

    public List<ProviderComparisonResult> scrapeLiveData(CurrencyComparisonRequest request) {
        long startTime = System.currentTimeMillis();

        List<CompletableFuture<List<ProviderComparisonResult>>> futures = scrapingStrategies.stream()
                .filter(strategy -> strategy.supportsCurrencies(request.getSourceCurrency(),
                        request.getTargetCurrency()))
                .map(strategy -> scrapeComparisonAsync(strategy, request))
                .toList();

        List<ProviderComparisonResult> allResults = collectResults(futures);

        var sortedResults = allResults.stream()
                .sorted(Comparator.comparing(ProviderComparisonResult::getRecipientGets).reversed())
                .toList();

        long endTime = System.currentTimeMillis();
        log.info("Retrieved {} live comparison results from {} strategies in {}ms",
                sortedResults.size(), scrapingStrategies.size(), (endTime - startTime));

        return sortedResults;
    }

    private List<ProviderComparisonResult> collectResults(
            List<CompletableFuture<List<ProviderComparisonResult>>> futures) {
        List<ProviderComparisonResult> allResults = new ArrayList<>();

        try {
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0]));
            allFutures.get(30, TimeUnit.SECONDS);

            for (CompletableFuture<List<ProviderComparisonResult>> future : futures) {
                List<ProviderComparisonResult> results = future.get();
                if (results != null) {
                    allResults.addAll(results);
                }
            }

        } catch (TimeoutException e) {
            log.warn("Timeout occurred while waiting for comparison tasks. Collecting partial results.");
            collectPartialResults(futures, allResults);
        } catch (Exception e) {
            log.error("Error in comparison task execution: {}", e.getMessage());
            collectPartialResults(futures, allResults);
        }

        return allResults;
    }

    private void collectPartialResults(
            List<CompletableFuture<List<ProviderComparisonResult>>> futures,
            List<ProviderComparisonResult> allResults) {

        for (CompletableFuture<List<ProviderComparisonResult>> future : futures) {
            if (future.isDone() && !future.isCompletedExceptionally()) {
                try {
                    List<ProviderComparisonResult> results = future.get();
                    if (results != null) {
                        allResults.addAll(results);
                    }
                } catch (Exception e) {
                    log.warn("Failed to get partial comparison result: {}", e.getMessage());
                }
            }
        }
    }

    @Async("scrapingTaskExecutor")
    public CompletableFuture<List<ProviderComparisonResult>> scrapeComparisonAsync(
            ScrapingComparisonStrategy strategy, CurrencyComparisonRequest request) {

        log.debug("Starting async comparison scraping for provider: {}", strategy.getProviderName());

        try {
            List<ProviderComparisonResult> results = strategy.scrapeComparison(
                    request.getAmount(),
                    request.getSourceCurrency(),
                    request.getTargetCurrency());

            log.debug("Completed async comparison scraping for provider: {}", strategy.getProviderName());
            return CompletableFuture.completedFuture(results);

        } catch (Exception e) {
            log.error("Error in async comparison scraping from strategy: {}", strategy.getProviderName(), e);
            return CompletableFuture.completedFuture(new ArrayList<>());
        }
    }

}
