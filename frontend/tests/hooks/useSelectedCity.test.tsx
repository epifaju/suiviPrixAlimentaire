import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { renderHook, waitFor } from '@testing-library/react';
import { describe, expect, it, vi, beforeEach } from 'vitest';
import type { ReactNode } from 'react';
import { useSelectedCity } from '@/hooks/useSelectedCity';
import { useUiStore } from '@/store/uiStore';

vi.mock('@/lib/apiClient', () => ({
  apiClient: { get: vi.fn() },
  unwrapApi: async (p: Promise<{ data: { success: boolean; data: unknown } }>) => {
    const { data } = await p;
    return data.data;
  },
}));

import { apiClient } from '@/lib/apiClient';

function wrapperWith(client: QueryClient) {
  return ({ children }: { children: ReactNode }) => (
    <QueryClientProvider client={client}>{children}</QueryClientProvider>
  );
}

describe('useSelectedCity', () => {
  beforeEach(() => {
    useUiStore.setState({
      selectedCity: { id: 1, name: 'Bissau', region: 'Bissau', countryCode: 'GNB' },
      language: 'fr',
      theme: 'light',
    });
  });

  it('remplace un cityId obsolète par l id API', async () => {
    vi.mocked(apiClient.get).mockResolvedValue({
      data: {
        success: true,
        data: [{ id: 4, name: 'Bissau', region: 'Bissau', countryCode: 'GNB' }],
      },
    });

    const client = new QueryClient({
      defaultOptions: { queries: { retry: false } },
    });

    const { result } = renderHook(() => useSelectedCity(), {
      wrapper: wrapperWith(client),
    });

    await waitFor(() => expect(result.current.isReady).toBe(true));
    expect(result.current.cityId).toBe(4);
    expect(useUiStore.getState().selectedCity?.id).toBe(4);
  });
});
