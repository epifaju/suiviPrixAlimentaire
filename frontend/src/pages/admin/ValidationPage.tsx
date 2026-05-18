import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useAnomalies, usePendingValidations } from '@/api/useAdmin';
import {
  useApproveEntry,
  useCorrectEntry,
  useRejectEntry,
} from '@/api/useAdminValidations';
import { ConfidenceBadge } from '@/components/admin/ConfidenceBadge';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Modal } from '@/components/ui/Modal';
import { EmptyState } from '@/components/ui/EmptyState';
import { Pagination } from '@/components/ui/Pagination';
import { Spinner } from '@/components/ui/Spinner';
import { formatPrice } from '@/lib/format';
import type { PriceEntryResponse } from '@/types/price';

export function ValidationPage() {
  const { t } = useTranslation('step10');
  const [tab, setTab] = useState<'pending' | 'anomalies'>('pending');
  const [page, setPage] = useState(0);
  const [rejectId, setRejectId] = useState<number | null>(null);
  const [correctId, setCorrectId] = useState<number | null>(null);
  const [rejectNote, setRejectNote] = useState('');
  const [correctNote, setCorrectNote] = useState('');
  const [correctPrice, setCorrectPrice] = useState('');

  const pending = usePendingValidations(page, 10);
  const anomalies = useAnomalies(page, 10);
  const active = tab === 'pending' ? pending : anomalies;

  const approve = useApproveEntry();
  const reject = useRejectEntry();
  const correct = useCorrectEntry();

  if (active.isLoading) return <Spinner className="mx-auto" />;

  const data = active.data;

  return (
    <>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t('validation.title')}</h1>

      <div className="mb-4 flex gap-2">
        <Button variant={tab === 'pending' ? 'primary' : 'secondary'} onClick={() => { setTab('pending'); setPage(0); }}>
          {t('validation.tab_pending')}
        </Button>
        <Button variant={tab === 'anomalies' ? 'primary' : 'secondary'} onClick={() => { setTab('anomalies'); setPage(0); }}>
          {t('validation.tab_anomalies')}
        </Button>
      </div>

      {!data?.content.length ? (
        <EmptyState title={t('validation.tab_pending')} description={t('table.empty_description')} />
      ) : (
        <>
          <ul className="grid gap-4">
            {data.content.map((entry) => (
              <li key={entry.id}>
                <ValidationCard
                  entry={entry}
                  onApprove={() => approve.mutate(entry.id)}
                  onReject={() => setRejectId(entry.id)}
                  onCorrect={() => setCorrectId(entry.id)}
                  t={t}
                />
              </li>
            ))}
          </ul>
          <Pagination page={page} totalPages={data.totalPages} total={data.total} onPageChange={setPage} />
        </>
      )}

      <Modal
        open={rejectId != null}
        title={t('validation.reject')}
        onClose={() => setRejectId(null)}
        footer={
          <Button
            variant="danger"
            disabled={!rejectNote.trim()}
            onClick={() => {
              if (rejectId != null) {
                reject.mutate({ id: rejectId, note: rejectNote });
                setRejectId(null);
                setRejectNote('');
              }
            }}
          >
            {t('validation.reject')}
          </Button>
        }
      >
        <textarea
          className="w-full rounded border px-3 py-2"
          rows={4}
          value={rejectNote}
          onChange={(e) => setRejectNote(e.target.value)}
          placeholder={t('validation.reject_reason')}
          required
        />
      </Modal>

      <Modal
        open={correctId != null}
        title={t('validation.correct')}
        onClose={() => setCorrectId(null)}
        footer={
          <Button
            variant="secondary"
            disabled={!correctNote.trim() || !correctPrice}
            onClick={() => {
              if (correctId != null) {
                correct.mutate({
                  id: correctId,
                  note: correctNote,
                  correctedPrice: Number(correctPrice),
                });
                setCorrectId(null);
                setCorrectNote('');
                setCorrectPrice('');
              }
            }}
          >
            {t('validation.correct')}
          </Button>
        }
      >
        <div className="grid gap-3">
          <input
            type="number"
            className="rounded border px-3 py-2"
            value={correctPrice}
            onChange={(e) => setCorrectPrice(e.target.value)}
            placeholder={t('validation.correct_price')}
          />
          <textarea
            className="w-full rounded border px-3 py-2"
            rows={3}
            value={correctNote}
            onChange={(e) => setCorrectNote(e.target.value)}
            placeholder={t('validation.correct_reason')}
          />
        </div>
      </Modal>
    </>
  );
}

function ValidationCard({
  entry,
  onApprove,
  onReject,
  onCorrect,
  t,
}: {
  entry: PriceEntryResponse;
  onApprove: () => void;
  onReject: () => void;
  onCorrect: () => void;
  t: (key: string) => string;
}) {
  return (
    <Card header={`${entry.product.name} · ${entry.market.name}`} footer={entry.priceDate}>
      <p className="text-xl font-bold">
        {formatPrice(entry.price)} / {entry.unit}
      </p>
      <p className="text-sm text-slate-600">{entry.collector.fullName}</p>
      <div className="mt-2 flex items-center gap-2">
        <ConfidenceBadge score={Number(entry.confidenceScore)} />
      </div>
      <div className="mt-4 flex flex-wrap gap-2">
        <Button size="sm" onClick={onApprove}>
          {t('validation.approve')}
        </Button>
        <Button size="sm" variant="danger" onClick={onReject}>
          {t('validation.reject')}
        </Button>
        <Button size="sm" variant="secondary" onClick={onCorrect}>
          {t('validation.correct')}
        </Button>
      </div>
    </Card>
  );
}
