import { FormEvent, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';
import { useToast } from '@/components/ui/Toast';
import { useMarkets } from '@/api/useMarkets';
import { useProducts } from '@/api/useProducts';
import { useUiStore } from '@/store/uiStore';
import type { PriceEntryRequest } from '@/types/price';

export function CollectorEntryPage() {
  const { t } = useTranslation();
  const toast = useToast();
  const city = useUiStore((s) => s.selectedCity);
  const { data: markets } = useMarkets({ cityId: city?.id, size: 50 });
  const { data: products } = useProducts({ size: 50 });
  const [form, setForm] = useState<PriceEntryRequest>({
    productId: 0,
    marketId: 0,
    price: 0,
    unit: 'kg',
    priceDate: new Date().toISOString().slice(0, 10),
    comment: '',
  });

  const onSubmit = (e: FormEvent) => {
    e.preventDefault();
    toast.show('info', t('auth.collector_submit') + ' — API à connecter');
  };

  return (
    <>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t('auth.collector_entry_title')}</h1>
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
              label: p.name,
            }))}
            onChange={(v) => setForm({ ...form, productId: Number(v) })}
          />
          <Input
            label={t('auth.collector_price_amount')}
            type="number"
            min={0}
            step={0.01}
            value={String(form.price || '')}
            onChange={(e) => setForm({ ...form, price: Number(e.target.value) })}
          />
          <Input
            label={t('auth.collector_unit')}
            value={form.unit}
            onChange={(e) => setForm({ ...form, unit: e.target.value })}
          />
          <Input
            label={t('prices.price_date')}
            type="date"
            value={form.priceDate}
            onChange={(e) => setForm({ ...form, priceDate: e.target.value })}
          />
          <Input
            className="md:col-span-2"
            label={t('auth.collector_notes')}
            value={form.comment ?? ''}
            onChange={(e) => setForm({ ...form, comment: e.target.value })}
          />
          <div className="flex gap-2 md:col-span-2">
            <Button type="submit">{t('auth.collector_submit')}</Button>
            <Button type="button" variant="ghost">
              {t('auth.collector_save_draft')}
            </Button>
          </div>
        </form>
      </Card>
    </>
  );
}
