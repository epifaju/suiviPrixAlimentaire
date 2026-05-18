import { useTranslation } from 'react-i18next';
import { Link, useParams } from 'react-router-dom';
import { useMarket } from '@/api/useMarkets';
import { useMarketPriceSheet } from '@/api/usePrices';
import { Layout } from '@/components/layout/Layout';
import { Badge } from '@/components/ui/Badge';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Spinner } from '@/components/ui/Spinner';
import { formatPrice } from '@/lib/format';
import { localizedProductName, localizedUnit } from '@/lib/productLabels';
import { MarketLocationMap } from '@/components/markets/MarketLocationMap';

export function MarketDetailPage() {
  const { t, i18n } = useTranslation();
  const { marketId } = useParams();
  const id = Number(marketId);
  const { data: market, isLoading: loadingMarket } = useMarket(id);
  const { data: sheet, isLoading: loadingSheet } = useMarketPriceSheet(id);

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
        <div className="mt-2">
          <Badge variant="info">{market.marketType}</Badge>
        </div>
      </header>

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
