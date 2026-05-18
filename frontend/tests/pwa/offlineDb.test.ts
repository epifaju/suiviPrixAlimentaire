import { beforeEach, describe, expect, it, vi } from 'vitest';

const store = new Map<string, unknown>();

vi.mock('idb-keyval', () => ({
  get: vi.fn(async (key: string) => store.get(key)),
  set: vi.fn(async (key: string, value: unknown) => {
    store.set(key, value);
  }),
  del: vi.fn(async (key: string) => {
    store.delete(key);
  }),
  keys: vi.fn(async () => [...store.keys()]),
}));

import {
  countPendingEntries,
  listPendingEntries,
  removePendingEntry,
  savePendingEntry,
  type PendingPriceEntry,
} from '@/pwa/offlineDb';

const sampleEntry = (): PendingPriceEntry => ({
  id: 'entry-1',
  createdAt: '2026-05-16T10:00:00.000Z',
  payload: {
    productId: 1,
    marketId: 2,
    price: 50,
    unit: 'kg',
    priceDate: '2026-05-16',
  },
});

describe('offlineDb', () => {
  beforeEach(() => {
    store.clear();
  });

  it('save, list, count et remove', async () => {
    await savePendingEntry(sampleEntry());
    expect(await countPendingEntries()).toBe(1);
    const list = await listPendingEntries();
    expect(list).toHaveLength(1);
    expect(list[0]?.id).toBe('entry-1');
    await removePendingEntry('entry-1');
    expect(await countPendingEntries()).toBe(0);
  });
});
