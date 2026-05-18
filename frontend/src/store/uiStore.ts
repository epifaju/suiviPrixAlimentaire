import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { Language, Theme } from '@/types/common';
import type { CityDto } from '@/types/market';
import { FALLBACK_CITIES } from '@/lib/constants';

interface UiState {
  selectedCity: CityDto | null;
  language: Language;
  theme: Theme;
  setCity: (city: CityDto | null) => void;
  setLanguage: (language: Language) => void;
  setTheme: (theme: Theme) => void;
}

export const useUiStore = create<UiState>()(
  persist(
    (set) => ({
      selectedCity: FALLBACK_CITIES[0] ?? null,
      language: 'fr',
      theme: 'light',
      setCity: (city) => set({ selectedCity: city }),
      setLanguage: (language) => set({ language }),
      setTheme: (theme) => set({ theme }),
    }),
    { name: 'foodprice-ui-v2' },
  ),
);
