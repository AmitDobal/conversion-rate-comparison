package com.medapp.backend.service.strategy.conversion.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class GlobalXBPayScrapingStrategy implements ScrapingStrategy {

    private final WebDriverService webDriverService;

    private static final String GLOBALXBPAY_BASE_URL = "https://www.globalxbpay.com";
    private static final String PROVIDER_NAME = "GLOBALXBPAY";

    @Override
    public ProviderComparisonResult scrapeConversion(BigDecimal amount, String sourceCurrency,
            String targetCurrency) {
        Document doc = null;
        try {
            log.info("Scraping GlobalXBPay conversion for {} {} to {}", amount, sourceCurrency, targetCurrency);

            doc = webDriverService.loadPageWithJavaScript(GLOBALXBPAY_BASE_URL, null, 10);

            ProviderComparisonResult result = extractGlobalXBPayData(doc, amount, sourceCurrency, targetCurrency);

            log.info("Extracted GlobalXBPay data for {}-{}: rate={}, fee={}, recipientGets={}",
                    sourceCurrency, targetCurrency, result.getRate(), result.getFee(), result.getRecipientGets());

            return result;

        } catch (Exception e) {
            log.error("Error scraping GlobalXBPay conversion data", e);
            throw new RuntimeException("Failed to scrape GlobalXBPay conversion data: " + e.getMessage(), e);
        }
    }

    @Override
    public String getProviderName() {
        return PROVIDER_NAME;
    }

    @Override
    public boolean supportsCurrencies(String sourceCurrency, String targetCurrency) {
        return (sourceCurrency != null && targetCurrency != null) &&
                !sourceCurrency.equals(targetCurrency) &&
                (sourceCurrency.equals("USD") || sourceCurrency.equals("USDC") || sourceCurrency.equals("USDT")) &&
                targetCurrency.equals("INR");
    }

    private ProviderComparisonResult extractGlobalXBPayData(Document doc, BigDecimal amount, String sourceCurrency,
            String targetCurrency) {
        try {
            BigDecimal rate = extractExchangeRate(doc, sourceCurrency, targetCurrency);

            BigDecimal fee = extractFee(doc, amount);

            BigDecimal recipientGets = calculateRecipientAmount(amount, rate, fee);

            String logoUrl = extractLogoUrl(doc);

            log.info("Extraction results - Rate: {}, Fee: {}, RecipientGets: {}", rate, fee, recipientGets);

            return ProviderComparisonResult.builder()
                    .provider("GlobalXBPay")
                    .rate(rate)
                    .fee(fee)
                    .recipientGets(recipientGets)
                    .logoUrl(logoUrl)
                    .build();

        } catch (Exception e) {
            log.warn("Error extracting GlobalXBPay data", e);
            return ProviderComparisonResult.builder()
                    .provider("GlobalXBPay")
                    .rate(null)
                    .fee(null)
                    .recipientGets(null)
                    .logoUrl("https://www.globalxbpay.com/favicon.ico")
                    .build();
        }
    }

    private BigDecimal extractExchangeRate(Document doc, String sourceCurrency, String targetCurrency) {
        try {
            if (doc == null) {
                log.warn("Document is null, cannot extract exchange rate");
                return null;
            }

            String pageText = doc.body().toString();
            if (pageText == null) {
                log.warn("Page text is null");
                return null;
            }

            log.debug("Searching for exchange rate for {}-{} in page text", sourceCurrency, targetCurrency);
            log.debug("Page text sample: {}", pageText.substring(0, Math.min(1000, pageText.length())));

            if (pageText.contains("currencyRates")) {
                log.debug("Page contains 'currencyRates' - JSON data is present");

                int currencyRatesIndex = pageText.indexOf("currencyRates");
                int startIndex = Math.max(0, currencyRatesIndex - 50);
                int endIndex = Math.min(pageText.length(), currencyRatesIndex + 200);
                String contextAroundCurrencyRates = pageText.substring(startIndex, endIndex);
                pageText = contextAroundCurrencyRates;
                log.debug("Context around 'currencyRates': {}", contextAroundCurrencyRates);
            } else {
                log.warn("Page does not contain 'currencyRates' - JSON data might not be present");
            }

            BigDecimal rate = extractRateFromJson(pageText, sourceCurrency);
            if (rate != null) {
                log.debug("Found rate from JSON: {} = {}", sourceCurrency, rate);
                return rate;
            }

            log.warn("Could not find exchange rate for {}-{}", sourceCurrency, targetCurrency);
            return null;

        } catch (Exception e) {
            log.error("Error extracting exchange rate", e);
            return null;
        }
    }

    private BigDecimal extractRateFromJson(String pageText, String sourceCurrency) {
        try {
            String unescaped = pageText
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\/", "/")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r")
                    .replace("\\t", "\t");

            int k = unescaped.indexOf("currencyRates");
            if (k < 0)
                return null;

            int colon = unescaped.indexOf(':', k);
            if (colon < 0)
                return null;

            int start = unescaped.indexOf('{', colon);
            if (start < 0)
                return null;

            int depth = 0, end = -1;
            for (int i = start; i < unescaped.length(); i++) {
                char c = unescaped.charAt(i);
                if (c == '{')
                    depth++;
                else if (c == '}') {
                    depth--;
                    if (depth == 0) {
                        end = i;
                        break;
                    }
                }
            }
            if (end < 0)
                return null;

            String ratesJson = unescaped.substring(start, end + 1);
            JsonNode node = new ObjectMapper().readTree(ratesJson);

            JsonNode rate = node.get(sourceCurrency.toUpperCase());
            return (rate != null) ? new BigDecimal(rate.asText()) : null;

        } catch (Exception e) {
            log.warn("Error extracting rate from JSON: {}", e.getMessage(), e);
            return null;
        }
    }

    private BigDecimal extractFee(Document doc, BigDecimal amount) {
        try {

            String pageText = doc.text().toLowerCase();

            if (pageText.contains("no hidden fees") ||
                    pageText.contains("zero hidden fees") ||
                    pageText.contains("no fees") ||
                    pageText.contains("zero fees")) {
                log.debug("GlobalXBPay claims no hidden fees");
                return BigDecimal.ZERO;
            }

            Pattern feePattern = Pattern.compile("fee[\\s:]*([\\d\\.]+)", Pattern.CASE_INSENSITIVE);
            Matcher matcher = feePattern.matcher(pageText);

            if (matcher.find()) {
                String feeStr = matcher.group(1);
                return new BigDecimal(feeStr);
            }

            return BigDecimal.ZERO;

        } catch (Exception e) {
            log.warn("Error extracting fee, defaulting to zero", e);
            return BigDecimal.ZERO;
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

            return netAmount.multiply(rate);
        } catch (Exception e) {
            log.warn("Error calculating recipient amount for amount={}, rate={}, fee={}: {}",
                    amount, rate, fee, e.getMessage());
            return null;
        }
    }

    private String extractLogoUrl(Document doc) {
        try {
            Elements logoElements = doc.select("img[src*='logo'], .logo img, #logo img, header img");

            for (Element element : logoElements) {
                String src = element.attr("src");
                if (src != null && !src.trim().isEmpty()) {
                    if (src.startsWith("/")) {
                        return GLOBALXBPAY_BASE_URL + src;
                    } else if (src.startsWith("http")) {
                        return src;
                    }
                }
            }

            return "https://www.globalxbpay.com/favicon.ico";

        } catch (Exception e) {
            log.warn("Error extracting logo URL", e);
            return "https://www.globalxbpay.com/favicon.ico";
        }
    }
}
