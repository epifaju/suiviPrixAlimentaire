import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useParams } from 'react-router-dom';
import { usePriceForecast } from '@/api/usePhase2';
import { usePriceHistory } from '@/api/usePrices';
import { PriceHistoryChart, TrendIndicator } from '@/components/charts';
import { Layout } from '@/components/layout/Layout';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { formatPrice } from '@/lib/format';
import { localizedProductName } from '@/lib/productLabels';

export function PriceHistoryPage() {
  const { t, i18n } = useTranslation(['translation', 'phase2']);
  const { productId, marketId } = useParams();
  const [days, setDays] = useState(30);
  const pid = Number(productId);
  const mid = Number(marketId);
  const { data, isLoading, isError, refetch } = usePriceHistory(pid, mid, days);
  const { data: forecast } = usePriceForecast(pid, mid, 14);

  return (
    <Layout>
      <header className="mb-6">
        <h1 className="text-2xl font-bold text-primary">
          {data
            ? `${localizedProductName(data.product.name, data.product.namePt, i18n.language)} · ${data.market.name}`
            : t('prices.history_title')}
        </h1>
        {data && (
          <p className="mt-2 flex flex-wrap items-center gap-3">
            <span className="text-lg font-semibold text-primary">{formatPrice(data.avgPrice)}</span>
            <TrendIndicator trend={data.trend} variationPct={data.variationPct} size="lg" />
          </p>
        )}
      </header>

      <section className="mb-4 flex gap-2">
        {[7, 30, 90].map((d) => (
          <Button key={d} variant={days === d ? 'primary' : 'ghost'} onClick={() => setDays(d)}>
            {t(`common.period_${d}d` as 'common.period_7d')}
          </Button>
        ))}
      </section>

      <Card className="mb-6" header={t('prices.history_chart')}>
        <PriceHistoryChart
          points={data?.points ?? []}
          unit={data?.product.defaultUnit ?? undefined}
          days={days}
          isLoading={isLoading}
          isError={isError}
          onRetry={() => void refetch()}
        />
      </Card>

      {forecast && (
        <Card className="mb-6" header={t('phase2:forecast.title')}>
          <div className="grid gap-4 sm:grid-cols-3">
            <div>
              <p className="text-sm text-slate-500">{t('phase2:forecast.current')}</p>
              <p className="text-lg font-semibold">{formatPrice(forecast.currentAvgPrice)}</p>
            </div>
            <div>
              <p className="text-sm text-slate-500">{t('phase2:forecast.predicted')}</p>
              <p className="text-lg font-semibold text-primary">{formatPrice(forecast.forecastPrice)}</p>
            </div>
            <div>
              <p className="text-sm text-slate-500">{t('phase2:forecast.variation')}</p>
              <p className="text-lg font-semibold">
                {forecast.variationPct > 0 ? '+' : ''}
                {forecast.variationPct}%
              </p>
            </div>
          </div>
          <p className="mt-3 text-xs text-slate-500">{t('phase2:forecast.disclaimer')}</p>
        </Card>
      )}

      {data && !forecast && days >= 30 && (
        <p className="mb-4 text-sm text-slate-500">{t('phase2:forecast.unavailable')}</p>
      )}

      {data && (
        <section className="grid grid-cols-1 gap-4 text-center sm:grid-cols-3">
          <Card header={t('prices.avg')}>{formatPrice(data.avgPrice)}</Card>
          <Card header={t('prices.min')}>{formatPrice(data.minPrice)}</Card>
          <Card header={t('prices.max')}>{formatPrice(data.maxPrice)}</Card>
        </section>
      )}
    </Layout>
  );
}

