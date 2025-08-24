# Component Structure

This directory contains all reusable components organized by functionality and purpose.

## Directory Structure

```
components/
├── layout/           # Layout components (Header, Footer, etc.)
├── ui/              # Basic UI components (Button, LoadingSpinner, etc.)
├── currency/        # Currency-specific components
├── sections/        # Page section components
├── index.ts         # Component exports
└── README.md        # This file
```

## Component Categories

### Layout Components (`/layout`)

- **Header**: Main navigation header with logo, menu, and sign-up button

### UI Components (`/ui`)

- **Button**: Reusable button component with variants (primary, secondary, outline)
- **LoadingSpinner**: Loading spinner with customizable size and color

### Currency Components (`/currency`)

- **AmountInput**: Input field for currency amounts
- **CurrencyInput**: Input field with currency selection dropdown
- **ProviderComparisonTable**: Table displaying currency provider comparisons

### Section Components (`/sections`)

- **HeroSection**: Hero section with title, subtitle, and CTA button
- **ComparisonWidget**: Main comparison widget with inputs and table
- **FooterDisclaimer**: Footer disclaimer with link

### Main Components

- **CurrencyComparison**: Complete currency comparison page component

## Usage Examples

### Basic Button Usage

```tsx
import { Button } from "../components";

<Button variant="primary" size="lg" onClick={handleClick}>
  Click me
</Button>;
```

### Currency Input Usage

```tsx
import { CurrencyInput } from "../components";

<CurrencyInput
  label="From"
  value=""
  onChange={() => {}}
  currencyCode="USD"
  onCurrencyChange={setCurrency}
  readOnly
/>;
```

### Hero Section Usage

```tsx
import { HeroSection } from "../components";

<HeroSection
  title="100% TRANSPARENT PRICING"
  subtitle="Your subtitle here"
  ctaText="Get Started"
  onCtaClick={handleClick}
/>;
```

## Design Patterns

### Props Interface

All components use TypeScript interfaces for props:

```tsx
interface ComponentProps {
  // Required props
  requiredProp: string;

  // Optional props with defaults
  optionalProp?: string;

  // Event handlers
  onEvent?: () => void;
}
```

### Styling

- Uses Tailwind CSS for styling
- Consistent color scheme (green primary, gray secondary)
- Responsive design with mobile-first approach
- Focus states and hover effects

### State Management

- Uses React hooks for local state
- Custom hooks for complex logic (useComparisonForm)
- Props for parent-child communication

## Best Practices

1. **Component Composition**: Use composition over inheritance
2. **Single Responsibility**: Each component has one clear purpose
3. **Reusability**: Components are designed to be reusable across the app
4. **TypeScript**: All components use TypeScript for type safety
5. **Accessibility**: Components include proper ARIA labels and keyboard navigation
6. **Performance**: Components are optimized for performance with proper memoization where needed

## Adding New Components

1. Create the component in the appropriate subdirectory
2. Add TypeScript interfaces for props
3. Use consistent naming conventions
4. Add proper JSDoc comments
5. Export from the index.ts file
6. Update this README if needed
