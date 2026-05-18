import { FormEvent, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useCities } from '@/api/useCities';
import { useMarkets } from '@/api/useMarkets';
import { useProducts } from '@/api/useProducts';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';
import type { AlertRequest } from '@/types/alert';
import type { ThresholdType } from '@/types/common';
import { useUiStore } from '@/store/uiStore';

interface AlertFormProps {
  loading?: boolean;
  onSubmit: (body: AlertRequest) => Promise<void>;
}

export function AlertForm({ loading, onSubmit }: AlertFormProps) {
  const { t } = useTranslation();
  const city = useUiStore((s) => s.selectedCity);
  const { data: products } = useProducts({ size: 50 });
  const { data: markets } = useMarkets({ cityId: city?.id, size: 50 });
  const { data: cities } = useCities();

  const [form, setForm] = useState<AlertRequest>({
    productId: 0,
    marketId: undefined,
    cityId: city?.id,
    thresholdType: 'ABOVE',
    thresholdValue: 0,
    channel: 'PUSH',
    isActive: true,
  });

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    if (!form.productId || form.thresholdValue <= 0) return;
    await onSubmit({
      ...form,
      marketId: form.marketId || undefined,
      cityId: form.cityId || undefined,
    });
  };

  return (
    <form className="grid gap-4 md:grid-cols-2" onSubmit={(e) => void submit(e)}>
      <Select
        label={t('auth.collector_select_product')}
        value={String(form.productId || '')}
        options={[
          { value: '', label: '—' },
          ...(products?.content ?? []).map((p) => ({ value: String(p.id), label: p.name })),
        ]}
        onChange={(v) => setForm({ ...form, productId: Number(v) })}
      />
      <Select
        label={t('auth.collector_select_market')}
        value={String(form.marketId ?? '')}
        options={[
          { value: '', label: t('step9.all_markets') },
          ...(markets?.content ?? []).map((m) => ({ value: String(m.id), label: m.name })),
        ]}
        onChange={(v) => setForm({ ...form, marketId: v ? Number(v) : undefined })}
      />
      <Select
        label={t('nav.city')}
        value={String(form.cityId ?? '')}
        options={[
          { value: '', label: '—' },
          ...(cities ?? []).map((c) => ({ value: String(c.id), label: c.name })),
        ]}
        onChange={(v) => setForm({ ...form, cityId: v ? Number(v) : undefined })}
      />
      <Select
        label={t('step9.threshold_type')}
        value={form.thresholdType}
        options={[
          { value: 'ABOVE', label: t('step9.threshold_above') },
          { value: 'BELOW', label: t('step9.threshold_below') },
          { value: 'VARIATION_PCT', label: t('step9.threshold_variation') },
        ]}
        onChange={(v) => setForm({ ...form, thresholdType: v as ThresholdType })}
      />
      <Input
        label={t('step9.threshold_value')}
        type="number"
        min={0}
        step={0.01}
        value={String(form.thresholdValue || '')}
        onChange={(e) => setForm({ ...form, thresholdValue: Number(e.target.value) })}
      />
      <Select
        label={t('step9.channel')}
        value={form.channel ?? 'PUSH'}
        options={[{ value: 'PUSH', label: 'Push' }]}
        onChange={(v) => setForm({ ...form, channel: v })}
      />
      <div className="md:col-span-2">
        <Button type="submit" className="w-full sm:w-auto" loading={loading}>
          {t('step9.create_alert')}
        </Button>
      </div>
    </form>
  );
}
