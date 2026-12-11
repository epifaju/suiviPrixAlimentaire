import { useQuery } from '@tanstack/react-query';
import { useTranslation } from 'react-i18next';
import { apiClient, unwrapApi } from '@/lib/apiClient';
import { STALE_TIME_PRICES } from '@/lib/constants';
import {
  CollectionHeatmap,
  DashboardStatsCards,
  MarketActivityChart,
  VolatilityChart,
} from '@/components/charts';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { useAuthStore } from '@/store/authStore';
import { useVolatility } from '@/api/useAdmin';
import type { DashboardStatsDto } from '@/types/alert';
import type { ApiResponse } from '@/types/common';

const REFETCH_MS = 5 * 60 * 1000;

export function DashboardPageStep10() {
  const { t } = useTranslation(['translation', 'step10']);
  const user = useAuthStore((s) => s.user);
  const { data: volatility } = useVolatility(0, 5);

  useQuery({
    queryKey: ['admin', 'stats', 'dashboard'],
    queryFn: () =>
      unwrapApi(
        apiClient.get<ApiResponse<DashboardStatsDto>>('/api/v1/admin/stats/dashboard'),
      ),
    staleTime: STALE_TIME_PRICES,
    refetchInterval: REFETCH_MS,
  });

  return (
    <>
      <header className="mb-6">
        <h1 className="text-2xl font-bold text-primary">
          {t('auth.admin_dashboard_welcome', { name: user?.fullName ?? '' })}
        </h1>
        <p className="text-slate-600">
          {t('nav.dashboard')} · {t('step10:dashboard.refresh_hint')}
        </p>
        <p className="mt-1 text-sm text-slate-500">{t('step10:dashboard.pilot_hint')}</p>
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

      <section className="mt-8 grid gap-6 lg:grid-cols-2">
        <Card header={t('charts.volatility_title')}>
          <VolatilityChart />
        </Card>
        <Card header={t('step10:dashboard.top_alerts')}>
          <ul className="space-y-3">
            {(volatility?.content ?? []).slice(0, 5).map((item) => (
              <li
                key={item.productId}
                className="flex items-center justify-between rounded-lg border border-slate-100 px-3 py-2"
              >
                <span className="font-medium text-slate-800">{item.productName}</span>
                <Badge variant="danger">+{item.volatilityPct.toFixed(1)}%</Badge>
              </li>
            ))}
          </ul>
        </Card>
      </section>
    </>
  );
}
