package com.medapp.backend.controller;

import com.medapp.backend.dto.ApiResponse;
import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.service.CurrencyConversionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/currency-conversion")
@RequiredArgsConstructor
public class CurrencyConversionController {

    private final CurrencyConversionService currencyConversionService;

    @PostMapping("/convert")
    public ResponseEntity<ApiResponse<List<ProviderComparisonResult>>> getAllConversions(
            @Valid @RequestBody CurrencyComparisonRequest request) {

        log.info("Received currency conversion request: {}", request);

        List<ProviderComparisonResult> results = currencyConversionService.getAllConversions(request);

        return ResponseEntity.ok(ApiResponse.success(results,
                "Successfully retrieved conversion data from " + results.size() + " providers"));
    }

    @PostMapping("/convert/provider")
    public ResponseEntity<ApiResponse<ProviderComparisonResult>> getConversionByProvider(
            @Valid @RequestBody CurrencyComparisonRequest request) {

        log.info("Received currency conversion request for provider: {}", request.getProvider());

        ProviderComparisonResult result = currencyConversionService.getConversionByProvider(request);

        return ResponseEntity.ok(ApiResponse.success(result,
                "Successfully retrieved conversion data from " + request.getProvider()));
    }

    @GetMapping("/providers")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableProviders() {

        log.info("Retrieving available conversion providers");

        List<String> providers = currencyConversionService.getAvailableProviders();

        return ResponseEntity.ok(ApiResponse.success(providers,
                "Successfully retrieved " + providers.size() + " available conversion providers"));
    }

    @GetMapping("/providers/{provider}/currencies")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> getSupportedCurrencies(
            @PathVariable String provider) {

        log.info("Retrieving supported currencies for conversion provider: {}", provider);

        Map<String, Boolean> supportedCurrencies = currencyConversionService.getSupportedCurrencies(provider);

        return ResponseEntity.ok(ApiResponse.success(supportedCurrencies,
                "Successfully retrieved supported currencies for " + provider));
    }
}
