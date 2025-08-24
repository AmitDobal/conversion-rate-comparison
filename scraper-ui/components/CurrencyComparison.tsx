"use client";

import { useState, useEffect } from "react";
import { useCurrencyComparison } from "../hooks/useCurrencyComparison";
import PageHeader from "./sections/PageHeader";
import ExchangeCalculator from "./currency/ExchangeCalculator";
import ComparisonResults from "./currency/ComparisonResults";
import ComparisonFooter from "./sections/ComparisonFooter";

export default function CurrencyComparison() {
  const [sourceCurrency, setSourceCurrency] = useState("USD");
  const [targetCurrency, setTargetCurrency] = useState("INR");
  const [amount, setAmount] = useState(1000);

  const { results, loading, error, compareCurrencies } =
    useCurrencyComparison();

  // Auto-fetch comparison on mount and when parameters change
  useEffect(() => {
    const fetchComparison = async () => {
      await compareCurrencies({
        amount,
        sourceCurrency,
        targetCurrency,
      });
    };

    fetchComparison();
  }, [amount, sourceCurrency, targetCurrency, compareCurrencies]);

  return (
    <div className="min-h-screen bg-gradient-to-br from-background to-muted/30 py-4 sm:py-8">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Page Header */}
        <PageHeader
          title="Currency Exchange Comparison"
          description="Compare real-time exchange rates from multiple providers"
        />

        {/* Exchange Calculator */}
        <ExchangeCalculator
          sourceCurrency={sourceCurrency}
          targetCurrency={targetCurrency}
          amount={amount}
          onSourceCurrencyChange={setSourceCurrency}
          onTargetCurrencyChange={setTargetCurrency}
          onAmountChange={setAmount}
        />

        {/* Comparison Results */}
        <ComparisonResults
          results={results}
          loading={loading}
          error={error}
          sourceCurrency={sourceCurrency}
          targetCurrency={targetCurrency}
        />

        {/* Footer */}
        <ComparisonFooter />
      </div>
    </div>
  );
}
