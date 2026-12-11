// ============================================================
// Fichier : frontend/src/pages/PriceComparisonPage.tsx
// Étape : P1 – Tri confiance / fraîcheur + badges
// Rôle : Comparaison multi-marchés d'un produit
// ============================================================

import { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useProduct } from '@/api/useProducts';
import { usePriceComparison } from '@/api/usePrices';
import { useSelectedCity } from '@/hooks/useSelectedCity';
import { MarketTrendInline, PriceComparisonChart } from '@/components/charts';
import { Layout } from '@/components/layout/Layout';
import { ConfidenceLevelBadge } from '@/components/prices/ConfidenceLevelBadge';
import { FreshnessBadge } from '@/components/prices/FreshnessBadge';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Spinner } from '@/components/ui/Spinner';
import { formatPrice } from '@/lib/format';
import { localizedProductName } from '@/lib/productLabels';
import type { MarketPriceDto } from '@/types/price';
import { hoursSince } from '@/utils/priceQuality';

type SortMode = 'price' | 'distance' | 'confidence' | 'freshness';

const SORT_MODES: SortMode[] = ['price', 'distance', 'confidence', 'freshness'];

export function PriceComparisonPage() {
  const { t, i18n } = useTranslation();
  const navigate = useNavigate();
  const { productId } = useParams();
  const id = Number(productId);
  const validProductId = Number.isFinite(id) && id > 0 ? id : undefined;
  const { city, cityId, isReady: cityReady } = useSelectedCity();
  const productQuery = useProduct(validProductId);
  const [sort, setSort] = useState<SortMode>('price');
  const [coords, setCoords] = useState<{ lat?: number; lng?: number }>({});

  const compareEnabled = cityReady && productQuery.isSuccess;
  const { data, isLoading, isError, refetch } = usePriceComparison(
    validProductId,
    cityId,
    coords.lat,
    coords.lng,
    { enabled: compareEnabled },
  );

  useEffect(() => {
    if (productQuery.isError) {
      navigate('/produits', { replace: true });
    }
  }, [productQuery.isError, navigate]);

  const markets = useMemo(() => {
    const list = [...(data?.markets ?? [])];
    switch (sort) {
      case 'distance':
        return list.sort((a, b) => (a.distanceKm ?? 999) - (b.distanceKm ?? 999));
      case 'confidence':
        return list.sort((a, b) => b.confidenceScore - a.confidenceScore);
      case 'freshness':
        return list.sort((a, b) => hoursSince(a.priceDate) - hoursSince(b.priceDate));
      case 'price':
      default:
        return list.sort((a, b) => a.avgPrice - b.avgPrice);
    }
  }, [data?.markets, sort]);

  const requestLocation = () => {
    navigator.geolocation.getCurrentPosition((pos) => {
      setCoords({ lat: pos.coords.latitude, lng: pos.coords.longitude });
    });
  };

  return (
    <Layout>
      {!validProductId || productQuery.isLoading || (compareEnabled && isLoading) ? (
        <Spinner className="mx-auto" />
      ) : isError || !data ? (
        <EmptyState title={t('prices.no_data')} />
      ) : (
        <>
          <header className="mb-6">
            <h1 className="text-2xl font-bold text-primary">
              {localizedProductName(
                data.product.name,
                productQuery.data?.namePt ?? data.product.namePt,
                i18n.language,
              )}
            </h1>
            <p className="text-slate-600">
              {city?.name} · {data.priceDate} · {t('prices.savings')}:{' '}
              {formatPrice(data.savingsAmount)} ({data.savingsPct}%)
            </p>
          </header>

          <section className="mb-4 flex flex-wrap gap-2">
            {SORT_MODES.map((mode) => (
              <Button
                key={mode}
                variant={sort === mode ? 'primary' : 'ghost'}
                onClick={() => setSort(mode)}
              >
                {t(`common.sort_${mode === 'price' ? 'price_asc' : mode}`)}
              </Button>
            ))}
            <Button variant="secondary" onClick={requestLocation}>
              {t('markets.use_my_location')}
            </Button>
          </section>

          <Card className="mb-6" header={t('prices.comparison_title')}>
            <PriceComparisonChart
              markets={markets}
              isLoading={isLoading}
              isError={isError}
              onRetry={() => void refetch()}
            />
          </Card>

          {!markets.length ? (
            <EmptyState
              title={t('prices.no_prices_title')}
              description={t('prices.no_prices_description')}
              actionLabel={t('nav.products')}
              onAction={() => navigate('/produits')}
            />
          ) : (
            <ul className="grid gap-4 md:grid-cols-2">
              {markets.map((market: MarketPriceDto) => {
                const isCheapest = data.cheapestMarket?.marketId === market.marketId;
                return (
                  <li key={market.marketId}>
                    <Card
                      header={
                        <span className="flex flex-wrap items-center justify-between gap-2">
                          {market.marketName}
                          {isCheapest && (
                            <Badge variant="success">{t('common.best_price')}</Badge>
                          )}
                        </span>
                      }
                      footer={`${market.cityName} · ${market.marketType}`}
                    >
                      <p className="text-2xl font-bold text-primary">
                        {formatPrice(market.avgPrice)}
                      </p>
                      <div className="mt-2 flex flex-wrap gap-2">
                        <ConfidenceLevelBadge score={market.confidenceScore} />
                        <FreshnessBadge priceDate={market.priceDate} />
                      </div>
                      <MarketTrendInline
                        productId={validProductId!}
                        marketId={market.marketId}
                      />
                      <p className="text-sm text-slate-500">
                        {formatPrice(market.minPrice)} – {formatPrice(market.maxPrice)} /{' '}
                        {market.unit}
                      </p>
                      {market.distanceKm != null && (
                        <p className="text-sm">{market.distanceKm.toFixed(1)} km</p>
                      )}
                      <Button
                        className="mt-3"
                        variant="secondary"
                        size="sm"
                        onClick={() =>
                          navigate(`/historique/${validProductId}/${market.marketId}`)
                        }
                      >
                        {t('prices.view_trend')}
                      </Button>
                      <Link
                        to={`/marche/${market.marketId}`}
                        className="mt-2 block text-sm text-secondary underline"
                      >
                        {t('markets.view_sheet')}
                      </Link>
                    </Card>
                  </li>
                );
              })}
            </ul>
          )}
        </>
      )}
    </Layout>
  );
}
