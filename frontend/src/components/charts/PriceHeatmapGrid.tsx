import { useMemo } from 'react';
import { useTranslation } from 'react-i18next';
import { formatPrice } from '@/lib/format';
import { localizedProductName } from '@/lib/productLabels';
import type { PriceHeatmapCellDto } from '@/types/phase2';

interface PriceHeatmapGridProps {
  cells: PriceHeatmapCellDto[];
}

function heatColor(intensity: number): string {
  const hue = 120 - intensity * 120;
  return `hsl(${hue}, 65%, 45%)`;
}

export function PriceHeatmapGrid({ cells }: PriceHeatmapGridProps) {
  const { t, i18n } = useTranslation('phase2');

  const { products, markets, matrix } = useMemo(() => {
    const productMap = new Map<number, string>();
    const marketMap = new Map<number, string>();
    const lookup = new Map<string, PriceHeatmapCellDto>();

    for (const cell of cells) {
      productMap.set(
        cell.productId,
        localizedProductName(cell.productName, cell.namePt, i18n.language),
      );
      marketMap.set(cell.marketId, cell.marketName);
      lookup.set(`${cell.productId}-${cell.marketId}`, cell);
    }

    const products = [...productMap.entries()].sort((a, b) => a[1].localeCompare(b[1]));
    const markets = [...marketMap.entries()].sort((a, b) => a[1].localeCompare(b[1]));

    const matrix = products.map(([productId]) =>
      markets.map(([marketId]) => lookup.get(`${productId}-${marketId}`) ?? null),
    );

    return { products, markets, matrix };
  }, [cells, i18n.language]);

  if (!cells.length) {
    return <p className="text-sm text-slate-500">{t('insights.heatmap_empty')}</p>;
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full min-w-[480px] border-collapse text-xs">
        <thead>
          <tr>
            <th className="sticky left-0 bg-white p-2 text-left font-medium text-slate-600">
              {t('insights.heatmap_product')}
            </th>
            {markets.map(([id, name]) => (
              <th key={id} className="max-w-[88px] p-2 text-center font-medium text-slate-600">
                <span className="line-clamp-2">{name}</span>
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {products.map(([productId, productName], rowIdx) => (
            <tr key={productId}>
              <td className="sticky left-0 bg-white p-2 font-medium text-slate-800">{productName}</td>
              {matrix[rowIdx]!.map((cell, colIdx) => {
                const marketId = markets[colIdx]![0];
                if (!cell) {
                  return (
                    <td key={marketId} className="p-1 text-center text-slate-300">
                      —
                    </td>
                  );
                }
                return (
                  <td key={marketId} className="p-1">
                    <div
                      className="rounded px-1 py-2 text-center font-semibold text-white"
                      style={{ backgroundColor: heatColor(cell.intensity) }}
                      title={formatPrice(cell.avgPrice)}
                    >
                      {formatPrice(cell.avgPrice)}
                    </div>
                  </td>
                );
              })}
            </tr>
          ))}
        </tbody>
      </table>
      <p className="mt-2 flex items-center justify-end gap-2 text-xs text-slate-500">
        <span>{t('insights.heatmap_cheap')}</span>
        <span
          className="inline-block h-3 w-16 rounded"
          style={{
            background: 'linear-gradient(to right, hsl(120, 65%, 45%), hsl(0, 65%, 45%))',
          }}
        />
        <span>{t('insights.heatmap_expensive')}</span>
      </p>
    </div>
  );
}
