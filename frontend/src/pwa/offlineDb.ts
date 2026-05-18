import { get, set, del, keys } from 'idb-keyval';

const STORE_PREFIX = 'pending-price-';

export interface PendingPriceEntry {
  id: string;
  payload: {
    productId: number;
    marketId: number;
    price: number;
    unit: string;
    priceDate: string;
    comment?: string;
    photoUrl?: string | null;
  };
  createdAt: string;
}

export async function listPendingEntries(): Promise<PendingPriceEntry[]> {
  const allKeys = await keys();
  const pendingKeys = allKeys.filter(
    (k) => typeof k === 'string' && k.startsWith(STORE_PREFIX),
  ) as string[];
  const entries: PendingPriceEntry[] = [];
  for (const key of pendingKeys) {
    const value = await get<PendingPriceEntry>(key);
    if (value) entries.push(value);
  }
  return entries.sort((a, b) => a.createdAt.localeCompare(b.createdAt));
}

export async function savePendingEntry(entry: PendingPriceEntry): Promise<void> {
  await set(`${STORE_PREFIX}${entry.id}`, entry);
}

export async function removePendingEntry(id: string): Promise<void> {
  await del(`${STORE_PREFIX}${id}`);
}

export async function countPendingEntries(): Promise<number> {
  const list = await listPendingEntries();
  return list.length;
}
