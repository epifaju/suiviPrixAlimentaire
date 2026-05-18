import { useEffect, useMemo } from 'react';
import { useCities } from '@/api/useCities';
import { useUiStore } from '@/store/uiStore';
import type { CityDto } from '@/types/market';

const BISSAU_PLACEHOLDER: CityDto = {
  id: 0,
  name: 'Bissau',
  region: 'Bissau',
  countryCode: 'GNB',
};

function resolveCity(stored: CityDto | null, cities: CityDto[]): CityDto | null {
  const apiCities = cities.filter((c) => c.id > 0);
  if (!apiCities.length) return null;

  if (stored) {
    const byId = apiCities.find((c) => c.id === stored.id);
    if (byId) return byId;
    const byName = apiCities.find((c) => c.name === stored.name);
    if (byName) return byName;
  }

  return apiCities.find((c) => c.name === 'Bissau') ?? apiCities[0] ?? null;
}

/** Ville sélectionnée alignée sur les IDs renvoyés par l'API (évite cityId obsolètes en localStorage). */
export function useSelectedCity() {
  const stored = useUiStore((s) => s.selectedCity);
  const setCity = useUiStore((s) => s.setCity);
  const { data: cities = [], isFetched, isSuccess } = useCities();

  const city = useMemo(() => resolveCity(stored, cities), [stored, cities]);

  useEffect(() => {
    if (!isFetched || !city) return;
    if (!stored || stored.id !== city.id || stored.name !== city.name) {
      setCity(city);
    }
  }, [city, stored, setCity, isFetched]);

  const isReady = isSuccess && !!city && city.id > 0;

  return {
    city: city ?? stored ?? BISSAU_PLACEHOLDER,
    cityId: isReady ? city!.id : undefined,
    isReady,
  };
}
