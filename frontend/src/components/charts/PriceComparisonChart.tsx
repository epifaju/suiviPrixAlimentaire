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
import type { MarketPriceDto } from '@/types/price';
import { formatPrice, localeForLanguage } from '@/lib/format';
import { useUiStore } from '@/store/uiStore';
import { Badge } from '@/components/ui/Badge';
import { ChartShell } from './ChartShell';
import { interpolateColor, sortMarketsByAvgPrice } from './chartUtils';

interface PriceComparisonChartProps {
  markets: MarketPriceDto[];
  isLoading?: boolean;
  isError?: boolean;
  onRetry?: () => void;
  height?: number;
}

interface ComparisonRow {
  marketId: number;
  marketName: string;
  avgPrice: number;
  minPrice: number;
  maxPrice: number;
  range: number;
  entryCount: number;
  confidenceScore: number;
  color: string;
}

function ComparisonTooltip({
  active,
  payload,
}: {
  active?: boolean;
  payload?: { payload: ComparisonRow }[];
}) {
  const { t } = useTranslation();
  if (!active || !payload?.[0]?.payload) return null;
  const row = payload[0].payload;
  return (
    <div className="rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm shadow-lg">
      <p className="font-semibold">{row.marketName}</p>
      <p>
        {t('charts.tooltip_avg')}: {formatPrice(row.avgPrice)}
      </p>
      <p>
        {t('charts.tooltip_range')}: {formatPrice(row.minPrice)} – {formatPrice(row.maxPrice)}
      </p>
      <p>
        {t('charts.tooltip_entries', { count: row.entryCount })} · {t('prices.confidence_score')}:{' '}
        {row.confidenceScore.toFixed(0)}%
      </p>
    </div>
  );
}

export function PriceComparisonChart({
  markets,
  isLoading,
  isError,
  onRetry,
  height = 320,
}: PriceComparisonChartProps) {
  const { t } = useTranslation();
  const language = useUiStore((s) => s.language);
  const locale = localeForLanguage(language);

  const chartData = useMemo(() => {
    const sorted = sortMarketsByAvgPrice(markets);
    const maxIndex = Math.max(sorted.length - 1, 1);
    return sorted.map((m, index) => ({
      marketId: m.marketId,
      marketName: m.marketName,
      avgPrice: m.avgPrice,
      minPrice: m.minPrice,
      maxPrice: m.maxPrice,
      range: Math.max(0, m.maxPrice - m.minPrice),
      entryCount: m.entryCount,
      confidenceScore: m.confidenceScore,
      color: interpolateColor(index / maxIndex),
    }));
  }, [markets]);

  return (
    <ChartShell
      isLoading={isLoading}
      isError={isError}
      onRetry={onRetry}
      pointCount={chartData.length}
      minPoints={1}
      height={height}
    >
      <ResponsiveContainer width="100%" height={height}>
        <BarChart
          data={chartData}
          layout="vertical"
          margin={{ top: 8, right: 16, left: 8, bottom: 8 }}
          barCategoryGap="20%"
        >
          <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#e2e8f0" />
          <XAxis type="number" tickFormatter={(v) => formatPrice(v, locale)} tick={{ fontSize: 11 }} />
          <YAxis
            type="category"
            dataKey="marketName"
            width={130}
            tick={({ x, y, payload }) => {
              const isCheapest = chartData[0]?.marketName === payload.value;
              return (
                <g transform={`translate(${x},${y})`}>
                  <text x={-4} y={0} dy={4} textAnchor="end" fontSize={11} fill="#334155">
                    {payload.value}
                  </text>
                  {isCheapest && (
                    <foreignObject x={-128} y={-10} width={120} height={20}>
                      <Badge variant="success">{t('common.best_price_badge')}</Badge>
                    </foreignObject>
                  )}
                </g>
              );
            }}
          />
          <Tooltip content={<ComparisonTooltip />} />
          <Bar dataKey="range" barSize={6} radius={[0, 4, 4, 0]} fill="#cbd5e1" legendType="none" />
          <Bar dataKey="avgPrice" barSize={18} radius={[0, 4, 4, 0]}>
            {chartData.map((row) => (
              <Cell key={row.marketId} fill={row.color} />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>
    </ChartShell>
  );
}
