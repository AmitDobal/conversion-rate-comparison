"use client";

import { ArrowRight } from "lucide-react";
import { Button } from "../ui/Button";
import { useComparisonForm } from "../../hooks/useComparisonForm";
import ComparisonWidget from "./ComparisonWidget";

interface TopConversionSectionProps {
  onViewMore?: () => void;
}

export default function TopConversionSection({
  onViewMore,
}: TopConversionSectionProps) {
  const {
    sourceCurrency,
    targetCurrency,
    formattedAmount,
    results,
    loading,
    handleAmountChange,
    handleSourceCurrencyChange,
    handleTargetCurrencyChange,
  } = useComparisonForm();

  const top3Results = results.slice(0, 3);

  return (
    <section className="py-20 bg-background">
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Section Header */}
        <div className="text-center mb-12">
          <h2 className="text-3xl md:text-4xl font-bold text-foreground mb-4">
            100% TRANSPARENT PRICING
          </h2>
          <p className="text-xl text-muted-foreground max-w-3xl mx-auto leading-relaxed">
            Banks and other providers inflate the mid-market exchange rate to
            hide fees and make you pay more. Not GlobalXBPay. You&apos;ll always
            get our stand-out rate, like the one on Google.
          </p>
        </div>

        {/* Send Money Button */}
        <div className="text-center mb-12">
          <Button variant="default" size="lg" onClick={onViewMore}>
            Send money now
            <ArrowRight className="w-4 h-4" />
          </Button>
        </div>

        {/* Comparison Widget */}
        <ComparisonWidget
          amount={formattedAmount}
          onAmountChange={handleAmountChange}
          sourceCurrency={sourceCurrency}
          onSourceCurrencyChange={handleSourceCurrencyChange}
          targetCurrency={targetCurrency}
          onTargetCurrencyChange={handleTargetCurrencyChange}
          providers={top3Results}
          loading={loading}>
          {/* Show more providers link */}
          <div className="text-center mt-6">
            <Button
              variant="link"
              onClick={onViewMore}
              className="text-primary hover:text-primary/80">
              Show more providers
              <ArrowRight className="w-4 h-4" />
            </Button>
          </div>
        </ComparisonWidget>
      </div>
    </section>
  );
}
