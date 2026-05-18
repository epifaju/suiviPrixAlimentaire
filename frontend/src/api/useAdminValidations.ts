import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse } from '@/types/common';
import type { PriceEntryResponse } from '@/types/price';

export function useApproveEntry() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) =>
      unwrapApi(
        apiClient.post<ApiResponse<PriceEntryResponse>>(`/api/v1/admin/validations/${id}/approve`),
      ),
    onSuccess: () => invalidateValidationQueries(qc),
  });
}

export function useRejectEntry() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, note }: { id: number; note: string }) =>
      unwrapApi(
        apiClient.post<ApiResponse<PriceEntryResponse>>(
          `/api/v1/admin/validations/${id}/reject`,
          { action: 'REJECT', note },
        ),
      ),
    onSuccess: () => invalidateValidationQueries(qc),
  });
}

export function useCorrectEntry() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({
      id,
      note,
      correctedPrice,
    }: {
      id: number;
      note: string;
      correctedPrice: number;
    }) =>
      unwrapApi(
        apiClient.post<ApiResponse<PriceEntryResponse>>(
          `/api/v1/admin/validations/${id}/correct`,
          { action: 'CORRECT', note, correctedPrice },
        ),
      ),
    onSuccess: () => invalidateValidationQueries(qc),
  });
}

function invalidateValidationQueries(qc: ReturnType<typeof useQueryClient>) {
  void qc.invalidateQueries({ queryKey: ['admin', 'validations'] });
  void qc.invalidateQueries({ queryKey: ['admin', 'stats'] });
}
