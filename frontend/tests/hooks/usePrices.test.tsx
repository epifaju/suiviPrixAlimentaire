import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { renderHook, waitFor } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import type { ReactNode } from 'react';
import { usePricesToday } from '@/api/usePrices';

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

describe('usePricesToday', () => {
  it('invalide le cache après invalidation manuelle', async () => {
    const client = new QueryClient({
      defaultOptions: { queries: { retry: false, retryDelay: 0 } },
    });
    vi.mocked(apiClient.get).mockResolvedValue({
      data: { success: true, data: [{ marketId: 1, avgPrice: 10 }] },
    });

    const { result } = renderHook(() => usePricesToday(1, 1), {
      wrapper: wrapperWith(client),
    });
    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(apiClient.get).toHaveBeenCalledTimes(1);

    await client.invalidateQueries({ queryKey: ['prices', 'today'] });
    await waitFor(() => expect(apiClient.get).toHaveBeenCalledTimes(2));
  });

  it('retente une fois en cas d erreur réseau', async () => {
    const client = new QueryClient({
      defaultOptions: { queries: { retry: 1, retryDelay: 0 } },
    });
    vi.mocked(apiClient.get)
      .mockRejectedValueOnce(new Error('network'))
      .mockResolvedValueOnce({ data: { success: true, data: [] } });

    const { result } = renderHook(() => usePricesToday(1, 1), {
      wrapper: wrapperWith(client),
    });
    await waitFor(() => expect(result.current.isSuccess).toBe(true), { timeout: 3000 });
    expect(apiClient.get.mock.calls.length).toBeGreaterThanOrEqual(2);
  });
});
