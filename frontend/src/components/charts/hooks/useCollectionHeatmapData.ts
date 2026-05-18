import { useMemo } from 'react';
import { useQuery } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_PRICES } from '@/lib/constants';
import type { ApiResponse, PageResponse } from '@/types/common';
import type { PriceEntryResponse } from '@/types/price';
import type { HeatmapCell } from '../chartUtils';

export function useCollectionHeatmapData() {
  return useQuery({
    queryKey: ['charts', 'collection-heatmap'],
    queryFn: async (): Promise<HeatmapCell[]> => {
      const page = await unwrapApi(
        apiClient.get<ApiResponse<PageResponse<PriceEntryResponse>>>(
          '/api/v1/admin/validations/pending',
          { params: { page: 0, size: 200 } },
        ),
      );
      const buckets = new Map<string, number>();
      for (const entry of page.content) {
        const date = new Date(entry.createdAt);
        const day = (date.getDay() + 6) % 7;
        const hour = date.getHours();
        const key = `${day}-${hour}`;
        buckets.set(key, (buckets.get(key) ?? 0) + 1);
      }
      return Array.from(buckets.entries()).map(([key, count]) => {
        const [day, hour] = key.split('-').map(Number);
        return { day: day!, hour: hour!, count };
      });
    },
    staleTime: STALE_TIME_PRICES,
    retry: 1,
  });
}

export function useHeatmapGrid(cells: HeatmapCell[] | undefined) {
  return useMemo(() => {
    const grid = Array.from({ length: 7 }, () => Array(24).fill(0));
    let max = 0;
    for (const cell of cells ?? []) {
      if (cell.day >= 0 && cell.day < 7 && cell.hour >= 0 && cell.hour < 24) {
        grid[cell.day]![cell.hour] = cell.count;
        max = Math.max(max, cell.count);
      }
    }
    return { grid, max };
  }, [cells]);
}
