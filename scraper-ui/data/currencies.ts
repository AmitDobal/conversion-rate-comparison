export interface Currency {
  code: string;
  name: string;
  flag: string;
  symbol: string;
}

export const currencies: Currency[] = [
  {
    code: "USD",
    name: "US dollar",
    flag: "🇺🇸",
    symbol: "$",
  },
  {
    code: "INR",
    name: "Indian rupee",
    flag: "🇮🇳",
    symbol: "₹",
  },
  {
    code: "EUR",
    name: "Euro",
    flag: "🇪🇺",
    symbol: "€",
  },
  {
    code: "GBP",
    name: "British pound",
    flag: "🇬🇧",
    symbol: "£",
  },
  {
    code: "CAD",
    name: "Canadian dollar",
    flag: "🇨🇦",
    symbol: "C$",
  },
  {
    code: "AUD",
    name: "Australian dollar",
    flag: "🇦🇺",
    symbol: "A$",
  },
];

export const getCurrencyByCode = (code: string): Currency | undefined => {
  return currencies.find((currency) => currency.code === code);
};
