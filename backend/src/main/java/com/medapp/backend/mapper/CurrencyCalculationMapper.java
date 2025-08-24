package com.medapp.backend.mapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Slf4j
@Component
public class CurrencyCalculationMapper {


    public BigDecimal calculateRecipientAmount(BigDecimal amount, BigDecimal rate, BigDecimal fee) {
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

}
