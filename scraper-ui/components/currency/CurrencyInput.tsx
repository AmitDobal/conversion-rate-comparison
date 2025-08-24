"use client";

import { currencies, getCurrencyByCode } from "../../data/currencies";

interface CurrencyInputProps {
  label: string;
  value: string;
  onChange: (value: string) => void;
  currencyCode: string;
  onCurrencyChange: (currencyCode: string) => void;
  placeholder?: string;
  readOnly?: boolean;
}

export default function CurrencyInput({
  label,
  value,
  onChange,
  currencyCode,
  onCurrencyChange,
  placeholder = "0",
  readOnly = false,
}: CurrencyInputProps) {
  return (
    <div>
      <label className="block text-sm font-medium text-foreground mb-2">
        {label}
      </label>
      <div className="relative">
        <input
          type="text"
          value={value}
          onChange={(e) => onChange(e.target.value)}
          placeholder={placeholder}
          readOnly={readOnly}
          className="w-full px-4 py-3 border border-input rounded-lg focus:ring-2 focus:ring-ring focus:border-transparent bg-background text-foreground placeholder:text-muted-foreground"
        />
        <div className="absolute inset-y-0 right-0 flex items-center pr-3 pointer-events-none">
          <span className="text-2xl">
            {getCurrencyByCode(currencyCode)?.flag}
          </span>
        </div>
      </div>
      <div className="mt-2">
        <select
          value={currencyCode}
          onChange={(e) => onCurrencyChange(e.target.value)}
          className="w-full px-3 py-2 border border-input rounded-lg focus:ring-2 focus:ring-ring focus:border-transparent appearance-none text-sm bg-background text-foreground">
          {currencies.map((currency) => (
            <option key={currency.code} value={currency.code}>
              {currency.code} {currency.name}
            </option>
          ))}
        </select>
      </div>
    </div>
  );
}
