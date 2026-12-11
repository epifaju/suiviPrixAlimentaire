import { useTranslation } from 'react-i18next';
import { usePublicInsights, usePublicPriceHeatmap } from '@/api/usePhase2';
import { PriceHeatmapGrid } from '@/components/charts/PriceHeatmapGrid';
import { Layout } from '@/components/layout/Layout';
import { Badge } from '@/components/ui/Badge';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Spinner } from '@/components/ui/Spinner';
import { formatPrice } from '@/lib/format';
import { localizedProductName } from '@/lib/productLabels';
import { useSelectedCity } from '@/hooks/useSelectedCity';

export function InstitutionalInsightsPage() {
  const { t, i18n } = useTranslation('phase2');
  const { cityId } = useSelectedCity();
  const { data, isLoading, isError } = usePublicInsights();
  const { data: heatmap, isLoading: loadingHeatmap } = usePublicPriceHeatmap(cityId);

  if (isLoading) {
    return (
      <Layout>
        <Spinner className="mx-auto" />
      </Layout>
    );
  }

  if (isError || !data) {
    return (
      <Layout>
        <EmptyState title={t('insights.title')} />
      </Layout>
    );
  }

  return (
    <Layout>
      <header className="mb-8">
        <h1 className="text-2xl font-bold text-primary">{t('insights.title')}</h1>
        <p className="text-slate-600">{t('insights.subtitle')}</p>
        <p className="mt-2 text-sm text-slate-500">{data.disclaimer}</p>
      </header>

      <section className="mb-8 grid gap-4 sm:grid-cols-2">
        <Card header={t('insights.entries_today')}>
          <p className="text-3xl font-bold text-primary">{data.entriesToday}</p>
        </Card>
        <Card header={t('insights.approval_rate')}>
          <p className="text-3xl font-bold text-primary">{data.weeklyApprovalRate}%</p>
        </Card>
      </section>

      <section className="mb-8">
        <Card header={t('insights.heatmap_title')}>
          <p className="mb-4 text-sm text-slate-600">{t('insights.heatmap_subtitle')}</p>
          {loadingHeatmap ? (
            <Spinner className="mx-auto" />
          ) : (
            <PriceHeatmapGrid cells={heatmap?.cells ?? []} />
          )}
        </Card>
      </section>

      <section className="mb-8">
        <h2 className="mb-4 text-xl font-semibold">{t('insights.volatile')}</h2>
        {!data.topVolatileProducts.length ? (
          <p className="text-slate-600">{t('insights.no_volatile')}</p>
        ) : (
          <ul className="grid gap-3">
            {data.topVolatileProducts.map((p) => (
              <li key={p.productId}>
                <Card>
                  <div className="flex flex-wrap items-center justify-between gap-2">
                    <div>
                      <span className="font-medium">
                        {localizedProductName(p.productName, undefined, i18n.language)}
                      </span>
                      <p className="text-sm text-slate-500">
                        {formatPrice(p.minPrice)} – {formatPrice(p.maxPrice)} ·{' '}
                        {t('insights.avg')}: {formatPrice(p.avgPrice)}
                      </p>
                    </div>
                    <Badge variant="warning">+{Number(p.volatilityPct).toFixed(1)}%</Badge>
                  </div>
                </Card>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section>
        <h2 className="mb-4 text-xl font-semibold">{t('insights.shortages')}</h2>
        {!data.activeShortages.length ? (
          <p className="text-slate-600">{t('insights.no_shortages')}</p>
        ) : (
          <ul className="grid gap-3">
            {data.activeShortages.map((s) => (
              <li key={s.id}>
                <Card>
                  <p className="font-medium">
                    {localizedProductName(s.productName, undefined, i18n.language)} · {s.marketName}
                  </p>
                  <p className="text-sm text-slate-600">
                    {s.cityName} · {new Date(s.reportedAt).toLocaleDateString(i18n.language)}
                  </p>
                  {s.comment && <p className="mt-1 text-sm">{s.comment}</p>}
                </Card>
              </li>
            ))}
          </ul>
        )}
      </section>
    </Layout>
  );
}
