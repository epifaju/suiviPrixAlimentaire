import { usePriceComparison, usePriceHistory } from '@/api/usePrices';
import { Card } from '@/components/ui/Card';
import { PriceIndicator } from '@/components/ui/PriceIndicator';
import { Spinner } from '@/components/ui/Spinner';
import { useSelectedCity } from '@/hooks/useSelectedCity';

interface TrendCardProps {
  productId: number;
  productName: string;
  unit: string;
}

export function TrendCard({ productId, productName, unit }: TrendCardProps) {
  const { cityId, isReady } = useSelectedCity();
  const { data: comparison, isLoading: loadingCompare } = usePriceComparison(
    productId,
    cityId,
    undefined,
    undefined,
    { enabled: isReady },
  );
  const marketId = comparison?.cheapestMarket?.marketId;
  const { data: history, isLoading: loadingHistory } = usePriceHistory(productId, marketId, 7);

  return (
    <Card header={productName}>
      {loadingCompare || loadingHistory ? (
        <Spinner size="sm" />
      ) : history ? (
        <PriceIndicator
          price={history.avgPrice}
          trend={history.trend}
          variationPct={history.variationPct}
          unit={unit}
        />
      ) : (
        <PriceIndicator price={comparison?.markets[0]?.avgPrice ?? 0} unit={unit} />
      )}
    </Card>
  );
}
