import { useQuery } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { FALLBACK_CITIES, STALE_TIME_CATALOG } from '@/lib/constants';
import type { ApiResponse } from '@/types/common';
import type { CityResponse } from '@/types/user';
import type { CityDto } from '@/types/market';

function toCityDto(city: CityResponse): CityDto {
  return {
    id: city.id,
    name: city.name,
    region: city.region,
    countryCode: city.countryCode,
  };
}

export function useCities() {
  return useQuery({
    queryKey: ['cities'],
    queryFn: async (): Promise<CityDto[]> => {
      try {
        const cities = await unwrapApi(
          apiClient.get<ApiResponse<CityResponse[]>>('/api/v1/cities'),
        );
        return cities.map(toCityDto);
      } catch {
        return [];
      }
    },
    staleTime: STALE_TIME_CATALOG,
    retry: 2,
  });
}

export function useCity(id: number | undefined) {
  return useQuery({
    queryKey: ['cities', id],
    queryFn: async (): Promise<CityDto> => {
      try {
        const city = await unwrapApi(
          apiClient.get<ApiResponse<CityResponse>>(`/api/v1/cities/${id}`),
        );
        return toCityDto(city);
      } catch {
        return FALLBACK_CITIES.find((c) => c.id === id) ?? FALLBACK_CITIES[0]!;
      }
    },
    enabled: !!id,
    staleTime: STALE_TIME_CATALOG,
  });
}
