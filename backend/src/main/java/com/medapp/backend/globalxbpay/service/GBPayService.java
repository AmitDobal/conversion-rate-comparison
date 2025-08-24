package com.medapp.backend.globalxbpay.service;

import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.mapper.CurrencyCalculationMapper;
import com.medapp.backend.service.CurrencyConversionService;
import com.medapp.backend.service.strategy.conversion.ScrapingStrategy;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class GBPayService {

    private final CurrencyConversionService currencyConversionService;
    private final GBPayCacheService gbPayCacheService;
    private final CurrencyCalculationMapper calculationMapper;

    public ProviderComparisonResult getCurrencyRate(@Valid CurrencyComparisonRequest request) {

        log.info("Getting currency conversion from Global XB Pay for {}",
                request.getSourceCurrency() + " to " + request.getTargetCurrency());

        ScrapingStrategy strategy = currencyConversionService.findStrategyByProvider("GLOBALXBPAY");
        if (strategy == null) {
            throw new IllegalArgumentException("Provider not supported: " + request.getProvider());
        }

        if (!strategy.supportsCurrencies(request.getSourceCurrency(), request.getTargetCurrency())) {
            throw new IllegalArgumentException(
                    "Global XB Pay does not support the currency pair: " + request.getSourceCurrency() +
                            " does not support the currency pair: " + request.getSourceCurrency() +
                            " to " + request.getTargetCurrency());
        }

        ProviderComparisonResult result = gbPayCacheService.getGlobalXBPayComparisonResult(request.getSourceCurrency(),
                request.getTargetCurrency(), strategy);

        result.setRecipientGets(calculationMapper.calculateRecipientAmount(request.getAmount(), result.getRate(), result.getFee()));
        log.info("Result: {}", result);
        return result;
    }
}
