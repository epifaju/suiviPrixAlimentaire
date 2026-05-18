import { useQuery } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_CATALOG } from '@/lib/constants';
import { normalizeCategoryOptions } from '@/lib/productLabels';
import type { ApiResponse, PageResponse } from '@/types/common';
import type { CategoryOption, ProductFilters, ProductResponse } from '@/types/product';

export function useProducts(filters: ProductFilters = {}) {
  const { category, search, active = true, page = 0, size = 20, sort = 'name,asc' } = filters;
  return useQuery({
    queryKey: ['products', { category, search, active, page, size, sort }],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<PageResponse<ProductResponse>>>('/api/v1/products', {
          params: { category, search, active, page, size, sort },
        }),
      ),
    staleTime: STALE_TIME_CATALOG,
  });
}

export function useProduct(id: number | undefined) {
  return useQuery({
    queryKey: ['products', id],
    queryFn: () =>
      unwrapApi(apiClient.get<ApiResponse<ProductResponse>>(`/api/v1/products/${id}`)),
    enabled: !!id,
    staleTime: STALE_TIME_CATALOG,
  });
}

export function useProductCategories() {
  return useQuery({
    queryKey: ['products', 'categories'],
    queryFn: async () => {
      const raw = await unwrapApi(
        apiClient.get<ApiResponse<CategoryOption[] | string[]>>('/api/v1/products/categories'),
      );
      return normalizeCategoryOptions(raw);
    },
    staleTime: STALE_TIME_CATALOG,
  });
}
