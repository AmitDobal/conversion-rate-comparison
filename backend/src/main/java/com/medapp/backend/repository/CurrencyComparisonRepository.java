package com.medapp.backend.repository;

import com.medapp.backend.entity.CurrencyComparisonEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CurrencyComparisonRepository extends JpaRepository<CurrencyComparisonEntity, Long> {

        @Query("SELECT c FROM CurrencyComparisonEntity c " +
                        "WHERE c.amount = :amount " +
                        "AND c.sourceCurrency = :sourceCurrency " +
                        "AND c.targetCurrency = :targetCurrency " +
                        "AND c.expiresAt > :now " +
                        "AND c.isActive = true " +
                        "ORDER BY c.updatedAt DESC")
        List<CurrencyComparisonEntity> findValidComparisonByAmount(
                        @Param("amount") BigDecimal amount,
                        @Param("sourceCurrency") String sourceCurrency,
                        @Param("targetCurrency") String targetCurrency,
                        @Param("now") LocalDateTime now);

        @Query("SELECT c FROM CurrencyComparisonEntity c " +
                        "WHERE c.expiresAt <= :now " +
                        "AND c.isActive = true")
        List<CurrencyComparisonEntity> findExpiredComparisons(@Param("now") LocalDateTime now);

        @Query("SELECT c FROM CurrencyComparisonEntity c " +
                        "WHERE c.updatedAt < :cutoffTime " +
                        "AND c.isActive = true")
        List<CurrencyComparisonEntity> findStaleComparisons(@Param("cutoffTime") LocalDateTime cutoffTime);

        @Query("SELECT DISTINCT c.amount FROM CurrencyComparisonEntity c " +
                        "WHERE c.sourceCurrency = :sourceCurrency " +
                        "AND c.targetCurrency = :targetCurrency " +
                        "AND c.isActive = true " +
                        "ORDER BY c.amount ASC")
        List<BigDecimal> findAvailableAmounts(
                        @Param("sourceCurrency") String sourceCurrency,
                        @Param("targetCurrency") String targetCurrency);

}
