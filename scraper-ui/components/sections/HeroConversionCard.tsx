"use client";

import { useState, useEffect } from "react";
import { Button } from "../ui/Button";
import { Card, CardContent } from "../ui/card";
import {
  currencyService,
  CurrencyComparisonRequest,
} from "../../services/currencyService";

interface HeroConversionCardProps {
  onSignUp?: () => void;
}

const SUPPORTED_CURRENCIES = [
  { code: "USD", name: "US Dollar", flag: "🇺🇸" },
  { code: "USDT", name: "Tether", flag: "🇺🇸" },
  { code: "USDC", name: "USD Coin", flag: "🇺🇸" },
];

export default function HeroConversionCard({
  onSignUp,
}: HeroConversionCardProps) {
  const [sourceAmount, setSourceAmount] = useState<number>(1);
  const [sourceCurrency, setSourceCurrency] = useState<string>("USD");
  const [exchangeRate, setExchangeRate] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [isSupported, setIsSupported] = useState<boolean>(true);

  const fetchExchangeRate = async (amount: number, currency: string) => {
    try {
      setLoading(true);
      setError(null);
      setIsSupported(true);

      const request: CurrencyComparisonRequest = {
        amount,
        sourceCurrency: currency,
        targetCurrency: "INR",
        provider: "GLOBALXBPAY",
      };

      const response = await currencyService.getGlobalXBPayConversion(request);

      if (response && response.status === "SUCCESS") {
        setExchangeRate(response.data.rate);
        setError(null);
        setIsSupported(true);
      } else {
        // GlobalXBPay doesn't support this currency pair
        setExchangeRate(85.94); // Fallback rate
        setError(null);
        setIsSupported(false);
      }
    } catch (err) {
      console.error("Error fetching exchange rate:", err);
      setError("Unable to load exchange rate");
      setExchangeRate(85.94); // Fallback rate
      setIsSupported(false);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchExchangeRate(sourceAmount, sourceCurrency);
  }, [sourceAmount, sourceCurrency]);

  const handleAmountChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = parseFloat(e.target.value);
    if (!isNaN(value) && value >= 0) {
      setSourceAmount(value);
    }
  };

  const handleCurrencyChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const newCurrency = e.target.value;
    // Since this is always converting to INR, we don't need to check for same currency
    // But we can add validation if needed in the future
    setSourceCurrency(newCurrency);
  };

  const formatRate = (rate: number) => {
    return rate.toFixed(2);
  };

  const formatAmount = (amount: number) => {
    return amount.toLocaleString("en-US", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    });
  };

  const recipientAmount = exchangeRate
    ? sourceAmount * exchangeRate
    : sourceAmount * 85.94;
  const selectedCurrency = SUPPORTED_CURRENCIES.find(
    (c) => c.code === sourceCurrency
  );

  return (
    <Card className="relative w-80 mx-auto shadow-2xl">
      <CardContent className="p-6">
        {/* App Header */}
        <div className="text-center mb-4">
          <h3 className="text-lg font-bold text-foreground">Global XBPay</h3>
          <p className="text-sm text-muted-foreground">
            Today&apos;s Exchange Rate
          </p>
        </div>

        {/* Exchange Rate Content */}
        <div className="space-y-4">
          <p className="text-sm text-muted-foreground text-center">
            Check real-time rates and make smarter transfers.
          </p>

          {/* Currency Inputs */}
          <div className="space-y-3">
            <div className="bg-muted rounded-lg p-3">
              <div className="text-xs text-muted-foreground mb-1">You send</div>
              <div className="flex items-center justify-between">
                <input
                  type="number"
                  value={sourceAmount}
                  onChange={handleAmountChange}
                  className="bg-transparent border-none outline-none text-lg font-semibold w-20 text-foreground"
                  placeholder="1"
                  min="0"
                  step="0.01"
                />
                <div className="flex items-center gap-2">
                  <span className="text-2xl">{selectedCurrency?.flag}</span>
                  <select
                    value={sourceCurrency}
                    onChange={handleCurrencyChange}
                    className="bg-transparent border-none outline-none text-sm font-medium text-foreground">
                    {SUPPORTED_CURRENCIES.map((currency) => (
                      <option key={currency.code} value={currency.code}>
                        {currency.code}
                      </option>
                    ))}
                  </select>
                </div>
              </div>
            </div>

            <div className="bg-muted rounded-lg p-3">
              <div className="text-xs text-muted-foreground mb-1">
                Recipient gets
              </div>
              <div className="flex items-center justify-between">
                <span className="text-lg font-semibold">
                  {loading ? "..." : formatAmount(recipientAmount)}
                </span>
                <div className="flex items-center gap-2">
                  <span className="text-2xl">🇮🇳</span>
                  <span className="text-sm font-medium">INR</span>
                </div>
              </div>
            </div>
          </div>

          {/* Rate Info */}
          <div className="text-center">
            <p className="text-xs text-muted-foreground">
              Today&apos;s Rate 1 {sourceCurrency} ={" "}
              {loading ? "..." : formatRate(exchangeRate || 85.94)} INR
            </p>
            {!isSupported && (
              <p className="text-xs text-amber-600 mt-1">
                ⚠️ Estimated rate - GlobalXBPay doesn&apos;t support{" "}
                {sourceCurrency}/INR
              </p>
            )}
            {error && <p className="text-xs text-destructive mt-1">{error}</p>}
            <button className="text-primary text-xs underline mt-1">
              Compare Rates
            </button>
          </div>

          {/* CTA */}
          <div className="text-center">
            <p className="text-sm text-foreground mb-3">
              Sign up now & get 0% fee on your first transfer.
            </p>
            <div className="space-y-2">
              <Button
                variant="default"
                size="sm"
                className="w-full"
                onClick={onSignUp}>
                Sign up with Google
              </Button>
              <Button variant="outline" size="sm" className="w-full">
                Login
              </Button>
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
