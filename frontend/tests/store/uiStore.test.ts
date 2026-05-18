import { beforeEach, describe, expect, it } from 'vitest';
import { useUiStore } from '@/store/uiStore';
import { FALLBACK_CITIES } from '@/lib/constants';

describe('uiStore', () => {
  beforeEach(() => {
    useUiStore.setState({
      selectedCity: FALLBACK_CITIES[0] ?? null,
      language: 'fr',
      theme: 'light',
    });
  });

  it('change ville, langue et thème', () => {
    const city = FALLBACK_CITIES[1]!;
    useUiStore.getState().setCity(city);
    useUiStore.getState().setLanguage('pt');
    useUiStore.getState().setTheme('dark');
    const state = useUiStore.getState();
    expect(state.selectedCity?.name).toBe(city.name);
    expect(state.language).toBe('pt');
    expect(state.theme).toBe('dark');
  });
});
