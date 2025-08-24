# Currency Comparison API

A Spring Boot application that scrapes and compares currency exchange rates from multiple providers using the Strategy pattern.

## Project Structure

```
backend/
├── src/main/java/com/medapp/backend/
│   ├── apidocs/                    # Swagger API documentation interfaces
│   │   └── CurrencyComparisonApiDocs.java
│   ├── config/                     # Configuration classes
│   │   └── OpenApiConfig.java
│   ├── controller/                 # REST controllers
│   │   ├── CurrencyComparisonController.java  # For comparison data
│   │   └── CurrencyConversionController.java  # For individual conversions
│   ├── dto/                        # Data Transfer Objects
│   │   ├── ApiResponse.java
│   │   ├── CurrencyComparisonRequest.java
│   │   └── ProviderComparisonResult.java
│   ├── exception/                  # Exception handling
│   │   └── GlobalExceptionHandler.java
│   ├── service/                    # Business logic services
│   │   ├── CurrencyComparisonService.java     # For comparison data
│   │   ├── CurrencyConversionService.java     # For individual conversions
│   │   └── WebDriverService.java              # JavaScript-rendered content handling
│   ├── strategy/                   # Strategy pattern implementations
│   │   ├── comparison/             # Comparison strategies
│   │   │   ├── ScrapingComparisonStrategy.java
│   │   │   └── impl/
│   │   │       └── WiseScrapingStrategy.java
│   │   └── conversion/             # Conversion strategies
│   │       ├── ScrapingStrategy.java
│   │       └── impl/
│   │           ├── XoomScrapingStrategy.java
│   │           └── RemitlyScrapingStrategy.java
│   ├── config/                     # Configuration classes
│   │   ├── OpenApiConfig.java
│   │   ├── SeleniumConfig.java     # WebDriver configuration
│   │   └── AsyncConfig.java        # Async processing configuration
│   └── ScrapperApplication.java    # Main application class
```

## Design Patterns Used

### 1. Strategy Pattern (Dual Strategy)

- **Purpose**: Separates comparison scraping from individual conversion scraping
- **Implementation**:
  - `ScrapingComparisonStrategy` - For scraping comparison tables (e.g., Wise comparison page)
  - `ScrapingStrategy` - For scraping individual conversion rates (e.g., Xoom, Remitly)
- **Benefits**:
  - Open/Closed Principle: Open for extension, closed for modification
  - Clear separation of concerns
  - Easy to add new providers for either comparison or conversion
  - Runtime strategy selection

### 2. Factory Pattern (Implicit)

- Spring's dependency injection automatically creates and injects strategy implementations

### 3. DTO Pattern

- Clean separation between API layer and business logic
- Validation annotations for request/response data
- Swagger documentation integration

### 4. JavaScript-Rendered Content Handling

- **Problem**: Modern websites use JavaScript to dynamically load content
- **Solution**: Selenium WebDriver for JavaScript execution
- **Implementation**:
  - `WebDriverService` - Handles JavaScript-rendered content
  - `SeleniumConfig` - WebDriver configuration with headless Chrome
  - Automatic waiting for dynamic content to load
  - Resource cleanup with proper driver management
- **Benefits**:
  - Can scrape JavaScript-heavy websites (Xoom, Remitly)
  - Waits for specific content to appear before scraping
  - Headless mode for server deployment
  - Automatic ChromeDriver management

### 5. Asynchronous Processing

- **Problem**: Sequential scraping is slow and inefficient
- **Solution**: Parallel execution of scraping strategies
- **Implementation**:
  - `AsyncConfig` - Thread pool configuration for scraping tasks
  - `@Async` methods for concurrent strategy execution
  - `CompletableFuture` for non-blocking operations
  - Timeout management and partial result handling
- **Benefits**:
  - Significantly faster response times
  - Better resource utilization
  - Graceful handling of slow/failed providers
  - Scalable thread pool management

## API Endpoints

### Currency Comparison Endpoints (Comparison Tables)

#### 1. Get All Comparisons

```http
POST /api/v1/currency-comparison/compare
Content-Type: application/json

{
  "amount": 1000.00,
  "sourceCurrency": "USD",
  "targetCurrency": "INR"
}
```

#### 2. Get Comparison by Provider

```http
POST /api/v1/currency-comparison/compare/provider
Content-Type: application/json

{
  "amount": 1000.00,
  "sourceCurrency": "USD",
  "targetCurrency": "INR",
  "provider": "WISE"
}
```

#### 3. Get Available Comparison Providers

```http
GET /api/v1/currency-comparison/providers
```

#### 4. Get Supported Currencies for Comparison Provider

```http
GET /api/v1/currency-comparison/providers/{provider}/currencies
```

### Currency Conversion Endpoints (Individual Conversions)

#### 1. Get All Conversions

```http
POST /api/v1/currency-conversion/convert
Content-Type: application/json

{
  "amount": 1000.00,
  "sourceCurrency": "USD",
  "targetCurrency": "INR"
}
```

#### 2. Get Conversion by Provider

```http
POST /api/v1/currency-conversion/convert/provider
Content-Type: application/json

{
  "amount": 1000.00,
  "sourceCurrency": "USD",
  "targetCurrency": "INR",
  "provider": "XOOM"
}
```

#### 3. Get Available Conversion Providers

```http
GET /api/v1/currency-conversion/providers
```

#### 4. Get Supported Currencies for Conversion Provider

```http
GET /api/v1/currency-conversion/providers/{provider}/currencies
```

## Technical Implementation Details

### Web Scraping Technologies

#### 1. Jsoup (Static Content)

- **Use Case**: Websites with static HTML content
- **Example**: Wise comparison pages
- **Benefits**: Fast, lightweight, no browser overhead

#### 2. Selenium WebDriver (JavaScript-Rendered Content)

- **Use Case**: Modern SPAs and JavaScript-heavy websites
- **Example**: Xoom, Remitly (dynamic content loading)
- **Configuration**: Headless Chrome with optimized settings
- **Features**:
  - Automatic waiting for content to load
  - JavaScript execution support
  - Per-request WebDriver instances (no session conflicts)
  - Automatic resource cleanup and management

### Robust Error Handling

#### 1. Null Pointer Protection

- Comprehensive null checks throughout the codebase
- Graceful degradation with "N/A" responses
- Detailed logging for debugging

#### 2. Dynamic Content Handling

- Multiple fallback methods for content extraction
- Pattern-based content detection
- Timeout management for slow-loading content

#### 3. Currency Validation

- Input validation for currency codes
- Support for dynamic source currencies
- Flexible pattern matching for different formats

#### 4. Data Type Safety

- **BigDecimal Usage**: All monetary values (rate, fee, recipientGets) use BigDecimal for precision
- **Null Safety**: Proper null handling for missing or invalid data
- **Type Conversion**: Robust parsing from scraped text to BigDecimal values
- **Precision**: Avoids floating-point precision issues in financial calculations
- **Calculated Values**: Recipient amounts are calculated using `(amount - fee) * rate` formula for consistency

### Performance Optimization

#### 1. Asynchronous Processing

- **Parallel Execution**: All scraping strategies run concurrently
- **Thread Pool**: Configurable thread pool (5-10 threads) for optimal performance
- **Timeout Management**: 30-second timeout with partial result collection
- **Resource Management**: Automatic cleanup of WebDriver instances

#### 2. Performance Monitoring

- **Execution Time Tracking**: Logs total execution time for each request
- **Partial Results**: Returns available results even if some providers fail
- **Graceful Degradation**: Continues processing even if individual strategies fail

## Adding New Providers

### For Comparison Providers (ScrapingComparisonStrategy)

To add a new comparison scraping provider (like Wise):

1. **Create Strategy Implementation**:

```java
@Component
public class NewComparisonStrategy implements ScrapingComparisonStrategy {
    @Override
    public List<ProviderComparisonResult> scrapeComparison(
            BigDecimal amount, String sourceCurrency, String targetCurrency) {
        // Implementation logic for comparison table scraping
    }

    @Override
    public String getProviderName() {
        return "NEW_COMPARISON_PROVIDER";
    }

    @Override
    public boolean supportsCurrencies(String sourceCurrency, String targetCurrency) {
        // Currency support logic
    }
}
```

**Location**: `strategy/comparison/impl/NewComparisonStrategy.java`

### For Conversion Providers (ScrapingStrategy)

To add a new conversion scraping provider (like Xoom, Remitly):

1. **Create Strategy Implementation**:

```java
@Component
public class NewConversionStrategy implements ScrapingStrategy {
    @Override
    public ProviderComparisonResult scrapeConversion(
            BigDecimal amount, String sourceCurrency, String targetCurrency) {
        // Implementation logic for individual conversion scraping
    }

    @Override
    public String getProviderName() {
        return "NEW_CONVERSION_PROVIDER";
    }

    @Override
    public boolean supportsCurrencies(String sourceCurrency, String targetCurrency) {
        // Currency support logic
    }
}
```

**Location**: `strategy/conversion/impl/NewConversionStrategy.java`

2. **Spring will automatically detect and inject the new strategy**

## Features

- ✅ **Dual Strategy Pattern**: Separate strategies for comparison and conversion scraping
- ✅ **JavaScript-Rendered Content Support**: Selenium WebDriver for dynamic content scraping
- ✅ **Asynchronous Processing**: Parallel execution of scraping strategies for better performance
- ✅ **Xoom Integration**: Real Xoom scraping implementation with JavaScript handling
- ✅ **Remitly Integration**: Real Remitly scraping implementation with JavaScript handling
- ✅ **Robust Error Handling**: Comprehensive null checks and graceful degradation
- ✅ **Dynamic Currency Support**: Flexible pattern matching for any currency pair
- ✅ **Data Type Safety**: BigDecimal for precise financial calculations
- ✅ **Validation**: Request validation with Bean Validation
- ✅ **Error Handling**: Global exception handler with consistent error responses
- ✅ **API Documentation**: Swagger/OpenAPI documentation
- ✅ **Logging**: Comprehensive logging throughout the application
- ✅ **DTO Pattern**: Clean separation of concerns
- ✅ **SOLID Principles**: Following SOLID design principles
- ✅ **MapStruct**: Ready for object mapping (dependency added)

## Running the Application

1. **Compile**:

```bash
./mvnw clean compile
```

2. **Run Tests**:

```bash
./mvnw test
```

3. **Start Application**:

```bash
./mvnw spring-boot:run
```

4. **Access Swagger UI**:

```
http://localhost:8080/swagger-ui.html
```

## Configuration

The application uses the following configuration:

- **Java Version**: 21
- **Spring Boot**: 3.5.5
- **Database**: PostgreSQL (configured in application.yml)
- **Documentation**: SpringDoc OpenAPI 2.8.0

## Error Handling

The application includes a global exception handler that provides consistent error responses:

```json
{
  "status": "ERROR",
  "message": "Validation failed",
  "error": "Field errors...",
  "timestamp": "2024-01-01T12:00:00"
}
```

## Future Enhancements

1. **Caching**: Implement caching for scraped data
2. **Rate Limiting**: Add rate limiting for API endpoints
3. **Authentication**: Add security and authentication
4. **Database**: Store historical comparison data
5. **Monitoring**: Add metrics and health checks
6. **Async Processing**: Implement async scraping for better performance
