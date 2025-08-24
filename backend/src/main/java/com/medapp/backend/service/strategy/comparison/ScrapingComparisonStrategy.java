package com.medapp.backend.service.strategy.comparison;

import com.medapp.backend.dto.ProviderComparisonResult;

import java.math.BigDecimal;
import java.util.List;

public interface ScrapingComparisonStrategy {

    /**
     * Scrape currency comparison data from the provider
     * 
     * @param amount         Amount to convert
     * @param sourceCurrency Source currency code
     * @param targetCurrency Target currency code
     * @return List of provider comparison results
     */
    List<ProviderComparisonResult> scrapeComparison(BigDecimal amount, String sourceCurrency, String targetCurrency);

    /**
     * Get the provider name for this strategy
     * 
     * @return Provider name
     */
    String getProviderName();

    /**
     * Check if this strategy supports the given currencies
     * 
     * @param sourceCurrency Source currency code
     * @param targetCurrency Target currency code
     * @return true if supported, false otherwise
     */
    boolean supportsCurrencies(String sourceCurrency, String targetCurrency);
}
