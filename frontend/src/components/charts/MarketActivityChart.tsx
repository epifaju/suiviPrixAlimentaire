import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { useDashboardStats } from '@/api/useAdmin';
import { CHART_COLORS } from './chartConstants';
import { ChartShell } from './ChartShell';

interface MarketActivityChartProps {
  height?: number;
}

export function MarketActivityChart({ height = 280 }: MarketActivityChartProps) {
  const { t } = useTranslation();
  const { data, isLoading, isError, refetch } = useDashboardStats();

  const chartData = useMemo(
    () =>
      (data?.topMarketsByActivity ?? [])
        .slice(0, 10)
        .map((m) => ({
          name: m.name,
          count: m.entryCount,
        })),
    [data?.topMarketsByActivity],
  );

  return (
    <ChartShell
      isLoading={isLoading}
      isError={isError}
      onRetry={() => void refetch()}
      pointCount={chartData.length}
      height={height}
    >
      <p className="mb-2 text-xs text-slate-500">{t('charts.market_activity_subtitle')}</p>
      <ResponsiveContainer width="100%" height={height}>
        <BarChart data={chartData} margin={{ top: 4, right: 8, left: 0, bottom: 48 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis dataKey="name" tick={{ fontSize: 10 }} angle={-32} textAnchor="end" interval={0} height={56} />
          <YAxis allowDecimals={false} tick={{ fontSize: 11 }} />
          <Tooltip
            formatter={(value: number) => [value, t('charts.validated_entries')]}
            labelFormatter={(label) => label}
          />
          <Bar dataKey="count" fill={CHART_COLORS.primary} radius={[4, 4, 0, 0]} />
        </BarChart>
      </ResponsiveContainer>
    </ChartShell>
  );
}
