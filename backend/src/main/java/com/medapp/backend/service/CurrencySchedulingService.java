package com.medapp.backend.service;

import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.entity.CurrencyComparisonEntity;
import com.medapp.backend.repository.CurrencyComparisonRepository;
import com.medapp.backend.utils.ExchangeRateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencySchedulingService {

    private final CurrencyComparisonService currencyComparisonService;
    private final CurrencyComparisonRepository comparisonRepository;

    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void updateStandardAmounts() {
        log.info("Starting scheduled update of standard amounts");

        try {
            for (String[] currencyPair : ExchangeRateUtil.SUPPORTED_CURRENCY_PAIRS) {
                String sourceCurrency = currencyPair[0];
                String targetCurrency = currencyPair[1];

                log.info("Updating standard amounts for currency pair: {}-{}", sourceCurrency, targetCurrency);

                for (BigDecimal amount : ExchangeRateUtil.STANDARD_AMOUNTS) {
                    try {
                        updateAmountData(amount, sourceCurrency, targetCurrency);

                        Thread.sleep(2000);

                    } catch (Exception e) {
                        log.error("Error updating amount {} for {}-{}: {}",
                                amount, sourceCurrency, targetCurrency, e.getMessage());
                    }
                }
            }

            log.info("Completed scheduled update of standard amounts");

        } catch (Exception e) {
            log.error("Error in scheduled standard amounts update: {}", e.getMessage());
        }
    }

    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void cleanupOldData() {
        log.info("Starting data cleanup job");

        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusDays(7); // Keep 7 days
            List<CurrencyComparisonEntity> oldData = comparisonRepository.findStaleComparisons(cutoffTime);

            for (CurrencyComparisonEntity data : oldData) {
                data.setIsActive(false);
            }

            comparisonRepository.saveAll(oldData);
            log.info("Marked {} old data entries as inactive", oldData.size());
        } catch (Exception e) {
            log.error("Error in data cleanup job: {}", e.getMessage());
        }
    }

    @Transactional
    public void triggerManualUpdate(String sourceCurrency, String targetCurrency) {
        log.info("Manual update triggered for {}-{}", sourceCurrency, targetCurrency);

        for (BigDecimal amount : ExchangeRateUtil.STANDARD_AMOUNTS) {
            try {
                updateAmountData(amount, sourceCurrency, targetCurrency);
                Thread.sleep(1000);
            } catch (Exception e) {
                log.error("Error in manual update for amount {}: {}", amount, e.getMessage());
            }
        }
    }

    private void updateAmountData(BigDecimal amount, String sourceCurrency, String targetCurrency) {
        log.debug("Updating data for amount {} {}-{}", amount, sourceCurrency, targetCurrency);

        CurrencyComparisonRequest request = CurrencyComparisonRequest.builder()
                .amount(amount)
                .sourceCurrency(sourceCurrency)
                .targetCurrency(targetCurrency)
                .build();

        List<ProviderComparisonResult> freshResults = currencyComparisonService.scrapeLiveData(request);

        if (!freshResults.isEmpty()) {
            currencyComparisonService.saveAmountData(request, freshResults, true);

            log.info("Updated amount {} for {}-{} with {} results",
                    amount, sourceCurrency, targetCurrency, freshResults.size());
        } else {
            log.warn("No results obtained for amount {} {}-{}",
                    amount, sourceCurrency, targetCurrency);
        }
    }
}
