package com.medapp.backend.globalxbpay.controller;

import com.medapp.backend.dto.ApiResponse;
import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.globalxbpay.service.GBPayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/gb-pay")
@Slf4j
public class GBPayController {
    private final GBPayService gbPayService;

    @PostMapping("/get-currency")
    public ResponseEntity<ApiResponse<ProviderComparisonResult>> getConversionByProvider(
            @Valid @RequestBody CurrencyComparisonRequest request) {

        log.info("Received currency conversion request for provider: {}", request.getProvider());

        ProviderComparisonResult result = gbPayService.getCurrencyRate(request);

        return ResponseEntity.ok(ApiResponse.success(result,
                "Successfully retrieved conversion data from " + request.getProvider()));
    }
}
