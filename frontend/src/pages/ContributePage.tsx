import { FormEvent, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { useSubmitCommunityPrice } from '@/api/usePhase2';
import { useMarkets } from '@/api/useMarkets';
import { useProducts } from '@/api/useProducts';
import { Layout } from '@/components/layout/Layout';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';
import { useToast } from '@/components/ui/Toast';
import { useAuthStore } from '@/store/authStore';
import { useUiStore } from '@/store/uiStore';
import { PhotoUploadField } from '@/components/forms/PhotoUploadField';
import { localizedProductName } from '@/lib/productLabels';
import type { PriceEntryRequest } from '@/types/price';
import axios from 'axios';

export function ContributePage() {
  const { t, i18n } = useTranslation('phase2');
  const toast = useToast();
  const { isAuthenticated } = useAuthStore();
  const city = useUiStore((s) => s.selectedCity);
  const { data: markets } = useMarkets({ cityId: city?.id, size: 50 });
  const { data: products } = useProducts({ size: 50 });
  const submit = useSubmitCommunityPrice();

  const [form, setForm] = useState<PriceEntryRequest>({
    productId: 0,
    marketId: 0,
    price: 0,
    unit: 'kg',
    priceDate: new Date().toISOString().slice(0, 10),
    comment: '',
  });

  if (!isAuthenticated) {
    return (
      <Layout>
        <Card>
          <p className="mb-4">{t('contribute.login_required')}</p>
          <Link to="/connexion">
            <Button variant="primary">{t('contribute.login_required')}</Button>
          </Link>
        </Card>
      </Layout>
    );
  }

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!form.productId || !form.marketId || form.price <= 0) return;
    try {
      await submit.mutateAsync(form);
      toast.show('success', t('contribute.success'));
      setForm((f) => ({ ...f, price: 0, comment: '' }));
    } catch (err) {
      if (axios.isAxiosError(err) && err.response?.status === 429) {
        toast.show('error', t('contribute.limit'));
      }
    }
  };

  return (
    <Layout>
      <header className="mb-6">
        <h1 className="text-2xl font-bold text-primary">{t('contribute.title')}</h1>
        <p className="text-slate-600">{t('contribute.subtitle')}</p>
      </header>
      <Card>
        <form className="grid gap-4 md:grid-cols-2" onSubmit={onSubmit}>
          <Select
            label={t('shortage.product')}
            value={String(form.productId || '')}
            options={(products?.content ?? []).map((p) => ({
              value: String(p.id),
              label: localizedProductName(p.name, p.namePt, i18n.language),
            }))}
            onChange={(v) => setForm({ ...form, productId: Number(v) })}
          />
          <Select
            label={t('contribute.market')}
            value={String(form.marketId || '')}
            options={(markets?.content ?? []).map((m) => ({
              value: String(m.id),
              label: m.name,
            }))}
            onChange={(v) => setForm({ ...form, marketId: Number(v) })}
          />
          <Input
            label={t('contribute.price')}
            type="number"
            min={0}
            step="0.01"
            value={form.price || ''}
            onChange={(e) => setForm({ ...form, price: Number(e.target.value) })}
          />
          <Input
            label={t('contribute.unit')}
            value={form.unit}
            onChange={(e) => setForm({ ...form, unit: e.target.value })}
          />
          <Input
            type="date"
            label={t('contribute.date')}
            value={form.priceDate}
            onChange={(e) => setForm({ ...form, priceDate: e.target.value })}
          />
          <Input
            className="md:col-span-2"
            label={t('shortage.comment')}
            value={form.comment ?? ''}
            onChange={(e) => setForm({ ...form, comment: e.target.value })}
          />
          <PhotoUploadField
            value={form.photoUrl}
            onChange={(photoUrl) => setForm({ ...form, photoUrl })}
          />
          <div className="md:col-span-2">
            <Button type="submit" variant="primary" disabled={submit.isPending}>
              {t('contribute.submit')}
            </Button>
          </div>
        </form>
      </Card>
    </Layout>
  );
}
