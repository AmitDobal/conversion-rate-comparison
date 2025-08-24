"use client";

import { Info, Calculator } from "lucide-react";
import Image from "next/image";
import { cn } from "../../lib/utils";
import { formatCurrency } from "../../lib/formatters";
import LoadingSpinner from "../ui/LoadingSpinner";
import { Card, CardContent, CardHeader, CardTitle } from "../ui/card";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "../ui/table";
import { Button } from "../ui/Button";
import { Badge } from "../ui/badge";

interface Provider {
  provider: string;
  rate: number;
  fee: number;
  recipientGets: number;
  logoUrl?: string;
}

interface ComparisonResultsProps {
  results: Provider[];
  loading: boolean;
  error: string | null;
  sourceCurrency: string;
  targetCurrency: string;
}

export default function ComparisonResults({
  results,
  loading,
  error,
  sourceCurrency,
  targetCurrency,
}: ComparisonResultsProps) {
  const getBestRate = () => {
    if (results.length === 0) return null;
    return results.reduce((best, current) =>
      current.rate > best.rate ? current : best
    );
  };

  const bestRate = getBestRate();

  // Sort results by recipient gets in descending order
  const sortedResults = [...results].sort(
    (a, b) => b.recipientGets - a.recipientGets
  );

  return (
    <Card className="shadow-lg py-0">
      <CardHeader className="bg-primary text-primary-foreground rounded-t-lg py-4">
        <CardTitle className="text-base sm:text-lg flex items-center gap-2">
          <Calculator className="w-4 h-4 sm:w-5 sm:h-5" />
          Provider Comparison
        </CardTitle>
      </CardHeader>
      <CardContent className="p-0">
        {loading ? (
          <div className="p-8 sm:p-12">
            <LoadingSpinner size="lg" text="Loading comparison data..." />
          </div>
        ) : error ? (
          <div className="p-8 sm:p-12 text-center">
            <div className="text-muted-foreground mb-4">
              <Info className="w-8 h-8 sm:w-12 sm:h-12 mx-auto" />
            </div>
            <p className="text-muted-foreground text-sm sm:text-base mb-4">
              {error}
            </p>
            <div className="space-y-2">
              <p className="text-xs text-muted-foreground">
                Try different currencies or check back later.
              </p>
              <Button
                variant="outline"
                className="mt-4"
                onClick={() => window.location.reload()}>
                Try Again
              </Button>
            </div>
          </div>
        ) : results.length > 0 ? (
          <div className="overflow-x-auto">
            <Table>
              <TableHeader>
                <TableRow className="bg-muted/50">
                  <TableHead className="font-semibold text-xs sm:text-sm">
                    Provider
                  </TableHead>
                  <TableHead className="font-semibold text-center text-xs sm:text-sm">
                    Rate
                  </TableHead>
                  <TableHead className="font-semibold text-center text-xs sm:text-sm">
                    Fee
                  </TableHead>
                  <TableHead className="font-semibold text-center text-xs sm:text-sm">
                    Recipient Gets
                  </TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {sortedResults.map((provider) => {
                  const isBestRate = bestRate?.provider === provider.provider;
                  const isGlobalXBPay = provider.provider
                    .toLowerCase()
                    .includes("globalxbpay");
                  const difference =
                    provider.recipientGets - (bestRate?.recipientGets || 0);

                  return (
                    <TableRow
                      key={provider.provider}
                      className={cn(
                        isGlobalXBPay &&
                          "bg-primary/5 border-l-4 border-l-primary",
                        isBestRate && !isGlobalXBPay && "bg-accent/30"
                      )}>
                      <TableCell className="pl-4 sm:pl-6">
                        <div className="flex items-center">
                          {provider.logoUrl ? (
                            <div className="relative w-16 h-10 sm:w-20 sm:h-12 flex items-center justify-center">
                              <Image
                                src={provider.logoUrl}
                                alt={provider.provider}
                                width={80}
                                height={48}
                                className="object-contain max-h-10 sm:max-h-12 max-w-16 sm:max-w-20"
                                unoptimized
                              />
                            </div>
                          ) : (
                            <div className="w-16 h-10 sm:w-20 sm:h-12 bg-primary/10 rounded flex items-center justify-center">
                              <span className="text-base sm:text-lg font-bold text-primary">
                                {provider.provider.charAt(0)}
                              </span>
                            </div>
                          )}
                          <div className="ml-3 sm:ml-4 flex flex-col">
                            {isGlobalXBPay && (
                              <Badge
                                variant="secondary"
                                className="text-[10px] w-fit px-1.5 py-0.5">
                                Our Rate
                              </Badge>
                            )}
                            {isBestRate && !isGlobalXBPay && (
                              <Badge
                                variant="default"
                                className="text-[10px] w-fit px-1.5 py-0.5">
                                Best Rate
                              </Badge>
                            )}
                          </div>
                        </div>
                      </TableCell>
                      <TableCell className="text-center">
                        <div className="flex flex-col items-center">
                          <span className="font-semibold text-xs sm:text-sm">
                            {provider.rate.toFixed(4)}
                          </span>
                          <span className="text-xs text-muted-foreground">
                            1 {sourceCurrency} → {targetCurrency}
                          </span>
                        </div>
                      </TableCell>
                      <TableCell className="text-center">
                        <div className="flex flex-col items-center">
                          <span className="font-medium text-xs sm:text-sm">
                            {provider.fee > 0
                              ? formatCurrency(provider.fee, sourceCurrency)
                              : "Free"}
                          </span>
                          <span className="text-xs text-muted-foreground">
                            {provider.fee > 0 ? "Transparent fee" : "No fee"}
                          </span>
                        </div>
                      </TableCell>
                      <TableCell className="text-center">
                        <div className="flex flex-col items-center">
                          <span className="font-semibold text-sm sm:text-lg">
                            {formatCurrency(
                              provider.recipientGets,
                              targetCurrency
                            )}
                          </span>
                          {!isBestRate && difference !== 0 && (
                            <span
                              className={cn(
                                "text-xs",
                                difference < 0
                                  ? "text-destructive"
                                  : "text-primary"
                              )}>
                              {difference > 0 ? "+" : ""}
                              {formatCurrency(difference, targetCurrency)}
                            </span>
                          )}
                        </div>
                      </TableCell>
                    </TableRow>
                  );
                })}
              </TableBody>
            </Table>
          </div>
        ) : (
          <div className="p-8 sm:p-12 text-center">
            <p className="text-muted-foreground">
              No comparison data available
            </p>
          </div>
        )}
      </CardContent>
    </Card>
  );
}
