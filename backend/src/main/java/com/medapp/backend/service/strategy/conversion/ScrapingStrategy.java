package com.medapp.backend.service.strategy.conversion;

import com.medapp.backend.dto.ProviderComparisonResult;

import java.math.BigDecimal;

public interface ScrapingStrategy {

    /**
     * Scrape individual conversion rate from the provider
     * 
     * @param amount         Amount to convert
     * @param sourceCurrency Source currency code
     * @param targetCurrency Target currency code
     * @return Provider comparison result with conversion details
     */
    ProviderComparisonResult scrapeConversion(BigDecimal amount, String sourceCurrency, String targetCurrency);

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
