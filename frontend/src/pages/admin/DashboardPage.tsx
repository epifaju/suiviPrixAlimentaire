import { useTranslation } from 'react-i18next';
import {
  CollectionHeatmap,
  DashboardStatsCards,
  MarketActivityChart,
  VolatilityChart,
} from '@/components/charts';
import { Card } from '@/components/ui/Card';
import { useAuthStore } from '@/store/authStore';

export function DashboardPage() {
  const { t } = useTranslation();
  const user = useAuthStore((s) => s.user);

  return (
    <>
      <header className="mb-6">
        <h1 className="text-2xl font-bold text-primary">
          {t('auth.admin_dashboard_welcome', { name: user?.fullName ?? '' })}
        </h1>
        <p className="text-slate-600">{t('nav.dashboard')}</p>
      </header>

      <DashboardStatsCards />

      <section className="mt-8 grid gap-6 lg:grid-cols-2">
        <Card header={t('charts.market_activity_title')}>
          <MarketActivityChart />
        </Card>
        <Card header={t('charts.heatmap_title')}>
          <CollectionHeatmap />
        </Card>
      </section>

      <section className="mt-8">
        <Card header={t('charts.volatility_title')}>
          <VolatilityChart />
        </Card>
      </section>
    </>
  );
}
