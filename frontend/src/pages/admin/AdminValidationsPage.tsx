import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { usePendingValidations } from '@/api/useAdmin';
import { Badge } from '@/components/ui/Badge';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Pagination } from '@/components/ui/Pagination';
import { Spinner } from '@/components/ui/Spinner';
import { formatPrice } from '@/lib/format';

export function AdminValidationsPage() {
  const { t } = useTranslation();
  const [page, setPage] = useState(0);
  const { data, isLoading } = usePendingValidations(page, 10);

  if (isLoading) return <Spinner className="mx-auto" />;

  return (
    <>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t('auth.validator_title')}</h1>
      {!data?.content.length ? (
        <EmptyState title={t('prices.validation_queue_title')} description={t('common.empty')} />
      ) : (
        <>
          <ul className="grid gap-4">
            {data.content.map((entry) => (
              <li key={entry.id}>
                <Card
                  header={`${entry.product.name} · ${entry.market.name}`}
                  footer={entry.priceDate}
                >
                  <p className="text-xl font-bold">{formatPrice(entry.price)} / {entry.unit}</p>
                  <Badge variant="warning">{entry.status}</Badge>
                  <p className="mt-2 text-sm text-slate-600">
                    {entry.collector.fullName} — {entry.comment}
                  </p>
                </Card>
              </li>
            ))}
          </ul>
          <Pagination
            page={page}
            totalPages={data.totalPages}
            total={data.total}
            onPageChange={setPage}
          />
        </>
      )}
    </>
  );
}
