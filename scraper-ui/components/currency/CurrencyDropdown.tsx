"use client";

import { currencies, getCurrencyByCode } from "../../data/currencies";

interface CurrencyDropdownProps {
  label: string;
  value: string;
  onChange: (currencyCode: string) => void;
}

export default function CurrencyDropdown({
  label,
  value,
  onChange,
}: CurrencyDropdownProps) {
  return (
    <div>
      <label className="block text-sm font-medium text-foreground mb-2">
        {label}
      </label>
      <div className="relative">
        <select
          value={value}
          onChange={(e) => onChange(e.target.value)}
          className="w-full px-4 py-3 border border-input rounded-lg focus:ring-2 focus:ring-ring focus:border-transparent appearance-none bg-background text-foreground pr-12">
          {currencies.map((currency) => (
            <option key={currency.code} value={currency.code}>
              {currency.flag} {currency.code} {currency.name}
            </option>
          ))}
        </select>
        <div className="absolute inset-y-0 right-0 flex items-center pr-3 pointer-events-none">
          <span className="text-2xl">{getCurrencyByCode(value)?.flag}</span>
        </div>
      </div>
    </div>
  );
}
