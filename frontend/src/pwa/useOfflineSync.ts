import { useCallback, useEffect, useState } from 'react';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import type { ApiResponse } from '@/types/common';
import type { PriceEntryResponse } from '@/types/price';
import {
  countPendingEntries,
  listPendingEntries,
  removePendingEntry,
  savePendingEntry,
  type PendingPriceEntry,
} from './offlineDb';

export function useOfflineSync() {
  const [pendingCount, setPendingCount] = useState(0);
  const [isOnline, setIsOnline] = useState(
    typeof navigator !== 'undefined' ? navigator.onLine : true,
  );
  const [syncing, setSyncing] = useState(false);

  const refreshCount = useCallback(async () => {
    const count = await countPendingEntries();
    setPendingCount(count);
  }, []);

  const syncPending = useCallback(async () => {
    if (!navigator.onLine || syncing) return;
    const pending = await listPendingEntries();
    if (pending.length === 0) return;

    setSyncing(true);
    try {
      for (const entry of pending) {
        await unwrapApi(
          apiClient.post<ApiResponse<PriceEntryResponse>>('/api/v1/collector/prices', entry.payload),
        );
        await removePendingEntry(entry.id);
      }
      if ('serviceWorker' in navigator) {
        const reg = await navigator.serviceWorker.ready;
        const syncManager = (
          reg as ServiceWorkerRegistration & { sync?: { register: (tag: string) => Promise<void> } }
        ).sync;
        if (syncManager) {
          await syncManager.register('collector-offline-sync').catch(() => undefined);
        }
      }
    } finally {
      setSyncing(false);
      await refreshCount();
    }
  }, [syncing, refreshCount]);

  const queuePriceEntry = useCallback(
    async (payload: PendingPriceEntry['payload']) => {
      const entry: PendingPriceEntry = {
        id: crypto.randomUUID(),
        payload,
        createdAt: new Date().toISOString(),
      };
      await savePendingEntry(entry);
      await refreshCount();
      if (navigator.onLine) {
        await syncPending();
      }
      return entry.id;
    },
    [refreshCount, syncPending],
  );

  useEffect(() => {
    void refreshCount();
  }, [refreshCount]);

  useEffect(() => {
    const onOnline = () => {
      setIsOnline(true);
      void syncPending();
    };
    const onOffline = () => setIsOnline(false);

    window.addEventListener('online', onOnline);
    window.addEventListener('offline', onOffline);
    return () => {
      window.removeEventListener('online', onOnline);
      window.removeEventListener('offline', onOffline);
    };
  }, [syncPending]);

  return {
    pendingCount,
    isOnline,
    syncing,
    queuePriceEntry,
    syncPending,
    refreshCount,
  };
}
