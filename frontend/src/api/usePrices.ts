import { useMutation, useQuery } from '@tanstack/react-query';
import axios from 'axios';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_PRICES } from '@/lib/constants';
import type { ApiResponse } from '@/types/common';
import type {
  BasketCompareRequest,
  BasketComparisonResponse,
  MarketPriceDto,
  MarketPriceSheetResponse,
  PriceComparisonResponse,
  PriceHistoryResponse,
} from '@/types/price';

export function usePricesToday(productId?: number, cityId?: number) {
  return useQuery({
    queryKey: ['prices', 'today', { productId, cityId, date: new Date().toISOString().slice(0, 10) }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<MarketPriceDto[]>>('/api/v1/prices/today', {
          params: { productId, cityId },
        }),
      ),
    enabled: !!productId,
    staleTime: STALE_TIME_PRICES,
  });
}

export function usePriceComparison(
  productId?: number,
  cityId?: number,
  lat?: number,
  lng?: number,
  options?: { enabled?: boolean },
) {
  const canFetch =
    (options?.enabled ?? true) && !!productId && !!cityId && cityId > 0;

  return useQuery({
    queryKey: ['prices', 'compare', { productId, cityId, lat, lng }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PriceComparisonResponse>>('/api/v1/prices/compare', {
          params: { productId, cityId, lat, lng },
        }),
      ),
    enabled: canFetch,
    staleTime: STALE_TIME_PRICES,
    retry: (failureCount, error) => {
      if (axios.isAxiosError(error) && error.response?.status === 404) {
        return false;
      }
      return failureCount < 1;
    },
  });
}

export function usePriceHistory(productId?: number, marketId?: number, days = 30) {
  return useQuery({
    queryKey: ['prices', 'history', { productId, marketId, days }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PriceHistoryResponse>>('/api/v1/prices/history', {
          params: { productId, marketId, days },
        }),
      ),
    enabled: !!productId && !!marketId,
    staleTime: STALE_TIME_PRICES,
  });
}

export function useMarketPriceSheet(marketId?: number) {
  return useQuery({
    queryKey: ['prices', 'sheet', marketId],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<MarketPriceSheetResponse>>(
          `/api/v1/prices/markets/${marketId}/sheet`,
        ),
      ),
    enabled: !!marketId,
    staleTime: STALE_TIME_PRICES,
  });
}

export function useBasketComparison() {
  return useMutation({
    mutationFn: (body: BasketCompareRequest) =>
      unwrapApi(
        apiClient.post<ApiResponse<BasketComparisonResponse>>(
          '/api/v1/prices/basket/compare',
          body,
        ),
      ),
  });
}
