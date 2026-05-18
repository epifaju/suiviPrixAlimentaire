import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_PRICES } from '@/lib/constants';
import type { AlertRequest, AlertResponse } from '@/types/alert';
import type { AlertNotificationResponse } from '@/types/alertNotification';
import type { ApiResponse } from '@/types/common';

export function useAlerts(enabled = true) {
  return useQuery({
    queryKey: ['alerts', 'me'],
    queryFn: () =>
      unwrapApi(apiClient.get<ApiResponse<AlertResponse[]>>('/api/v1/users/me/alerts')),
    enabled,
    staleTime: STALE_TIME_PRICES,
  });
}

export function useAlertNotifications(enabled = true) {
  return useQuery({
    queryKey: ['alerts', 'notifications'],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<AlertNotificationResponse[]>>(
          '/api/v1/users/me/alerts/notifications',
        ),
      ),
    enabled,
    staleTime: STALE_TIME_PRICES,
  });
}

export function useCreateAlert() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: AlertRequest) =>
      unwrapApi(apiClient.post<ApiResponse<AlertResponse>>('/api/v1/users/me/alerts', body)),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['alerts', 'me'] });
      void qc.invalidateQueries({ queryKey: ['alerts', 'notifications'] });
    },
  });
}

export function useUpdateAlert() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: AlertRequest }) =>
      unwrapApi(apiClient.put<ApiResponse<AlertResponse>>(`/api/v1/users/me/alerts/${id}`, body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['alerts', 'me'] }),
  });
}

export function useToggleAlert() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, active }: { id: number; active: boolean }) =>
      unwrapApi(
        apiClient.patch<ApiResponse<AlertResponse>>(`/api/v1/users/me/alerts/${id}/active`, null, {
          params: { active },
        }),
      ),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['alerts', 'me'] }),
  });
}

export function useDeleteAlert() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => apiClient.delete(`/api/v1/users/me/alerts/${id}`),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['alerts', 'me'] }),
  });
}
