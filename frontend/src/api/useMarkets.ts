import { useQuery } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_CATALOG } from '@/lib/constants';
import type { ApiResponse, PageResponse } from '@/types/common';
import type { MarketFilters, MarketResponse } from '@/types/market';

export function useMarkets(filters: MarketFilters = {}) {
  const { cityId, type, active = true, page = 0, size = 20, sort = 'name,asc' } = filters;
  return useQuery({
    queryKey: ['markets', { cityId, type, active, page, size, sort }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<MarketResponse>>>('/api/v1/markets', {
          params: { cityId, type, active, page, size, sort },
        }),
      ),
    staleTime: STALE_TIME_CATALOG,
  });
}

export function useMarket(id: number | undefined) {
  return useQuery({
    queryKey: ['markets', id],
    queryFn: () =>
      unwrapApi(apiClient.get<ApiResponse<MarketResponse>>(`/api/v1/markets/${id}`)),
    enabled: !!id,
    staleTime: STALE_TIME_CATALOG,
  });
}

export function useNearbyMarkets(lat?: number, lng?: number, radiusKm = 5) {
  return useQuery({
    queryKey: ['markets', 'nearby', { lat, lng, radiusKm }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<MarketResponse>>>('/api/v1/markets/nearby', {
          params: { lat, lng, radiusKm, page: 0, size: 20 },
        }),
      ),
    enabled: lat != null && lng != null,
    staleTime: STALE_TIME_CATALOG,
  });
}
