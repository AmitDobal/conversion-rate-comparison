package com.medapp.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Currency comparison request")
public class CurrencyComparisonRequest {

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Schema(description = "Amount to convert", example = "1000.00")
    private BigDecimal amount;

    @NotBlank(message = "Source currency is required")
    @Pattern(regexp = "^[A-Z]{3,4}$", message = "Source currency must be a 3 or 4-letter currency code")
    @Schema(description = "Source currency code", example = "USD")
    private String sourceCurrency;

    @NotBlank(message = "Target currency is required")
    @Pattern(regexp = "^[A-Z]{3,4}$", message = "Target currency must be a 3 or 4-letter currency code")
    @Schema(description = "Target currency code", example = "INR")
    private String targetCurrency;

    @Schema(description = "Provider to use for comparison", example = "WISE")
    private String provider;
}
