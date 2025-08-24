"use client";

import { Card, CardContent } from "../ui/card";

export default function ComparisonFooter() {
  return (
    <div className="mt-6 sm:mt-8 text-center">
      <Card className="bg-muted/30">
        <CardContent className="p-4 sm:p-6">
          <p className="text-xs sm:text-sm text-muted-foreground">
            The above information applies when you pay in via bank transfer.{" "}
            <a
              href="#"
              className="underline hover:text-foreground transition-colors">
              How do we collect these data?
            </a>
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
