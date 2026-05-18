import { usePriceHistory } from '@/api/usePrices';
import { ChartSkeleton } from './ChartSkeleton';
import { TrendIndicator } from './TrendIndicator';

interface MarketTrendInlineProps {
  productId: number;
  marketId: number;
}

export function MarketTrendInline({ productId, marketId }: MarketTrendInlineProps) {
  const { data, isLoading, isError, refetch } = usePriceHistory(productId, marketId, 7);

  if (isLoading) return <ChartSkeleton height={28} className="rounded-md" />;
  if (isError) {
    return (
      <button type="button" className="text-xs text-secondary underline" onClick={() => void refetch()}>
        ↻
      </button>
    );
  }

  return (
    <TrendIndicator trend={data?.trend} variationPct={data?.variationPct} size="sm" />
  );
}
