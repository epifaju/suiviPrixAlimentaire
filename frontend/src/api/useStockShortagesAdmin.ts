// ============================================================
// Fichier : frontend/src/api/useStockShortagesAdmin.ts
// Étape : P0/P1 – Modération ruptures de stock (PageResponse)
// Rôle : Hooks React Query liste paginée + confirm / dismiss
// ============================================================

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse, PageResponse } from '@/types/common';
import type { ShortageStatus, StockShortageResponse } from '@/types/phase2';

export function useAdminStockShortages(
  status: ShortageStatus = 'REPORTED',
  page = 0,
  size = 20,
) {
  return useQuery({
    queryKey: ['stock-shortages', 'admin', { status, page, size }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<StockShortageResponse>>>(
          '/api/v1/stock-shortages',
          {
            params: { status, page, size },
          },
        ),
      ),
    staleTime: 5 * 60 * 1000,
  });
}

export function useConfirmStockShortage() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) =>
      unwrapApi(
        apiClient.patch<ApiResponse<StockShortageResponse>>(
          `/api/v1/stock-shortages/${id}/confirm`,
        ),
      ),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['stock-shortages'] });
      void qc.invalidateQueries({ queryKey: ['insights'] });
    },
  });
}

export function useDismissStockShortage() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) =>
      unwrapApi(
        apiClient.patch<ApiResponse<StockShortageResponse>>(
          `/api/v1/stock-shortages/${id}/dismiss`,
        ),
      ),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['stock-shortages'] });
      void qc.invalidateQueries({ queryKey: ['insights'] });
    },
  });
}
