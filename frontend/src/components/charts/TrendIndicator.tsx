import clsx from 'clsx';
import { ArrowDown, ArrowRight, ArrowUp } from 'lucide-react';
import { useTranslation } from 'react-i18next';
import type { PriceTrend } from '@/types/common';
import { formatPercent } from '@/lib/format';

type TrendSize = 'sm' | 'md' | 'lg';

interface TrendIndicatorProps {
  trend?: PriceTrend;
  variationPct?: number | null;
  size?: TrendSize;
  showLabel?: boolean;
  className?: string;
}

const sizeClasses: Record<TrendSize, { icon: string; text: string; pct: string }> = {
  sm: { icon: 'h-3.5 w-3.5', text: 'text-xs', pct: 'text-xs' },
  md: { icon: 'h-4 w-4', text: 'text-sm', pct: 'text-sm' },
  lg: { icon: 'h-5 w-5', text: 'text-base', pct: 'text-base' },
};

export function TrendIndicator({
  trend = 'STABLE',
  variationPct,
  size = 'md',
  showLabel = true,
  className,
}: TrendIndicatorProps) {
  const { t } = useTranslation();
  const Icon = trend === 'HAUSSE' ? ArrowUp : trend === 'BAISSE' ? ArrowDown : ArrowRight;
  const color =
    trend === 'HAUSSE'
      ? 'text-red-600'
      : trend === 'BAISSE'
        ? 'text-green-600'
        : 'text-slate-500';
  const sizes = sizeClasses[size];
  const pct = variationPct != null ? Number(variationPct) : null;

  return (
    <span className={clsx('inline-flex flex-wrap items-center gap-1.5', className)}>
      <Icon className={clsx(sizes.icon, color)} aria-hidden />
      {pct != null && (
        <span className={clsx('font-semibold', sizes.pct, color)}>{formatPercent(pct)}</span>
      )}
      {showLabel && (
        <span className={clsx('text-slate-500', sizes.text)}>{t('charts.vs_7_days')}</span>
      )}
    </span>
  );
}
