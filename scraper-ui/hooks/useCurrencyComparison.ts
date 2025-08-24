import { useState, useCallback } from "react";
import {
  currencyService,
  CurrencyComparisonRequest,
  ProviderComparisonResult,
} from "../services/currencyService";

interface UseCurrencyComparisonReturn {
  results: ProviderComparisonResult[];
  loading: boolean;
  error: string | null;
  compareCurrencies: (request: CurrencyComparisonRequest) => Promise<void>;
}

export const useCurrencyComparison = (): UseCurrencyComparisonReturn => {
  const [results, setResults] = useState<ProviderComparisonResult[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const compareCurrencies = useCallback(
    async (request: CurrencyComparisonRequest) => {
      setLoading(true);
      setError(null);

      // Validate same currency conversion
      if (request.sourceCurrency === request.targetCurrency) {
        setError("Please select different currencies for conversion");
        setResults([]);
        setLoading(false);
        return;
      }

      try {
        const results = await currencyService.getComparisonWithGlobalXBPay(
          request
        );
        setResults(results);

        // If no results at all, show a helpful message
        if (results.length === 0) {
          setError("Rates unavailable for this currency pair");
        }
      } catch (err) {
        setError(
          err instanceof Error
            ? err.message
            : "Temporary issue. Please try again."
        );
        setResults([]);
      } finally {
        setLoading(false);
      }
    },
    []
  );

  return {
    results,
    loading,
    error,
    compareCurrencies,
  };
};
