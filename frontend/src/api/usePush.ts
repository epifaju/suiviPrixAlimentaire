import { useMutation, useQuery } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse } from '@/types/common';
import type { PushSubscriptionRequest, VapidPublicKeyResponse } from '@/types/push';

export function useVapidPublicKey() {
  return useQuery({
    queryKey: ['push', 'vapid'],
    queryFn: () =>
      unwrapApi(apiClient.get<ApiResponse<VapidPublicKeyResponse>>('/api/v1/push/vapid-key')),
    staleTime: Infinity,
  });
}

export function usePushSubscribe() {
  return useMutation({
    mutationFn: (body: PushSubscriptionRequest) =>
      unwrapApi(apiClient.post<ApiResponse<void>>('/api/v1/push/subscribe', body)),
  });
}

export function usePushUnsubscribe() {
  return useMutation({
    mutationFn: (endpoint: string) =>
      apiClient.delete('/api/v1/push/unsubscribe', { params: { endpoint } }),
  });
}
