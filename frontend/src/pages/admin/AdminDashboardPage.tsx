import { useTranslation } from 'react-i18next';
import { useDashboardStats } from '@/api/useAdmin';
import { Card } from '@/components/ui/Card';
import { Spinner } from '@/components/ui/Spinner';
import { useAuthStore } from '@/store/authStore';
import { formatPercent } from '@/lib/format';

export function AdminDashboardPage() {
  const { t } = useTranslation();
  const user = useAuthStore((s) => s.user);
  const { data, isLoading } = useDashboardStats();

  if (isLoading) return <Spinner className="mx-auto" />;

  return (
    <>
      <h1 className="mb-2 text-2xl font-bold text-primary">
        {t('auth.admin_dashboard_welcome', { name: user?.fullName ?? '' })}
      </h1>
      <p className="mb-6 text-slate-600">{t('nav.dashboard')}</p>
      <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        <Card header={t('auth.admin_stats_approved_today')}>
          <p className="text-3xl font-bold">{data?.totalEntriesToday ?? 0}</p>
        </Card>
        <Card header={t('auth.admin_stats_pending')}>
          <p className="text-3xl font-bold">{data?.pendingValidations ?? 0}</p>
        </Card>
        <Card header={t('auth.admin_stats_anomalies')}>
          <p className="text-3xl font-bold">{data?.anomaliesCount ?? 0}</p>
        </Card>
        <Card header={t('auth.admin_stats_users')}>
          <p className="text-3xl font-bold">{data?.activeCollectors ?? 0}</p>
          <p className="text-sm text-slate-500">
            {t('prices.confidence_score')}: {formatPercent(data?.approvalRate ?? 0)}
          </p>
        </Card>
      </section>
      <section className="mt-8 grid gap-4 lg:grid-cols-2">
        <Card header={t('home.featured_products')}>
          <ul className="space-y-2 text-sm">
            {(data?.topProductsByActivity ?? []).map((p) => (
              <li key={p.id} className="flex justify-between">
                <span>{p.name}</span>
                <span>{p.entryCount}</span>
              </li>
            ))}
          </ul>
        </Card>
        <Card header={t('markets.active_markets')}>
          <ul className="space-y-2 text-sm">
            {(data?.topMarketsByActivity ?? []).map((m) => (
              <li key={m.id} className="flex justify-between">
                <span>{m.name}</span>
                <span>{m.entryCount}</span>
              </li>
            ))}
          </ul>
        </Card>
      </section>
    </>
  );
}
