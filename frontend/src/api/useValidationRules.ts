import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_CATALOG } from '@/lib/constants';
import type { ApiResponse } from '@/types/common';
import type { ValidationRuleRequest, ValidationRuleResponse } from '@/types/validationRule';

const QUERY_KEY = ['admin', 'validation-rules'] as const;

export function useValidationRules() {
  return useQuery({
    queryKey: QUERY_KEY,
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<ValidationRuleResponse[]>>('/api/v1/admin/rules'),
      ),
    staleTime: STALE_TIME_CATALOG,
  });
}

export function useCreateValidationRule() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: ValidationRuleRequest) =>
      unwrapApi(
        apiClient.post<ApiResponse<ValidationRuleResponse>>('/api/v1/admin/rules', body),
      ),
    onSuccess: () => void qc.invalidateQueries({ queryKey: QUERY_KEY }),
  });
}

export function useUpdateValidationRule() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: ValidationRuleRequest }) =>
      unwrapApi(
        apiClient.put<ApiResponse<ValidationRuleResponse>>(`/api/v1/admin/rules/${id}`, body),
      ),
    onSuccess: () => void qc.invalidateQueries({ queryKey: QUERY_KEY }),
  });
}

export function useDeactivateValidationRule() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) =>
      unwrapApi(apiClient.delete<ApiResponse<void>>(`/api/v1/admin/rules/${id}`)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: QUERY_KEY }),
  });
}
