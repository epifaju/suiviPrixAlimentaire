import clsx from 'clsx';
import { AlertTriangle, CheckCircle2, ClipboardList, Users } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useDashboardStats } from '@/api/useAdmin';
import type { DashboardStatsDto } from '@/types/alert';
import { formatPercent } from '@/lib/format';
import { ChartSkeleton } from './ChartSkeleton';
import { Button } from '@/components/ui/Button';
import { EmptyState } from '@/components/ui/EmptyState';

interface StatCardConfig {
  key: keyof Pick<
    DashboardStatsDto,
    'totalEntriesToday' | 'pendingValidations' | 'anomaliesCount' | 'approvalRate'
  >;
  labelKey: string;
  icon: typeof ClipboardList;
  color: string;
  format?: (v: number) => string;
}

const CARDS: StatCardConfig[] = [
  {
    key: 'totalEntriesToday',
    labelKey: 'charts.stat_entries_today',
    icon: ClipboardList,
    color: 'border-l-primary bg-blue-50',
  },
  {
    key: 'pendingValidations',
    labelKey: 'charts.stat_pending',
    icon: CheckCircle2,
    color: 'border-l-amber-500 bg-amber-50',
  },
  {
    key: 'anomaliesCount',
    labelKey: 'charts.stat_anomalies',
    icon: AlertTriangle,
    color: 'border-l-red-500 bg-red-50',
  },
  {
    key: 'approvalRate',
    labelKey: 'charts.stat_approval_rate',
    icon: Users,
    color: 'border-l-green-600 bg-green-50',
    format: (v) => formatPercent(v),
  },
];

function useDeltaLabel() {
  const { t } = useTranslation();
  return (current: number, previous: number | undefined) => {
    if (previous == null) return t('charts.vs_yesterday_na');
    const diff = current - previous;
    if (diff === 0) return t('charts.vs_yesterday_stable');
    const sign = diff > 0 ? '+' : '';
    return t('charts.vs_yesterday', { value: `${sign}${diff}` });
  };
}

interface DashboardStatsCardsProps {
  previous?: Partial<DashboardStatsDto>;
}

export function DashboardStatsCards({ previous }: DashboardStatsCardsProps) {
  const { t } = useTranslation();
  const deltaLabel = useDeltaLabel();
  const { data, isLoading, isError, refetch } = useDashboardStats();

  if (isLoading) {
    return (
      <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {CARDS.map((c) => (
          <ChartSkeleton key={c.key} height={112} />
        ))}
      </section>
    );
  }

  if (isError || !data) {
    return (
      <EmptyState
        title={t('charts.error_title')}
        description={t('charts.error_description')}
        action={
          <Button variant="secondary" onClick={() => void refetch()}>
            {t('common.retry')}
          </Button>
        }
      />
    );
  }

  return (
    <section className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
      {CARDS.map(({ key, labelKey, icon: Icon, color, format }) => {
        const raw = data[key];
        const value = typeof raw === 'number' ? raw : Number(raw);
        const prevRaw = previous?.[key];
        const prev = prevRaw != null ? Number(prevRaw) : undefined;
        return (
          <article
            key={key}
            className={clsx('rounded-xl border border-slate-200 border-l-4 p-4 shadow-sm', color)}
          >
            <div className="flex items-start justify-between gap-2">
              <p className="text-sm font-medium text-slate-600">{t(labelKey)}</p>
              <Icon className="h-5 w-5 shrink-0 text-slate-500" aria-hidden />
            </div>
            <p className="mt-2 text-3xl font-bold text-slate-900">
              {format ? format(value) : value}
            </p>
            <p className="mt-1 text-xs text-slate-500">{deltaLabel(value, prev)}</p>
          </article>
        );
      })}
    </section>
  );
}
