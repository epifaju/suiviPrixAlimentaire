// ============================================================
// Fichier : frontend/src/api/useStockShortagesAdmin.ts
// Étape : P0 – Modération ruptures de stock
// Rôle : Hooks React Query liste + confirm / dismiss (VALIDATOR+)
// ============================================================

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse } from '@/types/common';
import type { ShortageStatus, StockShortageResponse } from '@/types/phase2';

export function useAdminStockShortages(status: ShortageStatus = 'REPORTED') {
  return useQuery({
    queryKey: ['stock-shortages', 'admin', { status }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<StockShortageResponse[]>>('/api/v1/stock-shortages', {
          params: { status },
        }),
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
