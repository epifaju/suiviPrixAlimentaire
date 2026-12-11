// ============================================================
// Fichier : frontend/src/pages/admin/AssignmentsAdminPage.tsx
// Étape : P1 – Admin assignations collecteur
// Rôle : CRUD /admin/assignations (ADMIN)
// ============================================================

import { useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import {
  useAdminAssignments,
  useCreateAdminAssignment,
  useUpdateAdminAssignment,
} from '@/api/useAdminAssignments';
import { useAdminUsers } from '@/api/useAdminUsers';
import { useMarkets } from '@/api/useMarkets';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Input } from '@/components/ui/Input';
import { Modal } from '@/components/ui/Modal';
import { Pagination } from '@/components/ui/Pagination';
import { Select } from '@/components/ui/Select';
import { Spinner } from '@/components/ui/Spinner';
import { useToast } from '@/components/ui/Toast';
import { formatDate, localeForLanguage } from '@/lib/format';
import type { AdminAssignmentResponse } from '@/types/assignment';

const PAGE_SIZE = 20;

interface CreateFormState {
  collectorId: string;
  marketId: string;
  startDate: string;
  endDate: string;
}

const emptyCreateForm = (): CreateFormState => ({
  collectorId: '',
  marketId: '',
  startDate: new Date().toISOString().slice(0, 10),
  endDate: '',
});

export function AssignmentsAdminPage() {
  const { t, i18n } = useTranslation('step10');
  const toast = useToast();
  const locale = localeForLanguage(i18n.language);

  const [page, setPage] = useState(0);
  const [collectorFilter, setCollectorFilter] = useState('');
  const [marketFilter, setMarketFilter] = useState('');
  const [activeFilter, setActiveFilter] = useState<'all' | 'true' | 'false'>('all');
  const [createOpen, setCreateOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<AdminAssignmentResponse | null>(null);
  const [createForm, setCreateForm] = useState<CreateFormState>(emptyCreateForm);
  const [editForm, setEditForm] = useState({
    marketId: '',
    startDate: '',
    endDate: '',
    active: true,
  });

  const filters = useMemo(
    () => ({
      collectorId: collectorFilter ? Number(collectorFilter) : undefined,
      marketId: marketFilter ? Number(marketFilter) : undefined,
      active: activeFilter === 'all' ? undefined : activeFilter === 'true',
      page,
      size: PAGE_SIZE,
    }),
    [collectorFilter, marketFilter, activeFilter, page],
  );

  const list = useAdminAssignments(filters);
  const collectors = useAdminUsers('COLLECTOR', true, undefined, 0, 50, 'fullName,asc');
  const markets = useMarkets({ active: true, page: 0, size: 50, sort: 'name,asc' });
  const createMut = useCreateAdminAssignment();
  const updateMut = useUpdateAdminAssignment();

  const collectorOptions = useMemo(
    () =>
      (collectors.data?.content ?? []).map((u) => ({
        value: String(u.id),
        label: `${u.fullName} (${u.email})`,
      })),
    [collectors.data?.content],
  );

  const marketOptions = useMemo(
    () =>
      (markets.data?.content ?? []).map((m) => ({
        value: String(m.id),
        label: `${m.name} — ${m.city.name}`,
      })),
    [markets.data?.content],
  );

  const openCreate = () => {
    setCreateForm(emptyCreateForm());
    setCreateOpen(true);
  };

  const openEdit = (row: AdminAssignmentResponse) => {
    setEditTarget(row);
    setEditForm({
      marketId: String(row.market.id),
      startDate: row.startDate,
      endDate: row.endDate ?? '',
      active: row.active,
    });
  };

  const onCreate = async () => {
    if (!createForm.collectorId || !createForm.marketId || !createForm.startDate) return;
    try {
      await createMut.mutateAsync({
        collectorId: Number(createForm.collectorId),
        marketId: Number(createForm.marketId),
        startDate: createForm.startDate,
        endDate: createForm.endDate || undefined,
      });
      toast.show('success', t('assignments.create_success'));
      setCreateOpen(false);
    } catch {
      toast.show('error', t('assignments.save_error'));
    }
  };

  const onUpdate = async () => {
    if (!editTarget) return;
    try {
      await updateMut.mutateAsync({
        id: editTarget.id,
        body: {
          marketId: Number(editForm.marketId),
          startDate: editForm.startDate,
          endDate: editForm.endDate || null,
          active: editForm.active,
        },
      });
      toast.show('success', t('assignments.update_success'));
      setEditTarget(null);
    } catch {
      toast.show('error', t('assignments.save_error'));
    }
  };

  const deactivate = (row: AdminAssignmentResponse) => {
    updateMut.mutate(
      { id: row.id, body: { active: false } },
      {
        onSuccess: () => toast.show('success', t('assignments.deactivate_success')),
        onError: () => toast.show('error', t('assignments.save_error')),
      },
    );
  };

  if (list.isLoading) {
    return <Spinner className="mx-auto" />;
  }

  if (list.isError) {
    return (
      <EmptyState
        title={t('assignments.title')}
        description={t('assignments.load_error')}
        actionLabel={t('assignments.retry')}
        onAction={() => void list.refetch()}
      />
    );
  }

  const items = list.data?.content ?? [];
  const total = list.data?.total ?? 0;
  const totalPages = list.data?.totalPages ?? 0;

  return (
    <>
      <header className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold text-primary">{t('assignments.title')}</h1>
          <p className="text-sm text-slate-600">{t('assignments.subtitle')}</p>
        </div>
        <Button onClick={openCreate}>{t('assignments.new')}</Button>
      </header>

      <section className="mb-4 grid gap-3 sm:grid-cols-3">
        <Select
          id="filter-collector"
          label={t('assignments.filter_collector')}
          value={collectorFilter}
          options={[{ value: '', label: t('assignments.all_collectors') }, ...collectorOptions]}
          onChange={(v) => {
            setCollectorFilter(v);
            setPage(0);
          }}
        />
        <Select
          id="filter-market"
          label={t('assignments.filter_market')}
          value={marketFilter}
          options={[{ value: '', label: t('assignments.all_markets') }, ...marketOptions]}
          onChange={(v) => {
            setMarketFilter(v);
            setPage(0);
          }}
        />
        <Select
          id="filter-active"
          label={t('assignments.filter_status')}
          value={activeFilter}
          options={[
            { value: 'all', label: t('assignments.status_all') },
            { value: 'true', label: t('assignments.status_active') },
            { value: 'false', label: t('assignments.status_inactive') },
          ]}
          onChange={(v) => {
            setActiveFilter(v as 'all' | 'true' | 'false');
            setPage(0);
          }}
        />
      </section>

      {!items.length ? (
        <EmptyState
          title={t('assignments.empty_title')}
          description={t('assignments.empty_description')}
        />
      ) : (
        <>
          <ul className="mb-6 grid gap-4">
            {items.map((row) => (
              <li key={row.id}>
                <Card
                  header={
                    <span className="flex flex-wrap items-center justify-between gap-2">
                      <span>{row.collectorName}</span>
                      <Badge variant={row.active ? 'success' : 'neutral'}>
                        {row.active
                          ? t('assignments.status_active')
                          : t('assignments.status_inactive')}
                      </Badge>
                    </span>
                  }
                  footer={formatDate(row.createdAt, locale)}
                >
                  <p className="text-sm text-slate-600">{row.collectorEmail}</p>
                  <p className="mt-1 font-medium text-primary">
                    {row.market.name} · {row.market.city.name}
                  </p>
                  <p className="mt-1 text-sm text-slate-500">
                    {row.startDate}
                    {row.endDate ? ` → ${row.endDate}` : ` · ${t('assignments.open_ended')}`}
                  </p>
                  <div className="mt-4 flex flex-wrap gap-2">
                    <Button size="sm" variant="secondary" onClick={() => openEdit(row)}>
                      {t('assignments.edit')}
                    </Button>
                    {row.active && (
                      <Button
                        size="sm"
                        variant="danger"
                        loading={updateMut.isPending && updateMut.variables?.id === row.id}
                        onClick={() => deactivate(row)}
                      >
                        {t('assignments.deactivate')}
                      </Button>
                    )}
                  </div>
                </Card>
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

      <Modal
        open={createOpen}
        title={t('assignments.new')}
        onClose={() => setCreateOpen(false)}
        footer={
          <div className="flex justify-end gap-2">
            <Button variant="ghost" onClick={() => setCreateOpen(false)}>
              {t('assignments.cancel')}
            </Button>
            <Button loading={createMut.isPending} onClick={() => void onCreate()}>
              {t('assignments.save')}
            </Button>
          </div>
        }
      >
        <form
          className="grid gap-3"
          onSubmit={(e) => {
            e.preventDefault();
            void onCreate();
          }}
        >
          <Select
            id="create-collector"
            label={t('assignments.collector')}
            required
            value={createForm.collectorId}
            options={collectorOptions}
            onChange={(v) => setCreateForm({ ...createForm, collectorId: v })}
          />
          <Select
            id="create-market"
            label={t('assignments.market')}
            required
            value={createForm.marketId}
            options={marketOptions}
            onChange={(v) => setCreateForm({ ...createForm, marketId: v })}
          />
          <Input
            id="create-start"
            type="date"
            label={t('assignments.start_date')}
            required
            value={createForm.startDate}
            onChange={(e) => setCreateForm({ ...createForm, startDate: e.target.value })}
          />
          <Input
            id="create-end"
            type="date"
            label={t('assignments.end_date')}
            value={createForm.endDate}
            onChange={(e) => setCreateForm({ ...createForm, endDate: e.target.value })}
          />
        </form>
      </Modal>

      <Modal
        open={editTarget != null}
        title={t('assignments.edit')}
        onClose={() => setEditTarget(null)}
        footer={
          <div className="flex justify-end gap-2">
            <Button variant="ghost" onClick={() => setEditTarget(null)}>
              {t('assignments.cancel')}
            </Button>
            <Button loading={updateMut.isPending} onClick={() => void onUpdate()}>
              {t('assignments.save')}
            </Button>
          </div>
        }
      >
        <form
          className="grid gap-3"
          onSubmit={(e) => {
            e.preventDefault();
            void onUpdate();
          }}
        >
          <Select
            id="edit-market"
            label={t('assignments.market')}
            required
            value={editForm.marketId}
            options={marketOptions}
            onChange={(v) => setEditForm({ ...editForm, marketId: v })}
          />
          <Input
            id="edit-start"
            type="date"
            label={t('assignments.start_date')}
            required
            value={editForm.startDate}
            onChange={(e) => setEditForm({ ...editForm, startDate: e.target.value })}
          />
          <Input
            id="edit-end"
            type="date"
            label={t('assignments.end_date')}
            value={editForm.endDate}
            onChange={(e) => setEditForm({ ...editForm, endDate: e.target.value })}
          />
          <Select
            id="edit-active"
            label={t('assignments.filter_status')}
            value={editForm.active ? 'true' : 'false'}
            options={[
              { value: 'true', label: t('assignments.status_active') },
              { value: 'false', label: t('assignments.status_inactive') },
            ]}
            onChange={(v) => setEditForm({ ...editForm, active: v === 'true' })}
          />
        </form>
      </Modal>
    </>
  );
}
