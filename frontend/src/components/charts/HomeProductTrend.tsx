import { usePriceComparison, usePriceHistory } from '@/api/usePrices';
import { Card } from '@/components/ui/Card';
import { useSelectedCity } from '@/hooks/useSelectedCity';
import { ChartSkeleton } from './ChartSkeleton';
import { TrendIndicator } from './TrendIndicator';

interface HomeProductTrendProps {
  productId: number;
  productName: string;
}

export function HomeProductTrend({ productId, productName }: HomeProductTrendProps) {
  const { cityId, isReady } = useSelectedCity();
  const { data: comparison, isLoading: loadingCompare } = usePriceComparison(
    productId,
    cityId,
    undefined,
    undefined,
    { enabled: isReady },
  );
  const marketId = comparison?.cheapestMarket?.marketId;
  const {
    data: history,
    isLoading: loadingHistory,
    isError,
    refetch,
  } = usePriceHistory(productId, marketId, 7);

  const loading = loadingCompare || loadingHistory;

  return (
    <Card header={productName}>
      {loading ? (
        <ChartSkeleton height={40} className="rounded-lg" />
      ) : isError ? (
        <button type="button" className="text-sm text-secondary underline" onClick={() => void refetch()}>
          ↻
        </button>
      ) : (
        <TrendIndicator
          trend={history?.trend ?? 'STABLE'}
          variationPct={history?.variationPct}
          size="md"
        />
      )}
    </Card>
  );
}
