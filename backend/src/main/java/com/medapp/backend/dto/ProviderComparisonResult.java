package com.medapp.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Provider comparison result")
public class ProviderComparisonResult {

    @Schema(description = "Provider name", example = "Wise")
    private String provider;

    @Schema(description = "Exchange rate", example = "83.45")
    private BigDecimal rate;

    @Schema(description = "Transfer fee", example = "5.00")
    private BigDecimal fee;

    @Schema(description = "Amount recipient gets", example = "83450.00")
    private BigDecimal recipientGets;

    @Schema(description = "Provider logo URL")
    private String logoUrl;
}
