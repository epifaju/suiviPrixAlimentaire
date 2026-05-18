import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse } from '@/types/common';
import type { MarketRequest, MarketResponse } from '@/types/market';
import type { ProductRequest, ProductResponse } from '@/types/product';

export function useAdminCreateProduct() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: ProductRequest) =>
      unwrapApi(apiClient.post<ApiResponse<ProductResponse>>('/api/v1/admin/products', body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['products'] }),
  });
}

export function useAdminUpdateProduct() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: ProductRequest }) =>
      unwrapApi(apiClient.put<ApiResponse<ProductResponse>>(`/api/v1/admin/products/${id}`, body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['products'] }),
  });
}

export function useAdminDeactivateProduct() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) =>
      unwrapApi(apiClient.delete<ApiResponse<void>>(`/api/v1/admin/products/${id}`)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['products'] }),
  });
}

export function useAdminCreateMarket() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (body: MarketRequest) =>
      unwrapApi(apiClient.post<ApiResponse<MarketResponse>>('/api/v1/admin/markets', body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['markets'] }),
  });
}

export function useAdminUpdateMarket() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, body }: { id: number; body: MarketRequest }) =>
      unwrapApi(apiClient.put<ApiResponse<MarketResponse>>(`/api/v1/admin/markets/${id}`, body)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['markets'] }),
  });
}

export function useAdminDeactivateMarket() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: number) =>
      unwrapApi(apiClient.delete<ApiResponse<void>>(`/api/v1/admin/markets/${id}`)),
    onSuccess: () => void qc.invalidateQueries({ queryKey: ['markets'] }),
  });
}
