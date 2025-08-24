package com.medapp.backend.utils;

import java.math.BigDecimal;
import java.util.List;

public class ExchangeRateUtil {

    public static final List<String[]> SUPPORTED_CURRENCY_PAIRS = List.of(
            new String[]{"USD", "INR"},
            new String[]{"INR", "USD"}
            // new String[] { "USD", "EUR" },
            // new String[] { "USD", "GBP" },
            // new String[] { "EUR", "USD" },
            // new String[] { "EUR", "GBP" },
            // new String[] { "GBP", "USD" },
            // new String[] { "GBP", "EUR" },
    );

    public static final List<BigDecimal> STANDARD_AMOUNTS = List.of(
            BigDecimal.valueOf(100),
            BigDecimal.valueOf(500),
            BigDecimal.valueOf(1000),
            BigDecimal.valueOf(2000),
            BigDecimal.valueOf(5000),
            BigDecimal.valueOf(10000),
            BigDecimal.valueOf(20000),
            BigDecimal.valueOf(50000));

    private ExchangeRateUtil(){

    }
}
