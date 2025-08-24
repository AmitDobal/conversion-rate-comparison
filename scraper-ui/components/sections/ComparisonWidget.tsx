"use client";

import { ReactNode } from "react";
import AmountInput from "../currency/AmountInput";
import CurrencyDropdown from "../currency/CurrencyDropdown";
import ProviderComparisonTable from "../currency/ProviderComparisonTable";
import { Card, CardContent, CardHeader, CardTitle } from "../ui/card";

interface Provider {
  provider: string;
  rate: number;
  fee: number;
  recipientGets: number;
  logoUrl?: string;
}

interface ComparisonWidgetProps {
  amount: string;
  onAmountChange: (amount: string) => void;
  sourceCurrency: string;
  onSourceCurrencyChange: (currency: string) => void;
  targetCurrency: string;
  onTargetCurrencyChange: (currency: string) => void;
  providers: Provider[];
  loading?: boolean;
  children?: ReactNode;
}

export default function ComparisonWidget({
  amount,
  onAmountChange,
  sourceCurrency,
  onSourceCurrencyChange,
  targetCurrency,
  onTargetCurrencyChange,
  providers,
  loading = false,
  children,
}: ComparisonWidgetProps) {
  return (
    <Card className="shadow-lg">
      <CardHeader>
        <CardTitle className="text-center text-2xl font-bold">
          Compare Exchange Rates
        </CardTitle>
      </CardHeader>
      <CardContent className="p-8">
        {/* Input Fields */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-8">
          <AmountInput
            label="Amount"
            value={amount}
            onChange={onAmountChange}
          />
          <CurrencyDropdown
            label="From"
            value={sourceCurrency}
            onChange={onSourceCurrencyChange}
          />
          <CurrencyDropdown
            label="To"
            value={targetCurrency}
            onChange={onTargetCurrencyChange}
          />
        </div>

        {/* Comparison Table */}
        <ProviderComparisonTable
          providers={providers}
          sourceCurrency={sourceCurrency}
          targetCurrency={targetCurrency}
          loading={loading}
        />

        {/* Additional Content */}
        {children}
      </CardContent>
    </Card>
  );
}
