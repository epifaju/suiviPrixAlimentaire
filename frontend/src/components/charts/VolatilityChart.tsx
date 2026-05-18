import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { useVolatility } from '@/api/useAdmin';
import { formatPercent, formatPrice } from '@/lib/format';
import { ChartShell } from './ChartShell';
import { interpolateColor } from './chartUtils';

interface VolatilityChartProps {
  height?: number;
}

export function VolatilityChart({ height = 300 }: VolatilityChartProps) {
  const { t } = useTranslation();
  const { data, isLoading, isError, refetch } = useVolatility(0, 10);

  const chartData = useMemo(() => {
    const items = data?.content ?? [];
    const maxIndex = Math.max(items.length - 1, 1);
    return items.map((p, index) => ({
      name: p.productName,
      volatilityPct: Number(p.volatilityPct),
      avgPrice: p.avgPrice,
      color: interpolateColor(index / maxIndex),
    }));
  }, [data?.content]);

  return (
    <ChartShell
      isLoading={isLoading}
      isError={isError}
      onRetry={() => void refetch()}
      pointCount={chartData.length}
      height={height}
    >
      <p className="mb-2 text-xs text-slate-500">{t('charts.volatility_subtitle')}</p>
      <ResponsiveContainer width="100%" height={height}>
        <BarChart
          data={chartData}
          layout="vertical"
          margin={{ top: 4, right: 16, left: 8, bottom: 4 }}
        >
          <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#e2e8f0" />
          <XAxis
            type="number"
            tickFormatter={(v) => formatPercent(v)}
            tick={{ fontSize: 11 }}
          />
          <YAxis type="category" dataKey="name" width={120} tick={{ fontSize: 10 }} />
          <Tooltip
            formatter={(value: number, _name, item) => {
              const row = item?.payload as (typeof chartData)[0];
              return [
                `${formatPercent(value)} · ${formatPrice(row.avgPrice)}`,
                t('charts.volatility_label'),
              ];
            }}
          />
          <Bar dataKey="volatilityPct" radius={[0, 4, 4, 0]} barSize={16}>
            {chartData.map((row) => (
              <Cell key={row.name} fill={row.color} />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </ChartShell>
  );
}
