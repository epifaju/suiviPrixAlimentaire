// ============================================================
// Fichier : frontend/src/components/charts/DashboardStatsCards.tsx
// Étape   : Vague P2 – KPIs pilote dashboard admin
// Rôle    : 4 cartes KPI vs seuils PILOT.md §6 (vert / rouge)
// ============================================================

import clsx from 'clsx';
import { CheckCircle2, ClipboardList, Store, Users } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import { useDashboardStats } from '@/api/useAdmin';
import type { DashboardStatsDto } from '@/types/alert';
import { formatPercent } from '@/lib/format';
import {
  PILOT_KPI_THRESHOLDS,
  meetsPilotThreshold,
  type PilotKpiKey,
} from '@/utils/pilotKpis';
import { ChartSkeleton } from './ChartSkeleton';
import { Button } from '@/components/ui/Button';
import { EmptyState } from '@/components/ui/EmptyState';

interface PilotStatCardConfig {
  key: PilotKpiKey;
  labelKey: string;
  icon: typeof ClipboardList;
  threshold: number;
  format?: (v: number) => string;
  formatThreshold?: (t: number) => string;
}

const PILOT_CARDS: PilotStatCardConfig[] = [
  {
    key: 'totalEntriesToday',
    labelKey: 'charts.stat_entries_today',
    icon: ClipboardList,
    threshold: PILOT_KPI_THRESHOLDS.entriesPerDay,
  },
  {
    key: 'approvalRate',
    labelKey: 'charts.stat_approval_rate',
    icon: CheckCircle2,
    threshold: PILOT_KPI_THRESHOLDS.validationRatePct,
    format: (v) => formatPercent(v),
    formatThreshold: (t) => formatPercent(t),
  },
  {
    key: 'activeMarketsToday',
    labelKey: 'charts.stat_active_markets',
    icon: Store,
    threshold: PILOT_KPI_THRESHOLDS.activeMarkets,
  },
  {
    key: 'weeklyActiveUsers',
    labelKey: 'charts.stat_wau',
    icon: Users,
    threshold: PILOT_KPI_THRESHOLDS.weeklyActiveUsers,
  },
];

function readPilotValue(data: DashboardStatsDto, key: PilotKpiKey): number {
  const raw = data[key];
  if (typeof raw === 'number' && Number.isFinite(raw)) {
    return raw;
  }
  return 0;
}

export function DashboardStatsCards() {
  const { t } = useTranslation();
  const { data, isLoading, isError, refetch } = useDashboardStats();

  if (isLoading) {
    return (
      <section
        className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4"
        aria-busy="true"
        aria-label={t('charts.pilot_kpis_label')}
      >
        {PILOT_CARDS.map((c) => (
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
    <section
      className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4"
      aria-label={t('charts.pilot_kpis_label')}
    >
      {PILOT_CARDS.map(({ key, labelKey, icon: Icon, threshold, format, formatThreshold }) => {
        const value = readPilotValue(data, key);
        const ok = meetsPilotThreshold(value, threshold);
        const thresholdLabel = formatThreshold
          ? formatThreshold(threshold)
          : String(threshold);
        return (
          <article
            key={key}
            className={clsx(
              'min-h-[112px] rounded-xl border border-l-4 p-4 shadow-sm',
              ok
                ? 'border-slate-200 border-l-green-600 bg-green-50'
                : 'border-slate-200 border-l-red-500 bg-red-50',
            )}
            data-pilot-met={ok ? 'true' : 'false'}
          >
            <div className="flex items-start justify-between gap-2">
              <p className="text-sm font-medium text-slate-600">{t(labelKey)}</p>
              <Icon
                className={clsx('h-5 w-5 shrink-0', ok ? 'text-green-700' : 'text-red-600')}
                aria-hidden
              />
            </div>
            <p className="mt-2 text-3xl font-bold text-slate-900">
              {format ? format(value) : value}
            </p>
            <p
              className={clsx(
                'mt-1 text-xs font-medium',
                ok ? 'text-green-800' : 'text-red-700',
              )}
            >
              {ok
                ? t('charts.pilot_threshold_met', { threshold: thresholdLabel })
                : t('charts.pilot_threshold_missed', { threshold: thresholdLabel })}
            </p>
          </article>
        );
      })}
    </section>
  );
}
