import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { renderHook, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import type { ReactNode } from 'react';

const savePendingEntry = vi.fn();
const listPendingEntries = vi.fn();
const removePendingEntry = vi.fn();
const countPendingEntries = vi.fn();

vi.mock('@/pwa/offlineDb', () => ({
  savePendingEntry: (...args: unknown[]) => savePendingEntry(...args),
  listPendingEntries: (...args: unknown[]) => listPendingEntries(...args),
  removePendingEntry: (...args: unknown[]) => removePendingEntry(...args),
  countPendingEntries: (...args: unknown[]) => countPendingEntries(...args),
}));

vi.mock('@/lib/apiClient', () => ({
  apiClient: { post: vi.fn() },
  unwrapApi: async (p: Promise<{ data: { success: boolean; data: unknown } }>) => {
    const { data } = await p;
    return data.data;
  },
}));

import { apiClient } from '@/lib/apiClient';
import { useOfflineSync } from '@/pwa/useOfflineSync';

function wrapper({ children }: { children: ReactNode }) {
  const client = new QueryClient();
  return <QueryClientProvider client={client}>{children}</QueryClientProvider>;
}

describe('useOfflineSync', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    countPendingEntries.mockResolvedValue(0);
    listPendingEntries.mockResolvedValue([]);
    Object.defineProperty(navigator, 'onLine', { value: true, configurable: true });
  });

  it('met à jour pendingCount au montage', async () => {
    countPendingEntries.mockResolvedValue(3);
    const { result } = renderHook(() => useOfflineSync(), { wrapper });
    await waitFor(() => expect(result.current.pendingCount).toBe(3));
  });

  it('queuePriceEntry enregistre et synchronise en ligne', async () => {
    savePendingEntry.mockResolvedValue(undefined);
    countPendingEntries.mockResolvedValue(1);
    listPendingEntries.mockResolvedValue([
      {
        id: 'e1',
        createdAt: '2026-05-16T10:00:00Z',
        payload: { productId: 1, marketId: 2, price: 10, unit: 'kg', priceDate: '2026-05-16' },
      },
    ]);
    vi.mocked(apiClient.post).mockResolvedValue({
      data: { success: true, data: { id: 99 } },
    });

    const { result } = renderHook(() => useOfflineSync(), { wrapper });
    await waitFor(() => expect(result.current.pendingCount).toBe(1));

    await result.current.queuePriceEntry({
      productId: 1,
      marketId: 2,
      price: 10,
      unit: 'kg',
      priceDate: '2026-05-16',
    });

    expect(savePendingEntry).toHaveBeenCalled();
    expect(removePendingEntry).toHaveBeenCalledWith('e1');
  });
});
