import axios from "axios";

const API_BASE_URL = "http://localhost:8080/api/v1";

// Create axios instance
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

export interface CurrencyComparisonRequest {
  amount: number;
  sourceCurrency: string;
  targetCurrency: string;
  provider?: string;
}

export interface ProviderComparisonResult {
  provider: string;
  rate: number;
  fee: number;
  recipientGets: number;
  logoUrl: string;
}

export interface ApiResponse<T> {
  status: string;
  message: string;
  data: T;
  timestamp: string;
  error: string | null;
}

export const currencyService = {
  async getGlobalXBPayConversion(
    request: CurrencyComparisonRequest
  ): Promise<ApiResponse<ProviderComparisonResult> | null> {
    try {
      const globalXBPayRequest = {
        amount: request.amount,
        sourceCurrency: request.sourceCurrency,
        targetCurrency: request.targetCurrency,
        provider: "GLOBALXBPAY",
      };
      const response = await apiClient.post<
        ApiResponse<ProviderComparisonResult>
      >("/gb-pay/get-currency", globalXBPayRequest);
      return response.data;
    } catch (error: any) {
      console.error("Error getting GlobalXBPay conversion:", error);

      // Handle 400 error for unsupported currency pairs
      if (error.response?.status === 400) {
        console.log(
          "GlobalXBPay does not support this currency pair:",
          `${request.sourceCurrency} to ${request.targetCurrency}`
        );
        return null; // Return null instead of throwing error
      }

      throw error; // Re-throw other errors
    }
  },

  async compareCurrencies(
    request: CurrencyComparisonRequest
  ): Promise<ApiResponse<ProviderComparisonResult[]>> {
    try {
      const response = await apiClient.post<
        ApiResponse<ProviderComparisonResult[]>
      >("/currency-comparison/compare", request);
      return response.data;
    } catch (error) {
      console.error("Error comparing currencies:", error);
      throw error;
    }
  },

  async getComparisonWithGlobalXBPay(
    request: CurrencyComparisonRequest
  ): Promise<ProviderComparisonResult[]> {
    try {
      // First try to get GlobalXBPay data
      const globalXBPayResponse = await this.getGlobalXBPayConversion(request);
      let globalXBPayData: ProviderComparisonResult | null = null;

      if (globalXBPayResponse && globalXBPayResponse.status === "SUCCESS") {
        globalXBPayData = globalXBPayResponse.data;
      }

      // Then get other providers data
      const otherProvidersResponse = await this.compareCurrencies(request);
      const otherProvidersData = otherProvidersResponse.data;

      // Combine results - only include GlobalXBPay if available
      const combinedResults = globalXBPayData
        ? [globalXBPayData, ...otherProvidersData]
        : otherProvidersData;

      // Sort by rate (best rate first)
      return combinedResults.sort((a, b) => b.rate - a.rate);
    } catch (error) {
      console.error("Error getting comparison with GlobalXBPay:", error);
      throw error;
    }
  },
};
