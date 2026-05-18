import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import {
  Area,
  CartesianGrid,
  ComposedChart,
  Legend,
  Line,
  ReferenceArea,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import type { PriceHistoryPointDto } from '@/types/price';
import { formatPrice, localeForLanguage } from '@/lib/format';
import { useUiStore } from '@/store/uiStore';
import { CHART_COLORS } from './chartConstants';
import { ChartShell } from './ChartShell';
import { findGapRanges, formatAxisDate } from './chartUtils';

interface PriceHistoryChartProps {
  points: PriceHistoryPointDto[];
  unit?: string;
  days?: number;
  isLoading?: boolean;
  isError?: boolean;
  onRetry?: () => void;
  height?: number;
}

interface ChartRow extends PriceHistoryPointDto {
  label: string;
}

function HistoryTooltip({
  active,
  payload,
  unit,
}: {
  active?: boolean;
  payload?: { payload: ChartRow }[];
  unit?: string;
}) {
  const { t } = useTranslation();
  if (!active || !payload?.[0]?.payload) return null;
  const row = payload[0].payload;
  return (
    <div className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm shadow-lg">
      <p className="font-semibold text-slate-800">{row.label}</p>
      <p>
        {t('charts.tooltip_avg')}: {formatPrice(row.avgPrice)}
        {unit ? ` / ${unit}` : ''}
      </p>
      <p>
        {t('charts.tooltip_min')}: {formatPrice(row.minPrice)} · {t('charts.tooltip_max')}:{' '}
        {formatPrice(row.maxPrice)}
      </p>
      <p className="text-slate-500">
        {t('charts.tooltip_entries', { count: row.entryCount })}
      </p>
    </div>
  );
}

export function PriceHistoryChart({
  points,
  unit,
  days = 30,
  isLoading,
  isError,
  onRetry,
  height = 288,
}: PriceHistoryChartProps) {
  const { t } = useTranslation();
  const language = useUiStore((s) => s.language);
  const locale = localeForLanguage(language);

  const chartData = useMemo<ChartRow[]>(
    () =>
      [...points]
        .sort((a, b) => a.date.localeCompare(b.date))
        .map((p) => ({
          ...p,
          label: formatAxisDate(p.date, days, locale),
        })),
    [points, days, locale],
  );

  const gaps = useMemo(() => findGapRanges(points), [points]);

  return (
    <ChartShell
      isLoading={isLoading}
      isError={isError}
      onRetry={onRetry}
      pointCount={chartData.length}
      height={height}
    >
      <ResponsiveContainer width="100%" height={height}>
        <ComposedChart data={chartData} margin={{ top: 8, right: 12, left: 4, bottom: 0 }}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis dataKey="label" tick={{ fontSize: 11 }} interval="preserveStartEnd" />
          <YAxis
            tick={{ fontSize: 11 }}
            tickFormatter={(v: number) => formatPrice(v, locale)}
            width={72}
            label={
              unit
                ? { value: unit, angle: -90, position: 'insideLeft', style: { fontSize: 11 } }
                : undefined
            }
          />
          {gaps.map((gap) => (
            <ReferenceArea
              key={`${gap.start}-${gap.end}`}
              x1={formatAxisDate(gap.start, days, locale)}
              x2={formatAxisDate(gap.end, days, locale)}
              fill={CHART_COLORS.gap}
              strokeOpacity={0}
            />
          ))}
          <Tooltip content={<HistoryTooltip unit={unit} />} />
          <Legend
            formatter={(value: string) => {
              const key =
                value === 'avg'
                  ? 'charts.legend_avg'
                  : value === 'max'
                    ? 'charts.legend_max'
                    : 'charts.legend_band';
              return <span className="text-xs text-slate-600">{t(key)}</span>;
            }}
          />
          <Area
            type="monotone"
            dataKey="maxPrice"
            name="max"
            stroke="none"
            fill={CHART_COLORS.band}
            legendType="rect"
          />
          <Area
            type="monotone"
            dataKey="minPrice"
            name="band"
            stroke="none"
            fill="#ffffff"
            legendType="none"
          />
          <Line
            type="monotone"
            dataKey="avgPrice"
            name="avg"
            stroke={CHART_COLORS.primary}
            strokeWidth={2.5}
            dot={chartData.length <= 14 ? { r: 3 } : false}
            activeDot={{ r: 5 }}
            legendType="line"
          />
        </ComposedChart>
      </ResponsiveContainer>
    </ChartShell>
  );
}
