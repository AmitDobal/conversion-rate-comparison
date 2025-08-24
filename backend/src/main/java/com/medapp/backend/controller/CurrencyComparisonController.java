package com.medapp.backend.controller;

import com.medapp.backend.apidocs.CurrencyComparisonApiDocs;
import com.medapp.backend.dto.ApiResponse;
import com.medapp.backend.dto.CurrencyComparisonRequest;
import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.service.CurrencyComparisonService;
import com.medapp.backend.service.CurrencySchedulingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/currency-comparison")
@RequiredArgsConstructor
public class CurrencyComparisonController implements CurrencyComparisonApiDocs {

    private final CurrencyComparisonService currencyComparisonService;
    private final CurrencySchedulingService currencySchedulingService;

    @Override
    @PostMapping("/compare")
    public ResponseEntity<ApiResponse<List<ProviderComparisonResult>>> getAllComparisons(
            @Valid @RequestBody CurrencyComparisonRequest request) {

        log.info("Received currency comparison request: {}", request);

        List<ProviderComparisonResult> results = currencyComparisonService.getAllComparisons(request);

        return ResponseEntity.ok(ApiResponse.success(results,
                "Successfully retrieved comparison data from " + results.size() + " providers"));
    }

    @PostMapping("/update/{sourceCurrency}/{targetCurrency}")
    public ResponseEntity<ApiResponse<String>> triggerManualUpdate(
            @PathVariable String sourceCurrency,
            @PathVariable String targetCurrency) {

        try {
            currencySchedulingService.triggerManualUpdate(sourceCurrency, targetCurrency);
            return ResponseEntity.ok(ApiResponse.success("Manual update triggered successfully"));
        } catch (Exception e) {
            log.error("Error triggering manual update: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to trigger manual update"));
        }
    }

}
