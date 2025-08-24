package com.medapp.backend.service.strategy.comparison.impl;

import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.service.strategy.comparison.ScrapingComparisonStrategy;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class WiseScrapingStrategy implements ScrapingComparisonStrategy {

    private static final String WISE_BASE_URL = "https://wise.com/us/compare/";
    private static final String PROVIDER_NAME = "WISE";

    @Override
    public List<ProviderComparisonResult> scrapeComparison(BigDecimal amount, String sourceCurrency,
            String targetCurrency) {
        List<ProviderComparisonResult> results = new ArrayList<>();

        try {
            String url = buildWiseUrl(amount, sourceCurrency, targetCurrency);
            log.info("Scraping Wise comparison from URL: {}", url);

            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .timeout(10000)
                    .get();

            Elements rows = doc.select("tr[data-testid=provider-row], tr[data-testid=centre-provider-row]");

            for (Element row : rows) {
                ProviderComparisonResult result = extractProviderData(row, amount);
                if (result != null) {
                    results.add(result);
                }
            }

            log.info("Successfully scraped {} providers from Wise", results.size());
        } catch (Exception e) {
            log.error("Error scraping Wise comparison data", e);
            throw new RuntimeException("Failed to scrape Wise comparison data: " + e.getMessage(), e);
        }

        return results;
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean supportsCurrencies(String sourceCurrency, String targetCurrency) {
        return sourceCurrency != null && targetCurrency != null &&
                !sourceCurrency.equals(targetCurrency);
    }

    private String buildWiseUrl(BigDecimal amount, String sourceCurrency, String targetCurrency) {
        return String.format("%s?sendAmount=%s&sourceCurrency=%s&targetCurrency=%s",
                WISE_BASE_URL,
                amount.toString(),
                sourceCurrency.toUpperCase(),
                targetCurrency.toUpperCase());
    }

    private ProviderComparisonResult extractProviderData(Element row, BigDecimal amount) {
        try {
            String providerName = row.select("img[data-testid=providerImg]").attr("alt");
            String rate = row.select("span[data-testid=exchange-rate-indicator]").text();
            String fee = row.select("span[data-testid=transfer-fee]").text();
            String logoUrl = row.select("img[data-testid=providerImg]").attr("src");

            if (providerName.isEmpty()) {
                return null;
            }

            BigDecimal rateValue = parseBigDecimal(rate);
            BigDecimal feeValue = parseBigDecimal(fee);

            BigDecimal recipientGets = calculateRecipientAmount(amount, rateValue, feeValue);

            return ProviderComparisonResult.builder()
                    .provider(providerName)
                    .rate(rateValue)
                    .fee(feeValue)
                    .recipientGets(recipientGets)
                    .logoUrl(logoUrl)
                    .build();
        } catch (Exception e) {
            log.warn("Error extracting provider data from row", e);
            return null;
        }
    }

    private BigDecimal parseBigDecimal(String value) {
        try {
            if (value == null || value.trim().isEmpty() || "N/A".equals(value)) {
                return null;
            }

            String cleanedValue = value.replaceAll("[^\\d.]", "");

            if (cleanedValue.isEmpty()) {
                return null;
            }

            return new BigDecimal(cleanedValue);
        } catch (Exception e) {
            log.warn("Error parsing BigDecimal from value '{}': {}", value, e.getMessage());
            return null;
        }
    }

    private BigDecimal calculateRecipientAmount(BigDecimal amount, BigDecimal rate, BigDecimal fee) {
        try {
            if (amount == null || rate == null || fee == null) {
                return null;
            }

            if (rate.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("Rate is zero or negative: {}", rate);
                return null;
            }

            if (fee.compareTo(BigDecimal.ZERO) < 0) {
                log.warn("Fee is negative: {}", fee);
                return null;
            }

            BigDecimal netAmount = amount.subtract(fee);
            if (netAmount.compareTo(BigDecimal.ZERO) < 0) {
                log.warn("Net amount after fee deduction is negative: {}", netAmount);
                return null;
            }

            BigDecimal recipientAmount = netAmount.multiply(rate);
            return recipientAmount;
        } catch (Exception e) {
            log.warn("Error calculating recipient amount for amount={}, rate={}, fee={}: {}",
                    amount, rate, fee, e.getMessage(), e);
            return null;
        }
    }
}
