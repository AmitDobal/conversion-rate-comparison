# Currency Comparison Interface

A modern, responsive currency exchange comparison tool built with Next.js, TypeScript, and Tailwind CSS.

## Features

- **Real-time Currency Comparison**: Compare exchange rates from multiple providers
- **Interactive Currency Selection**: Choose from USD, INR, EUR, GBP, CAD, and AUD
- **Dynamic Amount Input**: Enter any amount to see real-time comparisons
- **Provider Logos**: Visual representation of each currency provider
- **Best Rate Highlighting**: Automatically highlights the provider with the best rate
- **Mobile Responsive**: Optimized for all device sizes
- **Loading States**: Smooth loading and error handling

## API Integration

The interface integrates with the backend API endpoint:

```
POST http://localhost:8080/api/v1/currency-comparison/compare
```

### Request Format

```json
{
  "amount": 10000,
  "sourceCurrency": "USD",
  "targetCurrency": "INR",
  "provider": "WISE"
}
```

### Response Format

```json
{
  "status": "SUCCESS",
  "message": "Successfully retrieved comparison data from 8 providers",
  "data": [
    {
      "provider": "Wise",
      "rate": 87.331,
      "fee": 52.96,
      "recipientGets": 868684.95024,
      "logoUrl": "https://wise.com/public-resources/assets/logos/wise-personal/logo.svg"
    }
  ],
  "timestamp": "2025-08-23T13:37:45.412526",
  "error": null
}
```

## Project Structure

```
scraper-ui/
├── app/
│   ├── page.tsx                 # Main page component
│   ├── layout.tsx               # Root layout
│   └── globals.css              # Global styles
├── components/
│   └── CurrencyComparison.tsx   # Main comparison component
├── hooks/
│   └── useCurrencyComparison.ts # Custom hook for API calls
├── services/
│   └── currencyService.ts       # API service layer
├── data/
│   └── currencies.ts            # Currency data and utilities
└── lib/
    └── utils.ts                 # Utility functions
```

## Technologies Used

- **Next.js 15.5.0**: React framework with App Router
- **TypeScript**: Type-safe development
- **Tailwind CSS**: Utility-first CSS framework
- **Lucide React**: Icon library
- **Axios**: HTTP client for API calls

## Getting Started

1. **Install Dependencies**:

   ```bash
   npm install
   ```

2. **Start Development Server**:

   ```bash
   npm run dev
   ```

3. **Build for Production**:

   ```bash
   npm run build
   ```

4. **Run Linting**:
   ```bash
   npm run lint
   ```

## Usage

1. Select source and target currencies from the dropdown menus
2. Enter the amount you want to send
3. View real-time comparison of exchange rates from multiple providers
4. The best rate is automatically highlighted with a green indicator
5. Click "Send money" on the best provider to proceed

## Design Features

- **Mobile-First Approach**: Responsive design that works on all devices
- **Consistent Color Scheme**: Uses primary, secondary, and accent colors from Tailwind
- **Accessibility**: Proper ARIA labels and keyboard navigation
- **Performance**: Optimized images and efficient rendering
- **Error Handling**: Graceful error states and loading indicators

## API Requirements

Make sure your backend API is running on `http://localhost:8080` and supports CORS for the frontend to communicate properly.
