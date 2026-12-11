import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse, PageResponse } from '@/types/common';
import type { PriceEntryRequest, PriceEntryResponse } from '@/types/price';
import type {
  PriceForecastResponse,
  PriceHeatmapResponse,
  PublicInsightsResponse,
  StockShortageRequest,
  StockShortageResponse,
} from '@/types/phase2';

export function usePublicInsights() {
  return useQuery({
    queryKey: ['insights', 'public'],
    queryFn: () =>
      unwrapApi(apiClient.get<ApiResponse<PublicInsightsResponse>>('/api/v1/insights/public')),
  });
}

export function usePublicPriceHeatmap(cityId?: number) {
  return useQuery({
    queryKey: ['insights', 'heatmap', { cityId }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PriceHeatmapResponse>>('/api/v1/insights/heatmap', {
          params: { cityId: cityId && cityId > 0 ? cityId : undefined },
        }),
      ),
    enabled: cityId != null && cityId > 0,
  });
}

export function usePriceForecast(productId?: number, marketId?: number, horizonDays = 14) {
  return useQuery({
    queryKey: ['prices', 'forecast', { productId, marketId, horizonDays }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PriceForecastResponse>>('/api/v1/prices/forecast', {
          params: { productId, marketId, horizonDays },
        }),
      ),
    enabled: !!productId && !!marketId,
    retry: false,
  });
}

export function useStockShortages(
  marketId?: number,
  cityId?: number,
  page = 0,
  size = 20,
) {
  return useQuery({
    queryKey: ['stock-shortages', { marketId, cityId, page, size }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<StockShortageResponse>>>(
          '/api/v1/stock-shortages',
          {
            params: { marketId, cityId, status: 'REPORTED', page, size },
          },
        ),
      ),
    staleTime: 5 * 60 * 1000,
  });
}

export function useReportStockShortage() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: StockShortageRequest) =>
      unwrapApi(
        apiClient.post<ApiResponse<StockShortageResponse>>('/api/v1/stock-shortages', body),
      ),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['stock-shortages'] });
      void qc.invalidateQueries({ queryKey: ['insights'] });
    },
  });
}

export function useSubmitCommunityPrice() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: PriceEntryRequest) =>
      unwrapApi(
        apiClient.post<ApiResponse<PriceEntryResponse>>('/api/v1/community/prices', body),
      ),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['prices'] });
    },
  });
}
