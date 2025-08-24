"use client";

import Image from "next/image";
import { getCurrencyByCode } from "../../data/currencies";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "../ui/table";
import LoadingSpinner from "../ui/LoadingSpinner";

interface Provider {
  provider: string;
  rate: number;
  fee: number;
  recipientGets: number;
  logoUrl?: string;
}

interface ProviderComparisonTableProps {
  providers: Provider[];
  sourceCurrency: string;
  targetCurrency: string;
  loading?: boolean;
}

export default function ProviderComparisonTable({
  providers,
  sourceCurrency,
  targetCurrency,
  loading = false,
}: ProviderComparisonTableProps) {
  const formatCurrency = (value: number, currencyCode: string) => {
    const currency = getCurrencyByCode(currencyCode);
    const symbol = currency?.symbol || currencyCode;
    return `${symbol}${value.toLocaleString("en-US", {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    })}`;
  };

  if (loading) {
    return (
      <div className="text-center py-12">
        <LoadingSpinner size="lg" text="Loading comparison data..." />
      </div>
    );
  }

  return (
    <div className="rounded-md border">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead className="font-semibold">Provider</TableHead>
            <TableHead className="font-semibold">Rate</TableHead>
            <TableHead className="font-semibold">Fee</TableHead>
            <TableHead className="font-semibold">Recipient Gets</TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {providers.map((provider, index) => {
            const isGlobalXBPay = provider.provider
              .toLowerCase()
              .includes("globalxbpay");
            const isBestRate = index === 0; // First provider is best

            return (
              <TableRow
                key={provider.provider}
                className={
                  isGlobalXBPay
                    ? "bg-primary/20 border-l-4 border-l-primary"
                    : isBestRate
                    ? "bg-accent/50"
                    : ""
                }>
                <TableCell>
                  <div className="flex items-center space-x-3">
                    {provider.logoUrl ? (
                      <div className="relative w-28 h-12  items-center justify-center flex">
                        <Image
                          src={provider.logoUrl}
                          alt={provider.provider}
                         className="object-contain max-h-10 sm:max-h-12 max-w-16 sm:max-w-20"
                          width={80}
                          height={48}
                          unoptimized
                        />
                      </div>
                    ) : (
                      <div className="w-12 h-12 bg-primary/10 rounded-lg flex items-center justify-center">
                        <span className="text-lg font-bold text-primary">
                          {provider.provider.charAt(0)}
                        </span>
                      </div>
                    )}
                    {/* <div className="flex flex-col">
                      <span className="font-medium text-xs">
                        {provider.provider}
                      </span>
                      {isGlobalXBPay && (
                        <span className="text-xs text-primary font-medium">
                          Our Rate
                        </span>
                      )}
                      {isBestRate && !isGlobalXBPay && (
                        <span className="text-xs text-green-600 font-medium">
                          Best Rate
                        </span>
                      )}
                    </div> */}
                  </div>
                </TableCell>
                <TableCell>
                  <div className="font-semibold">
                    {provider.rate.toFixed(4)}
                  </div>
                  <div className="text-xs text-muted-foreground">
                    1 {sourceCurrency} → {targetCurrency}
                  </div>
                </TableCell>
                <TableCell>
                  <div className="text-foreground">
                    {provider.fee > 0
                      ? formatCurrency(provider.fee, sourceCurrency)
                      : "Free"}
                  </div>
                </TableCell>
                <TableCell>
                  <div className="font-semibold text-lg">
                    {formatCurrency(provider.recipientGets, targetCurrency)}
                  </div>
                </TableCell>
              </TableRow>
            );
          })}
        </TableBody>
      </Table>
    </div>
  );
}
