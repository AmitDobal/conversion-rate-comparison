package com.medapp.backend.mapper;

import com.medapp.backend.dto.ProviderComparisonResult;
import com.medapp.backend.entity.CurrencyComparisonEntity;
import com.medapp.backend.entity.ProviderRateEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurrencyComparisonMapper {

        private final CurrencyCalculationMapper calculationMapper;

        public List<ProviderComparisonResult> convertToDtoList(CurrencyComparisonEntity data,
                        BigDecimal requestAmount) {
                var entities = data.getProviderRates().stream().map((e) -> {
                        if (data.getSourceCurrency().equals("INR") && data.getTargetCurrency().equals("USD")) {
                                e.setRate((new BigDecimal(1)).divide(e.getRate(), 6, RoundingMode.HALF_UP));
                        }
                        return e;
                }).toList();
                return entities.stream()
                                .map(entity -> convertToDto(entity, requestAmount))
                                .toList();
        }

        public ProviderComparisonResult convertToDto(ProviderRateEntity entity, BigDecimal requestAmount) {
                BigDecimal recipientGets = calculationMapper.calculateRecipientAmount(requestAmount, entity.getRate(),
                                entity.getFee());

                return ProviderComparisonResult.builder()
                                .provider(entity.getProvider())
                                .rate(entity.getRate())
                                .fee(entity.getFee())
                                .recipientGets(recipientGets)
                                .logoUrl(entity.getLogoUrl())
                                .build();
        }

        public List<ProviderRateEntity> convertToEntityList(List<ProviderComparisonResult> dtos,
                        CurrencyComparisonEntity data) {
                return dtos.stream()
                                .map(dto -> convertToEntity(dto, data))
                                .toList();
        }

        public ProviderRateEntity convertToEntity(ProviderComparisonResult dto, CurrencyComparisonEntity data) {
                return ProviderRateEntity.builder()
                                .currencyComparison(data)
                                .provider(dto.getProvider())
                                .rate(dto.getRate())
                                .fee(dto.getFee())
                                .logoUrl(dto.getLogoUrl())
                                .build();
        }
}
