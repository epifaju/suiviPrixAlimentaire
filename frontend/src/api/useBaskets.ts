import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_PRICES } from '@/lib/constants';
import type { ApiResponse } from '@/types/common';
import type { BasketComparisonResponse } from '@/types/price';
import type { BasketRequest, SavedBasketResponse } from '@/types/savedBasket';

export function useSavedBaskets(enabled = true) {
  return useQuery({
    queryKey: ['baskets', 'me'],
    queryFn: () =>
      unwrapApi(apiClient.get<ApiResponse<SavedBasketResponse[]>>('/api/v1/users/me/baskets')),
    enabled,
    staleTime: STALE_TIME_PRICES,
  });
}

export function useCreateBasket() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: BasketRequest) =>
      unwrapApi(apiClient.post<ApiResponse<SavedBasketResponse>>('/api/v1/users/me/baskets', body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['baskets', 'me'] }),
  });
}

export function useUpdateBasket() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: BasketRequest }) =>
      unwrapApi(apiClient.put<ApiResponse<SavedBasketResponse>>(`/api/v1/users/me/baskets/${id}`, body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['baskets', 'me'] }),
  });
}

export function useDeleteBasket() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) => apiClient.delete(`/api/v1/users/me/baskets/${id}`),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['baskets', 'me'] }),
  });
}

export function useCompareSavedBasket() {
  return useMutation({
    mutationFn: ({ basketId, cityId }: { basketId: number; cityId: number }) =>
      unwrapApi(
        apiClient.get<ApiResponse<BasketComparisonResponse>>(
          `/api/v1/users/me/baskets/${basketId}/compare`,
          { params: { cityId } },
        ),
      ),
  });
}
