import { Fragment } from 'react';
import { useTranslation } from 'react-i18next';
import clsx from 'clsx';
import { ChartShell } from './ChartShell';
import { CHART_COLORS } from './chartConstants';
import { heatmapIntensity } from './chartUtils';
import { useCollectionHeatmapData, useHeatmapGrid } from './hooks/useCollectionHeatmapData';

const DAY_KEYS = ['mon', 'tue', 'wed', 'thu', 'fri', 'sat', 'sun'] as const;

interface CollectionHeatmapProps {
  height?: number;
}

export function CollectionHeatmap({ height = 220 }: CollectionHeatmapProps) {
  const { t } = useTranslation();
  const { data, isLoading, isError, refetch } = useCollectionHeatmapData();
  const { grid, max } = useHeatmapGrid(data);
  const pointCount = data?.reduce((s, c) => s + c.count, 0) ?? 0;

  return (
    <ChartShell
      isLoading={isLoading}
      isError={isError}
      onRetry={() => void refetch()}
      pointCount={pointCount >= 3 ? pointCount : 0}
      height={height}
    >
      <p className="mb-3 text-xs text-slate-500">{t('charts.heatmap_subtitle')}</p>
      <div className="overflow-x-auto" style={{ minHeight: height - 24 }}>
        <div
          className="inline-grid gap-0.5"
          style={{ gridTemplateColumns: '48px repeat(24, minmax(14px, 1fr))' }}
        >
          <span />
          {Array.from({ length: 24 }, (_, hour) => (
            <span key={`h-${hour}`} className="text-center text-[10px] text-slate-400">
              {hour % 6 === 0 ? `${hour}h` : ''}
            </span>
          ))}
          {grid.map((row, dayIndex) => (
            <Fragment key={dayIndex}>
              <span className="pr-1 text-right text-xs text-slate-600">
                {t(`charts.day_${DAY_KEYS[dayIndex]}`)}
              </span>
              {row.map((count, hour) => {
                const intensity = heatmapIntensity(count, max);
                return (
                  <span
                    key={`${dayIndex}-${hour}`}
                    title={t('charts.heatmap_cell', {
                      count,
                      day: t(`charts.day_${DAY_KEYS[dayIndex]}`),
                      hour,
                    })}
                    className={clsx(
                      'min-h-[18px] min-w-[14px] rounded-sm border border-white',
                      count === 0 && 'bg-slate-100',
                    )}
                    style={
                      count > 0
                        ? {
                            backgroundColor: `color-mix(in srgb, ${CHART_COLORS.primary} ${Math.round(intensity * 85)}%, white)`,
                          }
                        : undefined
                    }
                  />
                );
              })}
            </Fragment>
          ))}
        </div>
      </div>
      <div className="mt-2 flex items-center justify-end gap-2 text-xs text-slate-500">
        <span>{t('charts.heatmap_low')}</span>
        <span className="h-3 w-16 rounded-sm bg-gradient-to-r from-slate-100 to-primary" />
        <span>{t('charts.heatmap_high')}</span>
      </div>
    </ChartShell>
  );
}
