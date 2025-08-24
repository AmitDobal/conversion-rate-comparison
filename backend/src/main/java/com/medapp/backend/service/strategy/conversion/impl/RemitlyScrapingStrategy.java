package com.medapp.backend.service.strategy.conversion.impl;

import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.service.WebDriverService;
import com.medapp.backend.service.strategy.conversion.ScrapingStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component  
@RequiredArgsConstructor
public class RemitlyScrapingStrategy implements ScrapingStrategy {

    private final WebDriverService webDriverService;

    private static final String REMITLY_BASE_URL = "https://www.remitly.com/us/en/currency-converter";
    private static final String PROVIDER_NAME = "REMITLY";

    @Override
    public ProviderComparisonResult scrapeConversion(BigDecimal amount, String sourceCurrency,
            String targetCurrency) {
        Document doc = null;
        try {
            String url = buildRemitlyUrl(sourceCurrency, targetCurrency);
            log.info("Scraping Remitly conversion from URL: {}", url);

            String ratePattern = String.format("1 %s =", sourceCurrency.toUpperCase());
            doc = webDriverService.loadPageUntilTextAppears(url, ratePattern, 15);

            return extractRemitlyData(doc, amount, sourceCurrency, targetCurrency);

        } catch (Exception e) {
            log.error("Error scraping Remitly conversion data", e);
            throw new RuntimeException("Failed to scrape Remitly conversion data: " + e.getMessage(), e);
        }
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean supportsCurrencies(String sourceCurrency, String targetCurrency) {
        return "USD".equals(sourceCurrency) && targetCurrency != null &&
                !sourceCurrency.equals(targetCurrency);
    }

    private String buildRemitlyUrl(String sourceCurrency, String targetCurrency) {
        return String.format("%s/%s-to-%s-rate",
                REMITLY_BASE_URL,
                sourceCurrency.toLowerCase(),
                targetCurrency.toLowerCase());
    }

    private ProviderComparisonResult extractRemitlyData(Document doc, BigDecimal amount, String sourceCurrency,
            String targetCurrency) {
        try {
            BigDecimal rate = extractExchangeRate(doc, sourceCurrency, targetCurrency);

            BigDecimal fee = extractFee(doc, amount);

            BigDecimal recipientGets = calculateRecipientAmount(amount, rate, fee);

            String logoUrl = extractLogoUrl(doc);

            return ProviderComparisonResult.builder()
                    .provider("Remitly")
                    .rate(rate)
                    .fee(fee)
                    .recipientGets(recipientGets)
                    .logoUrl(logoUrl)
                    .build();

        } catch (Exception e) {
            log.warn("Error extracting Remitly data", e);
            return ProviderComparisonResult.builder()
                    .provider("Remitly")
                    .rate(null)
                    .fee(null)
                    .recipientGets(null)
                    .logoUrl("https://www.remitly.com/favicon.ico")
                    .build();
        }
    }

    private BigDecimal extractExchangeRate(Document doc, String sourceCurrency, String targetCurrency) {
        try {
            if (doc == null) {
                log.warn("Document is null, cannot extract exchange rate");
                return null;
            }

            if (sourceCurrency == null || targetCurrency == null) {
                log.warn("Source or target currency is null: source={}, target={}", sourceCurrency, targetCurrency);
                return null;
            }

            Elements rateElements = doc.select("div.f4cg11h, div.ftw2f3l");

            for (Element element : rateElements) {
                if (element == null)
                    continue;

                String text = element.text();
                if (text == null)
                    continue;

                text = text.trim();
                if (text.isEmpty())
                    continue;

                if (text.matches("1 [A-Z]{3} = \\d+\\.\\d+ [A-Z]{3}")) {
                    log.debug("Found exchange rate text: {}", text);
                    return extractRateFromText(text, sourceCurrency, targetCurrency);
                }
            }

            String ratePattern = String.format("1 %s =", sourceCurrency.toUpperCase());
            Elements allRateElements = doc.select("*:containsOwn(" + ratePattern + ")");

            for (Element element : allRateElements) {
                if (element == null)
                    continue;

                String text = element.text();
                if (text == null)
                    continue;

                text = text.trim();
                if (text.isEmpty())
                    continue;

                if (text.matches(".*1 [A-Z]{3} = \\d+\\.\\d+ [A-Z]{3}.*")) {
                    log.debug("Found exchange rate text: {}", text);
                    return extractRateFromText(text, sourceCurrency, targetCurrency);
                }
            }

            String pageText = doc.text();
            if (pageText == null) {
                log.warn("Page text is null");
                return null;
            }

            String[] lines = pageText.split("\\n");

            for (String line : lines) {
                if (line == null)
                    continue;

                line = line.trim();
                if (line.isEmpty())
                    continue;

                if (line.matches(".*1 [A-Z]{3} = \\d+\\.\\d+ [A-Z]{3}.*")) {
                    log.debug("Found exchange rate line: {}", line);
                    return extractRateFromText(line, sourceCurrency, targetCurrency);
                }
            }

            Elements specialRateElements = doc.select("*:containsOwn(Special rate)");
            for (Element element : specialRateElements) {
                if (element == null)
                    continue;

                Element parent = element.parent();
                if (parent != null) {
                    String parentText = parent.text();
                    if (parentText != null && parentText.matches(".*1 [A-Z]{3} = \\d+\\.\\d+ [A-Z]{3}.*")) {
                        log.debug("Found exchange rate near special rate: {}", parentText);
                        return extractRateFromText(parentText, sourceCurrency, targetCurrency);
                    }
                }
            }

            log.warn("Could not find exchange rate in Remitly page for {}/{}", sourceCurrency, targetCurrency);
            return null;
        } catch (Exception e) {
            log.warn("Error extracting exchange rate for {}/{}: {}", sourceCurrency, targetCurrency, e.getMessage(), e);
            return null;
        }
    }

    private BigDecimal extractRateFromText(String text, String sourceCurrency, String targetCurrency) {
        try {
            if (text == null || text.trim().isEmpty()) {
                log.warn("Text is null or empty");
                return null;
            }

            if (sourceCurrency == null || targetCurrency == null) {
                log.warn("Source or target currency is null: source={}, target={}", sourceCurrency, targetCurrency);
                return null;
            }

            String expectedPattern = String.format(".*1 %s = \\d+\\.\\d+ %s.*",
                    sourceCurrency.toUpperCase(), targetCurrency.toUpperCase());

            if (text.matches(expectedPattern)) {
                String[] parts = text.split("=");
                if (parts.length > 1) {
                    String ratePart = parts[1].trim();
                    // Extract just the numeric rate (before the target currency)
                    String[] words = ratePart.split("\\s+");
                    if (words.length > 0) {
                        String rate = words[0];
                        if (rate.matches("\\d+\\.\\d+")) {
                            return new BigDecimal(rate);
                        }
                    }
                }
            }

            String[] words = text.split("\\s+");
            for (String word : words) {
                if (word != null && word.matches("\\d+\\.\\d+")) {
                    return new BigDecimal(word);
                }
            }

            return null;
        } catch (Exception e) {
            log.warn("Error extracting rate from text '{}' for {}/{}: {}",
                    text, sourceCurrency, targetCurrency, e.getMessage(), e);
            return null;
        }
    }

    private BigDecimal extractFee(Document doc, BigDecimal amount) {
        try {
            if (amount == null) {
                log.warn("Amount is null, cannot determine fee");
                return null;
            }

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("Amount is zero or negative: {}", amount);
                return null;
            }

            if (amount.compareTo(new BigDecimal("1000")) >= 0) {
                return BigDecimal.ZERO;
            } else {
                return new BigDecimal("3.99");
            }

        } catch (Exception e) {
            log.warn("Error extracting fee for amount {}: {}", amount, e.getMessage(), e);
            return null;
        }
    }

    private BigDecimal calculateRecipientAmount(BigDecimal amount, BigDecimal rate, BigDecimal fee) {
        try {
            if (amount == null) {
                log.warn("Amount is null, cannot calculate recipient amount");
                return null;
            }

            if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
                log.warn("Rate is null or zero/negative: {}", rate);
                return null;
            }

            if (fee == null || fee.compareTo(BigDecimal.ZERO) < 0) {
                log.warn("Fee is null or negative: {}", fee);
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

    private String extractLogoUrl(Document doc) {
        try {
            Elements logoElements = doc.select("img[src*='remitly'], img[alt*='Remitly'], img[alt*='REMITLY']");
            if (!logoElements.isEmpty()) {
                return logoElements.first().attr("src");
            }

            return "https://www.remitly.com/favicon.ico";
        } catch (Exception e) {
            log.warn("Error extracting logo URL", e);
            return "https://www.remitly.com/favicon.ico";
        }
    }
}
