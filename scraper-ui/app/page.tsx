"use client";

import HeroSection from "../components/sections/HeroSection";
import TopConversionSection from "../components/sections/TopConversionSection";
import FooterDisclaimer from "../components/sections/FooterDisclaimer";

export default function Home() {
  const handleSignUp = () => {
    // Handle sign up logic
    console.log("Sign up clicked");
  };

  const handleViewMore = () => {
    // Handle view more logic - navigate to compare page
    window.location.href = "/compare";
  };

  const handleDataCollectionClick = () => {
    // Handle data collection link click
    console.log("Data collection clicked");
  };

  return (
    <div className="min-h-screen bg-background">
      {/* Hero Section */}
      <HeroSection onSignUp={handleSignUp} />

      {/* Top Conversion Section */}
      <TopConversionSection onViewMore={handleViewMore} />

      {/* Footer Disclaimer */}
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 pb-12">
        <FooterDisclaimer
          text="This applies when you pay in via ACH payments."
          linkText="How do we collect this data?"
          onLinkClick={handleDataCollectionClick}
        />
      </div>
    </div>
  );
}
