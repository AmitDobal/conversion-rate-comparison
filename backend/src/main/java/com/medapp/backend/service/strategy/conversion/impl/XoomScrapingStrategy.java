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
public class XoomScrapingStrategy implements ScrapingStrategy {

    private final WebDriverService webDriverService;

    private static final String XOOM_BASE_URL = "https://www.xoom.com/en-us/usd/send-money/transfer";
    private static final String PROVIDER_NAME = "XOOM";

    @Override
    public ProviderComparisonResult scrapeConversion(BigDecimal amount, String sourceCurrency, String targetCurrency) {
        Document doc = null;
        try {
            String url = buildXoomUrl(amount, sourceCurrency, targetCurrency);
            log.info("Scraping Xoom conversion from URL: {}", url);

            // Use WebDriver to handle JavaScript-rendered content
            // Wait for exchange rate elements to appear
            String ratePattern = String.format("1 %s =", sourceCurrency.toUpperCase());
            doc = webDriverService.loadPageUntilTextAppears(url, ratePattern, 15);

            return extractXoomData(doc, amount, sourceCurrency, targetCurrency);

        } catch (Exception e) {
            log.error("Error scraping Xoom conversion data", e);
            throw new RuntimeException("Failed to scrape Xoom conversion data: " + e.getMessage(), e);
        }
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean supportsCurrencies(String sourceCurrency, String targetCurrency) {
        // Xoom supports major currency pairs, primarily USD to other currencies
        return "USD".equals(sourceCurrency) && targetCurrency != null &&
                !sourceCurrency.equals(targetCurrency);
    }

    private String buildXoomUrl(BigDecimal amount, String sourceCurrency, String targetCurrency) {
        String countryCode = getCountryCodeForCurrency(targetCurrency);

        return String.format("%s?countryCode=%s&sendAmount=%.2f&destinationCurrencyCode=%s",
                XOOM_BASE_URL,
                countryCode,
                amount,
                targetCurrency.toUpperCase());
    }

    private String getCountryCodeForCurrency(String currency) {
        return switch (currency.toUpperCase()) {
            case "INR" -> "IN"; // India
            case "EUR" -> "DE"; // Germany (Euro)
            case "GBP" -> "GB"; // United Kingdom
            case "CAD" -> "CA"; // Canada
            case "AUD" -> "AU"; // Australia
            case "MXN" -> "MX"; // Mexico
            case "PHP" -> "PH"; // Philippines
            case "THB" -> "TH"; // Thailand
            case "VND" -> "VN"; // Vietnam
            case "BRL" -> "BR"; // Brazil
            case "ARS" -> "AR"; // Argentina
            case "CLP" -> "CL"; // Chile
            case "COP" -> "CO"; // Colombia
            case "PEN" -> "PE"; // Peru
            case "UYU" -> "UY"; // Uruguay
            default -> "IN"; // Default to India
        };
    }

    private ProviderComparisonResult extractXoomData(Document doc, BigDecimal amount, String sourceCurrency,
            String targetCurrency) {
        try {
            BigDecimal rate = extractExchangeRate(doc);

            BigDecimal fee = extractFee(doc);

            BigDecimal recipientGets = calculateRecipientAmount(amount, rate, fee);

            String logoUrl = extractLogoUrl(doc);

            return ProviderComparisonResult.builder()
                    .provider("Xoom")
                    .rate(rate)
                    .fee(fee)
                    .recipientGets(recipientGets)
                    .logoUrl(logoUrl)
                    .build();

        } catch (Exception e) {
            log.warn("Error extracting Xoom data", e);
            return ProviderComparisonResult.builder()
                    .provider("Xoom")
                    .rate(null)
                    .fee(null)
                    .recipientGets(null)
                    .logoUrl("https://www.xoom.com/favicon.ico")
                    .build();
        }
    }

    private BigDecimal extractExchangeRate(Document doc) {
        try {

            Elements rateElements = doc.select("p:containsOwn(1 USD =)");

            for (Element element : rateElements) {
                String text = element.text().trim();
                if (text.contains("1 USD =")) {
                    log.debug("Found exchange rate text: {}", text);
                    return extractRateFromText(text);
                }
            }

            Elements allRateElements = doc.select("*:containsOwn(1 USD =)");

            for (Element element : allRateElements) {
                String text = element.text().trim();
                if (text.contains("1 USD =") && text.split("\\s+").length <= 5) {
                    log.debug("Found exchange rate text: {}", text);
                    return extractRateFromText(text);
                }
            }

            String pageText = doc.text();
            if (pageText.contains("1 USD =")) {
                String[] lines = pageText.split("\\n");
                for (String line : lines) {
                    line = line.trim();
                    if (line.contains("1 USD =") && line.split("\\s+").length <= 5) {
                        log.debug("Found exchange rate line: {}", line);
                        return extractRateFromText(line);
                    }
                }
            }

            log.warn("Could not find exchange rate in Xoom page");
            return null;
        } catch (Exception e) {
            log.warn("Error extracting exchange rate", e);
            return null;
        }
    }

    private BigDecimal extractRateFromText(String text) {
        try {
            if (text.contains("1 USD =")) {
                String[] parts = text.split("1 USD =");
                if (parts.length > 1) {
                    String ratePart = parts[1].trim();
                    String[] rateParts = ratePart.split("\\s+");
                    if (rateParts.length > 0) {
                        String rate = rateParts[0];
                        if (rate.matches("\\d+\\.\\d+")) {
                            return new BigDecimal(rate);
                        }
                    }
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("Error extracting rate from text: {}", text, e);
            return null;
        }
    }

    private BigDecimal extractFee(Document doc) {
        try {

            Elements feeElements = doc.select("*:containsOwn(fee), *:containsOwn(Fee)");

            for (Element element : feeElements) {
                String text = element.text().trim();
                if (text.toLowerCase().contains("fee") && text.contains("$")) {
                    log.debug("Found fee text: {}", text);
                    return extractFeeFromText(text);
                }
            }

            String pageText = doc.text();
            String[] lines = pageText.split("\\n");

            for (String line : lines) {
                line = line.trim();
                if ((line.toLowerCase().contains("fee") || line.toLowerCase().contains("transfer fee"))
                        && line.contains("$")) {
                    log.debug("Found fee line: {}", line);
                    return extractFeeFromText(line);
                }
            }

            Elements priceElements = doc
                    .select("*:containsOwn($2.99), *:containsOwn($3.99), *:containsOwn($4.99), *:containsOwn($5.99)");
            for (Element element : priceElements) {
                String text = element.text().trim();
                if (text.contains("$") && text.matches(".*\\$\\d+\\.\\d+.*")) {
                    log.debug("Found potential fee: {}", text);
                    return extractFeeFromText(text);
                }
            }

            log.warn("Could not find fee information in Xoom page");
            return BigDecimal.ZERO;
        } catch (Exception e) {
            log.warn("Error extracting fee", e);
            return null;
        }
    }

    private BigDecimal extractFeeFromText(String text) {
        try {
            if (text.contains("$")) {
                String[] parts = text.split("\\$");
                for (int i = 1; i < parts.length; i++) {
                    String feePart = parts[i].trim();
                    String[] feeParts = feePart.split("\\s+");
                    if (feeParts.length > 0) {
                        String fee = feeParts[0];
                        if (fee.matches("\\d+\\.\\d+")) {
                            return new BigDecimal(fee);
                        }
                    }
                }
            }
            return null;
        } catch (Exception e) {
            log.warn("Error extracting fee from text: {}", text, e);
            return null;
        }
    }

    private BigDecimal calculateRecipientAmount(BigDecimal amount, BigDecimal rate, BigDecimal fee) {
        try {
            if (rate == null || fee == null) {
                return null;
            }

            BigDecimal netAmount = amount.subtract(fee);
            BigDecimal recipientAmount = netAmount.multiply(rate);

            return recipientAmount;
        } catch (Exception e) {
            log.warn("Error calculating recipient amount", e);
            return null;
        }
    }

    private String extractLogoUrl(Document doc) {
        try {
            Elements logoElements = doc.select("img[src*='xoom'], img[alt*='Xoom'], img[alt*='XOOM']");
            if (!logoElements.isEmpty()) {
                return logoElements.first().attr("src");
            }

            return "https://www.xoom.com/favicon.ico";
        } catch (Exception e) {
            log.warn("Error extracting logo URL", e);
            return "https://www.xoom.com/favicon.ico";
        }
    }
}
