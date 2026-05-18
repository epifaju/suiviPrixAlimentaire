import { useTranslation } from 'react-i18next';
import { Card } from '@/components/ui/Card';
import { formatPrice } from '@/lib/format';
import type { MarketBasketDto } from '@/types/price';

interface BasketCompareResultsProps {
  markets: MarketBasketDto[];
  missing: string[];
}

export function BasketCompareResults({ markets, missing }: BasketCompareResultsProps) {
  const { t } = useTranslation();

  return (
    <section>
      <h2 className="mb-4 text-xl font-semibold">{t('basket.compare_results_title')}</h2>
      {missing.length > 0 && (
        <p className="mb-4 rounded-lg bg-amber-50 px-4 py-2 text-sm text-amber-900">
          {t('basket.no_comparison_description')}: {missing.join(', ')}
        </p>
      )}
      <ul className="grid gap-4 lg:grid-cols-2">
        {markets.map((row, index) => (
          <li key={row.market.id}>
            <Card
              header={
                <span className="flex items-center justify-between">
                  {row.market.name}
                  {index === 0 && (
                    <span className="text-sm font-normal text-green-700">
                      {t('basket.cheapest_market')}
                    </span>
                  )}
                </span>
              }
              footer={`${t('basket.estimated_total')}: ${formatPrice(row.totalCost)} · ${row.missingCount} ${t('step9.missing_short')}`}
            >
              <ul className="space-y-1 text-sm md:hidden">
                {row.items.map((line) => (
                  <li key={line.productId} className="flex justify-between gap-2">
                    <span>{line.productName}</span>
                    <span>{line.available ? formatPrice(line.lineTotal ?? 0) : '—'}</span>
                  </li>
                ))}
              </ul>
              <div className="hidden overflow-x-auto md:block">
                <table className="w-full text-sm">
                  <thead>
                    <tr className="border-b text-left">
                      <th className="py-2">{t('prices.product_detail')}</th>
                      <th className="py-2 text-right">{t('prices.average_price')}</th>
                    </tr>
                  </thead>
                  <tbody>
                    {row.items.map((line) => (
                      <tr key={line.productId} className="border-b">
                        <td className="py-2">{line.productName}</td>
                        <td className="py-2 text-right">
                          {line.available ? formatPrice(line.lineTotal ?? 0) : '—'}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card>
          </li>
        ))}
      </ul>
    </section>
  );
}
