import { useQueries } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_PRICES } from '@/lib/constants';
import type { ApiResponse } from '@/types/common';
import type { BasketItem } from '@/types/basket';
import type { PriceHistoryResponse } from '@/types/price';

export interface BasketTrendPoint {
  date: string;
  totalCost: number;
}

export function useBasketTrendData(
  items: BasketItem[],
  marketId: number | undefined,
  days = 30,
) {
  const queries = useQueries({
    queries: items.map((item) => ({
      queryKey: ['charts', 'basket-trend', item.productId, marketId, days],
      queryFn: () =>
        unwrapApi(
          apiClient.get<ApiResponse<PriceHistoryResponse>>('/api/v1/prices/history', {
            params: { productId: item.productId, marketId, days },
          }),
        ),
      enabled: !!marketId && items.length > 0,
      staleTime: STALE_TIME_PRICES,
    })),
  });

  const isLoading = queries.some((q) => q.isLoading);
  const isError = queries.some((q) => q.isError);
  const refetch = () => void Promise.all(queries.map((q) => q.refetch()));

  const points: BasketTrendPoint[] = (() => {
    const histories = queries.map((q) => q.data).filter(Boolean) as PriceHistoryResponse[];
    if (!histories.length) return [];

    const dateMap = new Map<string, number>();
    for (const history of histories) {
      const item = items.find((i) => i.productId === history.product.id);
      if (!item) continue;
      for (const point of history.points) {
        const line = point.avgPrice * item.quantity;
        dateMap.set(point.date, (dateMap.get(point.date) ?? 0) + line);
      }
    }

    return Array.from(dateMap.entries())
      .map(([date, totalCost]) => ({ date, totalCost }))
      .sort((a, b) => a.date.localeCompare(b.date));
  })();

  return { points, isLoading, isError, refetch };
}
