import { FormEvent, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { useMarkets } from '@/api/useMarkets';
import { useProducts } from '@/api/useProducts';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';
import { useToast } from '@/components/ui/Toast';
import { useUiStore } from '@/store/uiStore';
import { PhotoUploadField } from '@/components/forms/PhotoUploadField';
import { localizedProductName } from '@/lib/productLabels';
import { useOfflineSync } from '@/pwa/useOfflineSync';
import type { ApiResponse } from '@/types/common';
import type { PriceEntryRequest, PriceEntryResponse } from '@/types/price';

export function CollectorEntryPageStep11() {
  const { t, i18n } = useTranslation(['translation', 'step11']);
  const toast = useToast();
  const qc = useQueryClient();
  const city = useUiStore((s) => s.selectedCity);
  const { data: markets } = useMarkets({ cityId: city?.id, size: 50 });
  const { data: products } = useProducts({ size: 50 });
  const { pendingCount, isOnline, queuePriceEntry } = useOfflineSync();

  const [form, setForm] = useState<PriceEntryRequest>({
    productId: 0,
    marketId: 0,
    price: 0,
    unit: 'kg',
    priceDate: new Date().toISOString().slice(0, 10),
    comment: '',
  });

  const submitOnline = useMutation({
    mutationFn: (body: PriceEntryRequest) =>
      unwrapApi(apiClient.post<ApiResponse<PriceEntryResponse>>('/api/v1/collector/prices', body)),
    onSuccess: () => {
      void qc.invalidateQueries({ queryKey: ['admin', 'stats'] });
      void qc.invalidateQueries({ queryKey: ['prices'] });
      toast.show('success', t('auth.collector_submit'));
    },
  });

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!form.productId || !form.marketId || form.price <= 0) return;

    if (!navigator.onLine) {
      await queuePriceEntry({
        productId: form.productId,
        marketId: form.marketId,
        price: form.price,
        unit: form.unit,
        priceDate: form.priceDate,
        comment: form.comment,
      });
      toast.show('info', t('step11:offline.saved_offline'));
      return;
    }

    try {
      await submitOnline.mutateAsync(form);
    } catch {
      await queuePriceEntry({
        productId: form.productId,
        marketId: form.marketId,
        price: form.price,
        unit: form.unit,
        priceDate: form.priceDate,
        comment: form.comment,
      });
      toast.show('info', t('step11:offline.saved_offline'));
    }
  };

  return (
    <>
      <header className="mb-4 flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-bold text-primary">{t('auth.collector_entry_title')}</h1>
        {pendingCount > 0 && (
          <span className="rounded-full bg-amber-100 px-3 py-1 text-sm font-medium text-amber-900">
            {t('step11:offline.pending', { count: pendingCount })}
          </span>
        )}
      </header>
      {!isOnline && (
        <p className="mb-4 text-sm text-amber-700">{t('step11:offline.mode')}</p>
      )}
      <Card>
        <form className="grid gap-4 md:grid-cols-2" onSubmit={onSubmit}>
          <Select
            label={t('auth.collector_select_market')}
            value={String(form.marketId || '')}
            options={(markets?.content ?? []).map((m) => ({
              value: String(m.id),
              label: m.name,
            }))}
            onChange={(v) => setForm({ ...form, marketId: Number(v) })}
          />
          <Select
            label={t('auth.collector_select_product')}
            value={String(form.productId || '')}
            options={(products?.content ?? []).map((p) => ({
              value: String(p.id),
              label: localizedProductName(p.name, p.namePt, i18n.language),
            }))}
            onChange={(v) => setForm({ ...form, productId: Number(v) })}
          />
          <Input
            label={t('auth.collector_price_amount')}
            type="number"
            min={0}
            step={0.01}
            required
            value={form.price || ''}
            onChange={(e) => setForm({ ...form, price: Number(e.target.value) })}
          />
          <Input
            label={t('auth.collector_unit')}
            value={form.unit}
            onChange={(e) => setForm({ ...form, unit: e.target.value })}
          />
          <Input
            label={t('auth.collector_date')}
            type="date"
            value={form.priceDate}
            onChange={(e) => setForm({ ...form, priceDate: e.target.value })}
          />
          <Input
            label={t('auth.collector_comment')}
            value={form.comment ?? ''}
            onChange={(e) => setForm({ ...form, comment: e.target.value })}
          />
          <PhotoUploadField
            value={form.photoUrl}
            onChange={(photoUrl) => setForm({ ...form, photoUrl })}
          />
          <Button
            type="submit"
            className="md:col-span-2"
            loading={submitOnline.isPending}
          >
            {t('auth.collector_submit')}
          </Button>
        </form>
      </Card>
    </>
  );
}
