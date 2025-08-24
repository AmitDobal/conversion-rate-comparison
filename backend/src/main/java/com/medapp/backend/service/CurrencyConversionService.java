package com.medapp.backend.service;

import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.service.strategy.conversion.ScrapingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyConversionService {

    private final List<ScrapingStrategy> scrapingStrategies;

    public List<ProviderComparisonResult> getAllConversions(CurrencyComparisonRequest request) {
        log.info("Getting currency conversion for {} {} to {}",
                request.getAmount(), request.getSourceCurrency(), request.getTargetCurrency());

        long startTime = System.currentTimeMillis();

        List<CompletableFuture<ProviderComparisonResult>> futures = scrapingStrategies.stream()
                .filter(strategy -> strategy.supportsCurrencies(request.getSourceCurrency(),
                        request.getTargetCurrency()))
                .map(strategy -> scrapeConversionAsync(strategy, request))
                .toList();

        List<ProviderComparisonResult> allResults = new ArrayList<>();
        try {
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture[0]));

            allFutures.get(30, TimeUnit.SECONDS);

            for (CompletableFuture<ProviderComparisonResult> future : futures) {
                try {
                    ProviderComparisonResult result = future.get();
                    if (result != null) {
                        allResults.add(result);
                    }
                } catch (Exception e) {
                    log.warn("Failed to get result from async scraping task: {}", e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("Error waiting for async scraping tasks to complete: {}", e.getMessage());

            for (CompletableFuture<ProviderComparisonResult> future : futures) {
                try {
                    if (future.isDone() && !future.isCompletedExceptionally()) {
                        ProviderComparisonResult result = future.get();
                        if (result != null) {
                            allResults.add(result);
                        }
                    }
                } catch (Exception ex) {
                    log.warn("Failed to get partial result: {}", ex.getMessage());
                }
            }
        }

        long endTime = System.currentTimeMillis();
        log.info("Retrieved {} conversion results from {} strategies in {}ms",
                allResults.size(), scrapingStrategies.size(), (endTime - startTime));

        return allResults;
    }

    @Async("scrapingTaskExecutor")
    public CompletableFuture<ProviderComparisonResult> scrapeConversionAsync(
            ScrapingStrategy strategy, CurrencyComparisonRequest request) {
        try {
            log.debug("Starting async scraping for provider: {}", strategy.getProviderName());

            ProviderComparisonResult result = strategy.scrapeConversion(
                    request.getAmount(),
                    request.getSourceCurrency(),
                    request.getTargetCurrency());

            log.debug("Completed async scraping for provider: {}", strategy.getProviderName());
            return CompletableFuture.completedFuture(result);

        } catch (Exception e) {
            log.error("Error in async scraping from strategy: {}", strategy.getProviderName(), e);
            return CompletableFuture.completedFuture(null);
        }
    }


    public ProviderComparisonResult getConversionByProvider(CurrencyComparisonRequest request) {
        log.info("Getting currency conversion from provider: {}", request.getProvider());

        ScrapingStrategy strategy = findStrategyByProvider(request.getProvider());
        if (strategy == null) {
            throw new IllegalArgumentException("Provider not supported: " + request.getProvider());
        }

        if (!strategy.supportsCurrencies(request.getSourceCurrency(), request.getTargetCurrency())) {
            throw new IllegalArgumentException("Provider " + request.getProvider() +
                    " does not support the currency pair: " + request.getSourceCurrency() +
                    " to " + request.getTargetCurrency());
        }

        return strategy.scrapeConversion(
                request.getAmount(),
                request.getSourceCurrency(),
                request.getTargetCurrency());
    }

    public List<String> getAvailableProviders() {
        return scrapingStrategies.stream()
                .map(ScrapingStrategy::getProviderName)
                .collect(Collectors.toList());
    }

    public Map<String, Boolean> getSupportedCurrencies(String provider) {
        ScrapingStrategy strategy = findStrategyByProvider(provider);
        if (strategy == null) {
            throw new IllegalArgumentException("Provider not supported: " + provider);
        }

        return Map.of(
                "USD-INR", strategy.supportsCurrencies("USD", "INR"),
                "USD-EUR", strategy.supportsCurrencies("USD", "EUR"),
                "USD-GBP", strategy.supportsCurrencies("USD", "GBP"),
                "USD-CAD", strategy.supportsCurrencies("USD", "CAD"),
                "USD-AUD", strategy.supportsCurrencies("USD", "AUD"));
    }

    public ScrapingStrategy findStrategyByProvider(String provider) {
        return scrapingStrategies.stream()
                .filter(strategy -> strategy.getProviderName().equalsIgnoreCase(provider))
                .findFirst()
                .orElse(null);
    }
}
