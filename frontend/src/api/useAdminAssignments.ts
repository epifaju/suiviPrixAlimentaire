// ============================================================
// Fichier : frontend/src/api/useAdminAssignments.ts
// Étape : P1 – Admin assignations collecteur
// Rôle : Hooks React Query GET/POST/PUT /api/v1/admin/assignments
// ============================================================

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type {
  AdminAssignmentCreateRequest,
  AdminAssignmentFilters,
  AdminAssignmentResponse,
  AdminAssignmentUpdateRequest,
} from '@/types/assignment';
import type { ApiResponse, PageResponse } from '@/types/common';

export function useAdminAssignments(filters: AdminAssignmentFilters = {}) {
  const { collectorId, marketId, active, page = 0, size = 20 } = filters;
  return useQuery({
    queryKey: ['admin', 'assignments', { collectorId, marketId, active, page, size }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<AdminAssignmentResponse>>>(
          '/api/v1/admin/assignments',
          {
            params: { collectorId, marketId, active, page, size },
          },
        ),
      ),
  });
}

export function useCreateAdminAssignment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: AdminAssignmentCreateRequest) =>
      unwrapApi(
        apiClient.post<ApiResponse<AdminAssignmentResponse>>(
          '/api/v1/admin/assignments',
          body,
        ),
      ),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['admin', 'assignments'] }),
  });
}

export function useUpdateAdminAssignment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: AdminAssignmentUpdateRequest }) =>
      unwrapApi(
        apiClient.put<ApiResponse<AdminAssignmentResponse>>(
          `/api/v1/admin/assignments/${id}`,
          body,
        ),
      ),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['admin', 'assignments'] }),
  });
}
