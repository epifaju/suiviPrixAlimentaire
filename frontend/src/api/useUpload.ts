import { useMutation } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse } from '@/types/common';

export interface UploadUrlResponse {
  url: string;
}

export function useUploadPricePhoto() {
  return useMutation({
    mutationFn: async (file: File) => {
      const form = new FormData();
      form.append('file', file);
      return unwrapApi(
        apiClient.post<ApiResponse<UploadUrlResponse>>(
          '/api/v1/uploads/price-photo',
          form,
          { headers: { 'Content-Type': 'multipart/form-data' } },
        ),
      );
    },
  });
}

/** Upload image catalogue produit (ADMIN) → `/uploads/products/...`. */
export function useUploadProductImage() {
  return useMutation({
    mutationFn: async (file: File) => {
      const form = new FormData();
      form.append('file', file);
      return unwrapApi(
        apiClient.post<ApiResponse<UploadUrlResponse>>(
          '/api/v1/uploads/product-image',
          form,
          { headers: { 'Content-Type': 'multipart/form-data' } },
        ),
      );
    },
  });
}
