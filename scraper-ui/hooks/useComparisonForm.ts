"use client";

import { useState, useEffect } from "react";
import { useCurrencyComparison } from "./useCurrencyComparison";
import { formatAmount, parseAmount } from "../lib/formatters";

export const useComparisonForm = () => {
  const [sourceCurrency, setSourceCurrency] = useState("USD");
  const [targetCurrency, setTargetCurrency] = useState("INR");
  const [amount, setAmount] = useState(1000);
  const [formattedAmount, setFormattedAmount] = useState(formatAmount(1000));

  const { results, loading, compareCurrencies } = useCurrencyComparison();

  // Update formatted amount when amount changes
  useEffect(() => {
    setFormattedAmount(formatAmount(amount));
  }, [amount]);

  // Fetch comparison data when parameters change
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

  const handleAmountChange = (value: string) => {
    const parsedAmount = parseAmount(value);
    if (parsedAmount >= 0) {
      setAmount(parsedAmount);
      setFormattedAmount(value);
    }
  };

  const handleSourceCurrencyChange = (currency: string) => {
    setSourceCurrency(currency);
  };

  const handleTargetCurrencyChange = (currency: string) => {
    setTargetCurrency(currency);
  };

  return {
    sourceCurrency,
    targetCurrency,
    amount,
    formattedAmount,
    results,
    loading,
    handleAmountChange,
    handleSourceCurrencyChange,
    handleTargetCurrencyChange,
  };
};
