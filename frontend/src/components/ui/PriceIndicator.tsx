import clsx from 'clsx';
import { ArrowDown, ArrowRight, ArrowUp } from 'lucide-react';
import type { PriceTrend } from '@/types/common';
import { formatPercent, formatPrice } from '@/lib/format';

interface PriceIndicatorProps {
  price: number;
  trend?: PriceTrend;
  variationPct?: number;
  unit?: string;
  className?: string;
}

export function PriceIndicator({ price, trend = 'STABLE', variationPct, unit, className }: PriceIndicatorProps) {
  const Icon = trend === 'HAUSSE' ? ArrowUp : trend === 'BAISSE' ? ArrowDown : ArrowRight;
  const color =
    trend === 'HAUSSE' ? 'text-red-600' : trend === 'BAISSE' ? 'text-green-600' : 'text-slate-500';

  return (
    <span className={clsx('inline-flex items-center gap-1 font-semibold', className)}>
      <Icon className={clsx('h-4 w-4', color)} />
      <span>{formatPrice(price)}</span>
      {unit && <span className="text-sm font-normal text-slate-500">/ {unit}</span>}
      {variationPct != null && (
        <span className={clsx('text-sm', color)}>({formatPercent(variationPct)})</span>
      )}
    </span>
  );
}
