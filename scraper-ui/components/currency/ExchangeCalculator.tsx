"use client";

import { useState } from "react";
import { TrendingUp, Clock, Calculator } from "lucide-react";
import { currencies, getCurrencyByCode } from "../../data/currencies";
import { formatAmount } from "../../lib/formatters";
import { Card, CardContent, CardHeader, CardTitle } from "../ui/card";

interface ExchangeCalculatorProps {
  sourceCurrency: string;
  targetCurrency: string;
  amount: number;
  onSourceCurrencyChange: (currency: string) => void;
  onTargetCurrencyChange: (currency: string) => void;
  onAmountChange: (amount: number) => void;
}

export default function ExchangeCalculator({
  sourceCurrency,
  targetCurrency,
  amount,
  onSourceCurrencyChange,
  onTargetCurrencyChange,
  onAmountChange,
}: ExchangeCalculatorProps) {
  const [midMarketRate] = useState(87.331);
  const [lastUpdated] = useState("1 minute ago");

  const handleAmountChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const value = parseFloat(e.target.value.replace(/,/g, ""));
    if (!isNaN(value) && value >= 0) {
      onAmountChange(value);
    }
  };

  const handleSourceCurrencyChange = (
    e: React.ChangeEvent<HTMLSelectElement>
  ) => {
    const newSourceCurrency = e.target.value;
    if (newSourceCurrency === targetCurrency) {
      return;
    }
    onSourceCurrencyChange(newSourceCurrency);
  };

  const handleTargetCurrencyChange = (
    e: React.ChangeEvent<HTMLSelectElement>
  ) => {
    const newTargetCurrency = e.target.value;
    if (newTargetCurrency === sourceCurrency) {
      return;
    }
    onTargetCurrencyChange(newTargetCurrency);
  };

  return (
    <Card className="mb-6 sm:mb-8 shadow-lg py-4">
      <CardHeader className="pb-3">
        <CardTitle className="flex items-center gap-2 text-lg sm:text-xl">
          <Calculator className="w-5 h-5" />
          Exchange Calculator
        </CardTitle>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Currency Selection and Amount Input */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3 sm:gap-4">
          {/* Source Currency */}
          <div className="flex items-center gap-2 bg-muted rounded-lg px-3 py-2">
            <span className="text-lg sm:text-xl flex-shrink-0">
              {getCurrencyByCode(sourceCurrency)?.flag}
            </span>
            <select
              value={sourceCurrency}
              onChange={handleSourceCurrencyChange}
              className="bg-transparent border-none outline-none text-sm sm:text-base font-medium text-foreground flex-1 min-w-0">
              {currencies.map((currency) => (
                <option key={currency.code} value={currency.code}>
                  {currency.code} {currency.name}
                </option>
              ))}
            </select>
          </div>

          {/* Amount Input */}
          <div className="flex flex-col">
            <div className="flex items-center gap-2 bg-muted rounded-lg px-3 py-2">
              <input
                type="text"
                value={formatAmount(amount)}
                onChange={handleAmountChange}
                className="bg-transparent border-none outline-none text-lg sm:text-xl font-bold text-center flex-1 text-foreground min-w-0"
                placeholder="0"
              />
              <span className="text-sm sm:text-base font-medium text-muted-foreground whitespace-nowrap flex-shrink-0">
                {sourceCurrency}
              </span>
              <span className="text-lg sm:text-xl flex-shrink-0">
                {getCurrencyByCode(sourceCurrency)?.flag}
              </span>
            </div>
          </div>

          {/* Target Currency */}
          <div className="flex items-center gap-2 bg-muted rounded-lg px-3 py-2">
            <span className="text-lg sm:text-xl flex-shrink-0">
              {getCurrencyByCode(targetCurrency)?.flag}
            </span>
            <select
              value={targetCurrency}
              onChange={handleTargetCurrencyChange}
              className="bg-transparent border-none outline-none text-sm sm:text-base font-medium text-foreground flex-1 min-w-0">
              {currencies.map((currency) => (
                <option key={currency.code} value={currency.code}>
                  {currency.code} {currency.name}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Mid-market Rate */}
        <div className="flex flex-col lg:flex-row items-center justify-between gap-2 pt-3 border-t">
          <div className="flex items-center gap-2">
            <span className="text-sm sm:text-base font-medium text-foreground">
              1 {sourceCurrency} = {midMarketRate.toFixed(4)} {targetCurrency}
            </span>
            <div className="w-2 h-2 bg-primary rounded-full"></div>
          </div>
          <div className="flex flex-col sm:flex-row items-center gap-2 text-xs text-muted-foreground">
            <div className="flex items-center gap-1">
              <TrendingUp className="w-3 h-3 sm:w-4 sm:h-4" />
              <span>Mid-market rate</span>
            </div>
            {/* <div className="flex items-center gap-1">
              <Clock className="w-3 h-3 sm:w-4 sm:h-4" />
              <span>{lastUpdated}</span>
            </div> */}
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
