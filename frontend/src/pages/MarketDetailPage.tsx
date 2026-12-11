import { FormEvent, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useParams } from 'react-router-dom';
import { useReportStockShortage, useStockShortages } from '@/api/usePhase2';
import { useMarket } from '@/api/useMarkets';
import { useMarketPriceSheet } from '@/api/usePrices';
import { Layout } from '@/components/layout/Layout';
import { Badge } from '@/components/ui/Badge';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';
import { Spinner } from '@/components/ui/Spinner';
import { useToast } from '@/components/ui/Toast';
import { useAuthStore } from '@/store/authStore';
import { formatPrice } from '@/lib/format';
import { localizedProductName, localizedUnit } from '@/lib/productLabels';
import { MarketLocationMap } from '@/components/markets/MarketLocationMap';

export function MarketDetailPage() {
  const { t, i18n } = useTranslation(['translation', 'phase2']);
  const toast = useToast();
  const { isAuthenticated } = useAuthStore();
  const { marketId } = useParams();
  const id = Number(marketId);
  const { data: market, isLoading: loadingMarket } = useMarket(id);
  const { data: sheet, isLoading: loadingSheet } = useMarketPriceSheet(id);
  const { data: shortagesPage } = useStockShortages(id);
  const shortages = shortagesPage?.content ?? [];
  const reportShortage = useReportStockShortage();
  const [showReport, setShowReport] = useState(false);
  const [productId, setProductId] = useState(0);
  const [comment, setComment] = useState('');

  if (loadingMarket || loadingSheet) {
    return (
      <Layout>
        <Spinner className="mx-auto" />
      </Layout>
    );
  }

  if (!market) {
    return (
      <Layout>
        <EmptyState title={t('errors.market_not_found')} />
      </Layout>
    );
  }

  const hasCoords = market.lat != null && market.lng != null;

  return (
    <Layout>
      <header className="mb-6">
        <h1 className="text-2xl font-bold text-primary">{market.name}</h1>
        <p className="text-slate-600">
          {market.city.name} · {market.address ?? t('markets.address')}
        </p>
        <div className="mt-2 flex flex-wrap items-center gap-2">
          <Badge variant="info">{market.marketType}</Badge>
          {isAuthenticated && (
            <Button type="button" variant="ghost" onClick={() => setShowReport((v) => !v)}>
              {t('phase2:shortage.report_btn')}
            </Button>
          )}
        </div>
      </header>

      {showReport && isAuthenticated && (
        <Card className="mb-6" header={t('phase2:shortage.report_title')}>
          <form
            className="grid gap-3 md:grid-cols-2"
            onSubmit={async (e: FormEvent) => {
              e.preventDefault();
              if (!productId) return;
              await reportShortage.mutateAsync({ productId, marketId: id, comment });
              toast.show('success', t('phase2:shortage.success'));
              setShowReport(false);
              setComment('');
            }}
          >
            <Select
              label={t('phase2:shortage.product')}
              value={String(productId || '')}
              options={(sheet?.products ?? []).map((row) => ({
                value: String(row.product.id),
                label: localizedProductName(row.product.name, row.product.namePt, i18n.language),
              }))}
              onChange={(v) => setProductId(Number(v))}
            />
            <Input
              label={t('phase2:shortage.comment')}
              value={comment}
              onChange={(ev) => setComment(ev.target.value)}
            />
            <div className="md:col-span-2">
              <Button type="submit" variant="primary" disabled={reportShortage.isPending}>
                {t('phase2:shortage.submit')}
              </Button>
            </div>
          </form>
        </Card>
      )}

      {shortages.length > 0 && (
        <section className="mb-6">
          <h2 className="mb-2 text-lg font-semibold">{t('phase2:shortage.active_title')}</h2>
          <ul className="grid gap-2">
            {shortages.map((s) => (
              <li key={s.id}>
                <Card>
                  <span className="font-medium">{s.productName}</span>
                  {s.comment && <p className="text-sm text-slate-600">{s.comment}</p>}
                </Card>
              </li>
            ))}
          </ul>
        </section>
      )}

      <section className="mb-8 grid gap-6 lg:grid-cols-2">
        <Card header={t('markets.schedule')}>
          <ul className="space-y-1 text-sm">
            {Object.entries(market.schedule ?? {}).map(([day, hours]) => (
              <li key={day} className="flex justify-between gap-4">
                <span className="capitalize">{day}</span>
                <span>{hours}</span>
              </li>
            ))}
            {!Object.keys(market.schedule ?? {}).length && (
              <li className="text-slate-500">{t('common.empty')}</li>
            )}
          </ul>
        </Card>

        {hasCoords && (
          <Card header={t('markets.map_view')}>
            <MarketLocationMap lat={market.lat!} lng={market.lng!} label={market.name} />
          </Card>
        )}
      </section>

      <section>
        <h2 className="mb-4 text-xl font-semibold">
          {t('prices.today_prices')} · {sheet?.priceDate}
        </h2>
        {!sheet?.products.length ? (
          <EmptyState title={t('prices.no_prices_title')} description={t('prices.no_prices_description')} />
        ) : (
          <>
            <ul className="grid gap-4 md:hidden">
              {sheet.products.map((row) => (
                <li key={row.product.id}>
                  <Card
                    header={localizedProductName(
                      row.product.name,
                      row.product.namePt,
                      i18n.language,
                    )}
                    footer={localizedUnit(row.unit, i18n.language)}
                    onClick={() => {
                      window.location.href = `/prix/${row.product.id}`;
                    }}
                  >
                    <p className="text-xl font-bold text-primary">{formatPrice(row.avgPrice)}</p>
                    <p className="text-sm text-slate-500">
                      {formatPrice(row.minPrice)} – {formatPrice(row.maxPrice)}
                    </p>
                  </Card>
                </li>
              ))}
            </ul>
            <div className="hidden overflow-x-auto rounded-xl border border-slate-200 bg-white md:block">
              <table className="w-full text-left text-sm">
                <thead className="border-b bg-slate-50">
                  <tr>
                    <th className="px-4 py-3">{t('prices.product_detail')}</th>
                    <th className="px-4 py-3">{t('prices.average_price')}</th>
                    <th className="px-4 py-3">{t('prices.min_price')}</th>
                    <th className="px-4 py-3">{t('prices.max_price')}</th>
                  </tr>
                </thead>
                <tbody>
                  {sheet.products.map((row) => (
                    <tr key={row.product.id} className="border-b last:border-0">
                      <td className="px-4 py-3">
                        <Link to={`/prix/${row.product.id}`} className="text-secondary underline">
                          {localizedProductName(
                            row.product.name,
                            row.product.namePt,
                            i18n.language,
                          )}
                        </Link>
                      </td>
                      <td className="px-4 py-3 font-semibold">{formatPrice(row.avgPrice)}</td>
                      <td className="px-4 py-3">{formatPrice(row.minPrice)}</td>
                      <td className="px-4 py-3">{formatPrice(row.maxPrice)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </>
        )}
      </section>
    </Layout>
  );
}
