// ============================================================
// Fichier : frontend/src/pages/admin/StockShortagesAdminPage.tsx
// Étape : P0/P1 – Modération ruptures (PageResponse)
// Rôle : Liste paginée + confirm / dismiss (VALIDATOR+)
// ============================================================

import { useState } from 'react';
import axios from 'axios';
import { useTranslation } from 'react-i18next';
import {
  useAdminStockShortages,
  useConfirmStockShortage,
  useDismissStockShortage,
} from '@/api/useStockShortagesAdmin';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Pagination } from '@/components/ui/Pagination';
import { Spinner } from '@/components/ui/Spinner';
import { useToast } from '@/components/ui/Toast';
import { formatDate, localeForLanguage } from '@/lib/format';
import type { ShortageStatus, StockShortageResponse } from '@/types/phase2';
import clsx from 'clsx';

const STATUS_FILTERS: ShortageStatus[] = ['REPORTED', 'CONFIRMED', 'DISMISSED'];
const PAGE_SIZE = 20;

export function StockShortagesAdminPage() {
  const { t, i18n } = useTranslation('phase2');
  const toast = useToast();
  const [status, setStatus] = useState<ShortageStatus>('REPORTED');
  const [page, setPage] = useState(0);

  const list = useAdminStockShortages(status, page, PAGE_SIZE);
  const confirmMut = useConfirmStockShortage();
  const dismissMut = useDismissStockShortage();

  const locale = localeForLanguage(i18n.language);
  const busyId =
    confirmMut.isPending && confirmMut.variables != null
      ? confirmMut.variables
      : dismissMut.isPending && dismissMut.variables != null
        ? dismissMut.variables
        : null;

  const handleConfirm = (id: number) => {
    confirmMut.mutate(id, {
      onSuccess: () => toast.show('success', t('shortage.confirm_success')),
      onError: (err) => {
        if (axios.isAxiosError(err) && err.response?.status === 422) {
          toast.show('error', t('shortage.already_reviewed'));
          return;
        }
        toast.show('error', t('shortage.action_error'));
      },
    });
  };

  const handleDismiss = (id: number) => {
    dismissMut.mutate(id, {
      onSuccess: () => toast.show('success', t('shortage.dismiss_success')),
      onError: (err) => {
        if (axios.isAxiosError(err) && err.response?.status === 422) {
          toast.show('error', t('shortage.already_reviewed'));
          return;
        }
        toast.show('error', t('shortage.action_error'));
      },
    });
  };

  if (list.isLoading) {
    return <Spinner className="mx-auto" />;
  }

  if (list.isError) {
    return (
      <EmptyState
        title={t('shortage.admin_title')}
        description={t('shortage.load_error')}
        actionLabel={t('shortage.retry')}
        onAction={() => void list.refetch()}
      />
    );
  }

  const items = list.data?.content ?? [];
  const total = list.data?.total ?? 0;
  const totalPages = list.data?.totalPages ?? 0;

  return (
    <>
      <h1 className="mb-2 text-2xl font-bold text-primary">{t('shortage.admin_title')}</h1>
      <p className="mb-6 text-sm text-slate-600">{t('shortage.admin_subtitle')}</p>

      <div className="mb-4 flex flex-wrap gap-2">
        {STATUS_FILTERS.map((value) => (
          <Button
            key={value}
            size="sm"
            variant={status === value ? 'primary' : 'secondary'}
            onClick={() => {
              setStatus(value);
              setPage(0);
            }}
          >
            {t(`shortage.status_${value.toLowerCase()}`)}
          </Button>
        ))}
      </div>

      {!items.length ? (
        <EmptyState
          title={t('shortage.empty_title')}
          description={t('shortage.empty_description')}
        />
      ) : (
        <>
          <ul className="mb-6 grid gap-4">
            {items.map((item) => (
              <li key={item.id}>
                <ShortageCard
                  item={item}
                  locale={locale}
                  canModerate={item.status === 'REPORTED'}
                  busy={busyId === item.id}
                  onConfirm={() => handleConfirm(item.id)}
                  onDismiss={() => handleDismiss(item.id)}
                  t={t}
                />
              </li>
            ))}
          </ul>
          <Pagination
            page={page}
            totalPages={totalPages}
            total={total}
            onPageChange={setPage}
          />
        </>
      )}
    </>
  );
}

interface ShortageCardProps {
  item: StockShortageResponse;
  locale: string;
  canModerate: boolean;
  busy: boolean;
  onConfirm: () => void;
  onDismiss: () => void;
  t: (key: string) => string;
}

function ShortageCard({
  item,
  locale,
  canModerate,
  busy,
  onConfirm,
  onDismiss,
  t,
}: ShortageCardProps) {
  return (
    <Card
      header={`${item.productName} · ${item.marketName}`}
      footer={formatDate(item.reportedAt, locale)}
    >
      <p className="text-sm text-slate-600">
        {item.cityName}
        {item.comment ? ` — ${item.comment}` : ''}
      </p>
      <div className="mt-2">
        <ShortageStatusBadge
          status={item.status}
          label={t(`shortage.status_${item.status.toLowerCase()}`)}
        />
      </div>
      {canModerate && (
        <div className="mt-4 flex flex-wrap gap-2">
          <Button size="sm" loading={busy} disabled={busy} onClick={onConfirm}>
            {t('shortage.confirm')}
          </Button>
          <Button
            size="sm"
            variant="danger"
            loading={busy}
            disabled={busy}
            onClick={onDismiss}
          >
            {t('shortage.dismiss')}
          </Button>
        </div>
      )}
    </Card>
  );
}

interface ShortageStatusBadgeProps {
  status: ShortageStatus;
  label: string;
}

function ShortageStatusBadge({ status, label }: ShortageStatusBadgeProps) {
  return (
    <span
      className={clsx(
        'inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold',
        status === 'REPORTED' && 'bg-amber-100 text-amber-800',
        status === 'CONFIRMED' && 'bg-emerald-100 text-emerald-800',
        status === 'DISMISSED' && 'bg-slate-200 text-slate-700',
      )}
    >
      {label}
    </span>
  );
}
