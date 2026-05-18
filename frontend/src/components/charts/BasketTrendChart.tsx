import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { BasketItem } from '@/types/basket';
import { formatPrice, localeForLanguage } from '@/lib/format';
import { useUiStore } from '@/store/uiStore';
import { CHART_COLORS } from './chartConstants';
import { ChartShell } from './ChartShell';
import { formatAxisDate } from './chartUtils';
import { useBasketTrendData } from './hooks/useBasketTrendData';

interface BasketTrendChartProps {
  items: BasketItem[];
  marketId?: number;
  marketName?: string;
  days?: number;
  height?: number;
}

export function BasketTrendChart({
  items,
  marketId,
  marketName,
  days = 30,
  height = 260,
}: BasketTrendChartProps) {
  const { t } = useTranslation();
  const language = useUiStore((s) => s.language);
  const locale = localeForLanguage(language);
  const { points, isLoading, isError, refetch } = useBasketTrendData(items, marketId, days);

  const chartData = useMemo(
    () =>
      points.map((p) => ({
        ...p,
        label: formatAxisDate(p.date, days, locale),
      })),
    [points, days, locale],
  );

  if (!marketId) {
    return (
      <ChartShell pointCount={0} height={height}>
        <p className="text-center text-sm text-slate-500">{t('charts.basket_select_market')}</p>
      </ChartShell>
    );
  }

  return (
    <ChartShell
      isLoading={isLoading}
      isError={isError}
      onRetry={refetch}
      pointCount={chartData.length}
      height={height}
    >
      {marketName && (
        <p className="mb-2 text-sm font-medium text-slate-700">
          {t('charts.basket_trend_title', { market: marketName })}
        </p>
      )}
      <ResponsiveContainer width="100%" height={height}>
        <LineChart data={chartData} margin={{ top: 8, right: 12, left: 4, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis dataKey="label" tick={{ fontSize: 11 }} />
          <YAxis tickFormatter={(v) => formatPrice(v, locale)} width={72} tick={{ fontSize: 11 }} />
          <Tooltip formatter={(v: number) => formatPrice(v, locale)} labelFormatter={(_, payload) => payload?.[0]?.payload?.date ?? ''} />
          <Line
            type="monotone"
            dataKey="totalCost"
            stroke={CHART_COLORS.secondary}
            strokeWidth={2.5}
            dot={chartData.length <= 20}
          />
        </LineChart>
      </ResponsiveContainer>
    </ChartShell>
  );
}
