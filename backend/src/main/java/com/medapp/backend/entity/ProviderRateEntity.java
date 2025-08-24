package com.medapp.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "provider_rates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderRateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_comparison_id", nullable = false)
    private CurrencyComparisonEntity currencyComparison;

    @Column(nullable = false)
    private String provider;

    @Column(precision = 19, scale = 6)
    private BigDecimal rate;

    @Column(precision = 19, scale = 2)
    private BigDecimal fee;

    @Column(name = "logo_url")
    private String logoUrl;
}
