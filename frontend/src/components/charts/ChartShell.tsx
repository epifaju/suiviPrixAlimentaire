import type { ReactNode } from 'react';
import { useTranslation } from 'react-i18next';
import { Button } from '@/components/ui/Button';
import { EmptyState } from '@/components/ui/EmptyState';
import { ChartSkeleton } from './ChartSkeleton';
import { MIN_CHART_POINTS } from './chartConstants';

interface ChartShellProps {
  isLoading?: boolean;
  isError?: boolean;
  onRetry?: () => void;
  pointCount?: number;
  minPoints?: number;
  height?: number;
  children: ReactNode;
}

export function ChartShell({
  isLoading,
  isError,
  onRetry,
  pointCount = 0,
  minPoints = MIN_CHART_POINTS,
  height = 288,
  children,
}: ChartShellProps) {
  const { t } = useTranslation();

  if (isLoading) {
    return <ChartSkeleton height={height} />;
  }

  if (isError) {
    return (
      <EmptyState
        title={t('charts.error_title')}
        description={t('charts.error_description')}
        action={
          onRetry ? (
            <Button variant="secondary" onClick={onRetry}>
              {t('common.retry')}
            </Button>
          ) : undefined
        }
      />
    );
  }

  if (pointCount === 0) {
    return (
      <EmptyState
        title={t('prices.no_prices_title')}
        description={t('prices.no_prices_description')}
        action={
          onRetry ? (
            <Button variant="secondary" onClick={onRetry}>
              {t('common.retry')}
            </Button>
          ) : undefined
        }
      />
    );
  }

  if (pointCount < minPoints) {
    return (
      <EmptyState
        title={t('charts.insufficient_title')}
        description={t('charts.insufficient_description')}
      />
    );
  }

  return <>{children}</>;
}
