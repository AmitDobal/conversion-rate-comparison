package com.medapp.backend.globalxbpay.service;

import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.service.strategy.conversion.ScrapingStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class GBPayCacheService {

    @Cacheable(value = "globalXBPayRates", key = "#sourceCurrency + '-' + #targetCurrency", unless = "#result == null")
    public ProviderComparisonResult getGlobalXBPayComparisonResult(String sourceCurrency, String targetCurrency,
                                                                   ScrapingStrategy strategy) {
        log.info("Cache MISS - Scraping fresh data for {}-{}", sourceCurrency, targetCurrency);
        return strategy.scrapeConversion(
                BigDecimal.valueOf(1000),
                sourceCurrency,
                targetCurrency);
    }
}
