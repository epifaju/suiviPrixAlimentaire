import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { useBasketComparison } from '@/api/usePrices';
import { useCompareSavedBasket, useCreateBasket, useDeleteBasket, useSavedBaskets } from '@/api/useBaskets';
import { BasketTrendChart } from '@/components/charts';
import { BasketCompareResults } from '@/components/basket/BasketCompareResults';
import { ProductSearchSelect } from '@/components/basket/ProductSearchSelect';
import { Layout } from '@/components/layout/Layout';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Input } from '@/components/ui/Input';
import { Modal } from '@/components/ui/Modal';
import { Spinner } from '@/components/ui/Spinner';
import { useAuthStore } from '@/store/authStore';
import { useBasketStore } from '@/store/basketStore';
import { useUiStore } from '@/store/uiStore';
import { localizedProductName, localizedUnit } from '@/lib/productLabels';
import type { MarketBasketDto } from '@/types/price';

export function BasketPageContent() {
  const { t, i18n } = useTranslation();
  const city = useUiStore((s) => s.selectedCity);
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const { items, addItem, removeItem, updateQuantity, clearBasket } = useBasketStore();
  const compare = useBasketComparison();
  const createBasket = useCreateBasket();
  const compareSaved = useCompareSavedBasket();
  const { data: savedBaskets, isLoading: loadingSaved } = useSavedBaskets(isAuthenticated);
  const deleteBasket = useDeleteBasket();

  const [result, setResult] = useState<MarketBasketDto[] | null>(null);
  const [missing, setMissing] = useState<string[]>([]);
  const [selectedMarketId, setSelectedMarketId] = useState<number | undefined>();
  const [selectedMarketName, setSelectedMarketName] = useState('');
  const [saveOpen, setSaveOpen] = useState(false);
  const [basketName, setBasketName] = useState('');
  const [qty, setQty] = useState('1');
  const [unit, setUnit] = useState('kg');
  const [showTrend, setShowTrend] = useState(false);

  const runCompare = async () => {
    if (!city?.id || !items.length) return;
    const data = await compare.mutateAsync({
      cityId: city.id,
      items: items.map((i) => ({
        productId: i.productId,
        quantity: i.quantity,
        unit: i.unit,
      })),
    });
    setResult(data.markets);
    setMissing(data.missingProducts.map((p) => p.name));
    const cheapest = data.markets[0];
    if (cheapest) {
      setSelectedMarketId(cheapest.market.id);
      setSelectedMarketName(cheapest.market.name);
    }
  };

  const handleSave = async () => {
    if (!basketName.trim() || !items.length) return;
    await createBasket.mutateAsync({ name: basketName.trim(), items });
    setSaveOpen(false);
    setBasketName('');
  };

  const compareSavedBasket = async (basketId: number) => {
    if (!city?.id) return;
    const data = await compareSaved.mutateAsync({ basketId, cityId: city.id });
    setResult(data.markets);
    setMissing(data.missingProducts.map((p) => p.name));
  };

  return (
    <Layout>
      <header className="mb-6">
        <h1 className="text-2xl font-bold text-primary">{t('basket.my_basket')}</h1>
        <p className="text-sm text-slate-600">
          {city?.name} · {t('step9.guest_basket_hint')}
        </p>
      </header>

      {isAuthenticated && (
        <section className="mb-8">
          <h2 className="mb-4 text-lg font-semibold">{t('step9.saved_baskets')}</h2>
          {loadingSaved ? (
            <Spinner />
          ) : !savedBaskets?.length ? (
            <p className="text-sm text-slate-500">{t('step9.no_saved_baskets')}</p>
          ) : (
            <ul className="grid gap-3 md:grid-cols-2">
              {savedBaskets.map((b) => (
                <li key={b.id}>
                  <Card
                    header={b.name}
                    footer={`${b.items.length} ${t('basket.items_count', { count: b.items.length })}`}
                  >
                    <div className="flex flex-wrap gap-2">
                      <Button size="sm" variant="secondary" onClick={() => void compareSavedBasket(b.id)}>
                        {t('basket.compare_action')}
                      </Button>
                      <Button
                        size="sm"
                        variant="danger"
                        loading={deleteBasket.isPending}
                        onClick={() => deleteBasket.mutate(b.id)}
                      >
                        {t('common.delete')}
                      </Button>
                    </div>
                  </Card>
                </li>
              ))}
            </ul>
          )}
        </section>
      )}

      <section className="mb-8">
        <h2 className="mb-4 text-lg font-semibold">{t('step9.temp_basket')}</h2>
        <Card className="mb-4">
          <ProductSearchSelect
            onSelect={(p) => {
              addItem({
                productId: p.id,
                productName: p.name,
                quantity: Number(qty) || 1,
                unit: unit || p.unit,
                category: p.category,
              });
            }}
          />
          <div className="mt-4 grid gap-3 sm:grid-cols-2">
            <Input
              label={t('basket.quantity')}
              type="number"
              min={0.1}
              step={0.1}
              value={qty}
              onChange={(e) => setQty(e.target.value)}
            />
            <Input label={t('auth.collector_unit')} value={unit} onChange={(e) => setUnit(e.target.value)} />
          </div>
        </Card>

        {!items.length ? (
          <EmptyState
            title={t('basket.empty_title')}
            description={t('basket.empty_description')}
            action={
              <Link to="/produits">
                <Button>{t('basket.empty_action')}</Button>
              </Link>
            }
          />
        ) : (
          <>
            <ul className="mb-4 grid gap-4 md:grid-cols-2">
              {items.map((item) => (
                <li key={item.productId}>
                  <Card
                    header={localizedProductName(item.productName, undefined, i18n.language)}
                    footer={localizedUnit(item.unit, i18n.language)}
                  >
                    <div className="flex flex-wrap items-end gap-3">
                      <Input
                        label={t('basket.quantity')}
                        type="number"
                        min={0.1}
                        step={0.1}
                        className="max-w-[120px]"
                        value={String(item.quantity)}
                        onChange={(e) => updateQuantity(item.productId, Number(e.target.value))}
                      />
                      <Button variant="danger" size="sm" onClick={() => removeItem(item.productId)}>
                        {t('basket.remove_from_basket')}
                      </Button>
                    </div>
                  </Card>
                </li>
              ))}
            </ul>
            <div className="flex flex-wrap gap-2">
              <Button loading={compare.isPending} onClick={() => void runCompare()}>
                {t('basket.compare_action')}
              </Button>
              <Button variant="ghost" onClick={() => clearBasket()}>
                {t('basket.clear_basket')}
              </Button>
              {isAuthenticated && (
                <Button variant="secondary" onClick={() => setSaveOpen(true)}>
                  {t('step9.save_basket')}
                </Button>
              )}
              {result && (
                <Button variant="secondary" onClick={() => setShowTrend((v) => !v)}>
                  {t('step9.view_basket_trend')}
                </Button>
              )}
            </div>
          </>
        )}
      </section>

      {showTrend && result && (
        <section className="mb-8">
          <BasketTrendChart
            items={items}
            marketId={selectedMarketId}
            marketName={selectedMarketName}
          />
        </section>
      )}

      {compare.isPending && <Spinner className="mx-auto" />}
      {result && <BasketCompareResults markets={result} missing={missing} />}

      <Modal open={saveOpen} onClose={() => setSaveOpen(false)} title={t('step9.save_basket')}>
        <Input label={t('step9.basket_name')} value={basketName} onChange={(e) => setBasketName(e.target.value)} />
        <Button className="mt-4 w-full" loading={createBasket.isPending} onClick={() => void handleSave()}>
          {t('common.save')}
        </Button>
      </Modal>
    </Layout>
  );
}
