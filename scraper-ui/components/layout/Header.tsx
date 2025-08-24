"use client";

import { useState } from "react";
import Link from "next/link";
import Image from "next/image";
import { Button } from "../ui/Button";

export default function Header() {
  const [language, setLanguage] = useState("EN");

  const handleSignUp = () => {
    // Handle sign up logic
    console.log("Sign up clicked from header");
    // You can add navigation or modal logic here
  };

  return (
    <header className="bg-background border-b border-border">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          {/* Logo */}
          <Link href="/" className="flex items-center">
            <div className="relative w-32 h-8">
              <Image
                src="https://www.globalxbpay.com/_next/image?url=%2Fheader-logo.webp&w=256&q=75"
                alt="GlobalXBPay"
                width={128}
                height={32}
                className="object-contain"
                unoptimized
              />
            </div>
          </Link>

          {/* Navigation */}
          <nav className="hidden md:flex space-x-8">
            <Link
              href="/"
              className="text-foreground hover:text-primary transition-colors">
              Home
            </Link>
            <Link
              href="/compare"
              className="text-foreground hover:text-primary transition-colors">
              Compare
            </Link>
            <Link
              href="#"
              className="text-foreground hover:text-primary transition-colors">
              Personal
            </Link>
            <Link
              href="#"
              className="text-foreground hover:text-primary transition-colors">
              Help Center
            </Link>
            <Link
              href="#"
              className="text-foreground hover:text-primary transition-colors">
              About Us
            </Link>
          </nav>

          {/* Language and Sign Up */}
          <div className="flex items-center space-x-4">
            <div className="flex items-center space-x-2">
              <span className="text-2xl">🇺🇸</span>
              <select
                value={language}
                onChange={(e) => setLanguage(e.target.value)}
                className="text-foreground bg-transparent border-none outline-none">
                <option value="EN">EN</option>
                <option value="ES">ES</option>
                <option value="FR">FR</option>
              </select>
            </div>
            <Button onClick={handleSignUp} variant="default" size="sm">
              Sign Up
            </Button>
          </div>
        </div>
      </div>
    </header>
  );
}
