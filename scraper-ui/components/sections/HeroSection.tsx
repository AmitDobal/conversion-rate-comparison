"use client";

import { ArrowRight } from "lucide-react";
import { Button } from "../ui/Button";
import HeroConversionCard from "./HeroConversionCard";

interface HeroSectionProps {
  onSignUp?: () => void;
}

export default function HeroSection({ onSignUp }: HeroSectionProps) {
  return (
    <section className="bg-gradient-to-br from-muted/50 to-accent/50 py-20">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="grid lg:grid-cols-2 gap-12 items-center">
          {/* Left Content */}
          <div>
            <h1 className="text-4xl md:text-5xl font-bold text-foreground mb-6">
              Send Money. No Stress.
              <br />
              <span className="text-primary">Just Speed & Security.</span>
            </h1>
            <p className="text-xl text-muted-foreground mb-8 leading-relaxed">
              Move money across borders instantly with zero hidden fees, no
              delays, and total transparency. Whether it&apos;s for family,
              savings, or investments, we have got you covered with
              lightning-fast, secure transfers that just work.
            </p>

            {/* App Download Buttons */}
            <div className="flex flex-col sm:flex-row gap-4">
              <Button
                variant="default"
                size="lg"
                className="bg-foreground text-background hover:bg-foreground/90"
                onClick={onSignUp}>
                <span className="text-2xl">🍎</span>
                <div className="text-left">
                  <div className="text-xs">Download on the</div>
                  <div className="text-sm font-semibold">App Store</div>
                </div>
                <ArrowRight className="w-4 h-4" />
              </Button>
              <Button
                variant="outline"
                size="lg"
                className="bg-background text-foreground border-border hover:bg-accent"
                onClick={onSignUp}>
                <span className="text-2xl">🤖</span>
                <div className="text-left">
                  <div className="text-xs">Get it on</div>
                  <div className="text-sm font-semibold">Google Play</div>
                </div>
                <ArrowRight className="w-4 h-4" />
              </Button>
            </div>
          </div>

          {/* Right Content - Mobile App Mockups */}
          <div className="relative">
            {/* Main Phone Mockup with Real-time Exchange Rate */}
            <HeroConversionCard onSignUp={onSignUp} />

            {/* Notification Bubble */}
            <div className="absolute -top-4 -left-4 bg-foreground text-background rounded-lg p-3 shadow-lg">
              <div className="flex items-center gap-2">
                <div className="w-6 h-6 bg-primary rounded-full"></div>
                <div className="text-xs">
                  <div>Sent $ 293, Received</div>
                  <div className="font-semibold">INR 28,531.65</div>
                  <div className="text-muted-foreground">INR 25,529.09</div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
