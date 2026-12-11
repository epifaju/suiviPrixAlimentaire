import { useQuery } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_PRICES } from '@/lib/constants';
import type { DashboardStatsDto, ProductVolatilityDto } from '@/types/alert';
import type { ApiResponse, PageResponse } from '@/types/common';
import type { EntrySource, PriceEntryResponse } from '@/types/price';

export function useDashboardStats() {
  return useQuery({
    queryKey: ['admin', 'stats', 'dashboard'],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<DashboardStatsDto>>('/api/v1/admin/stats/dashboard'),
      ),
    staleTime: STALE_TIME_PRICES,
  });
}

export function usePendingValidations(page = 0, size = 20, source?: EntrySource) {
  return useQuery({
    queryKey: ['admin', 'validations', 'pending', { page, size, source }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<PriceEntryResponse>>>(
          '/api/v1/admin/validations/pending',
          { params: { page, size, ...(source ? { source } : {}) } },
        ),
      ),
    staleTime: STALE_TIME_PRICES,
  });
}

export function useAnomalies(page = 0, size = 20, source?: EntrySource) {
  return useQuery({
    queryKey: ['admin', 'validations', 'anomalies', { page, size, source }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<PriceEntryResponse>>>(
          '/api/v1/admin/validations/anomalies',
          { params: { page, size, ...(source ? { source } : {}) } },
        ),
      ),
    staleTime: STALE_TIME_PRICES,
  });
}

export function useVolatility(page = 0, size = 20) {
  return useQuery({
    queryKey: ['admin', 'stats', 'volatility', { page, size }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<ProductVolatilityDto>>>(
          '/api/v1/admin/stats/volatility',
          { params: { page, size } },
        ),
      ),
    staleTime: STALE_TIME_PRICES,
  });
}
