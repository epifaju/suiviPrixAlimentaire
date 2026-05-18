import { useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslation } from 'react-i18next';
import { useCities } from '@/api/useCities';
import { useMarkets } from '@/api/useMarkets';
import {
  useAdminCreateMarket,
  useAdminDeactivateMarket,
  useAdminUpdateMarket,
} from '@/api/useAdminCatalog';
import { DataTable, type DataTableSort } from '@/components/ui/DataTable';
import { Button } from '@/components/ui/Button';
import { Modal } from '@/components/ui/Modal';
import { Badge } from '@/components/ui/Badge';
import { Pagination } from '@/components/ui/Pagination';
import type { MarketResponse } from '@/types/market';
import type { MarketType } from '@/types/common';

const schema = z.object({
  name: z.string().min(2),
  cityId: z.number().positive(),
  address: z.string().optional(),
  lat: z.number().optional(),
  lng: z.number().optional(),
  marketType: z.enum(['DAILY', 'WEEKLY', 'WHOLESALE', 'SUPERMARKET', 'OTHER']),
  isActive: z.boolean(),
});

type FormValues = z.infer<typeof schema>;

export function MarketsAdminPage() {
  const { t } = useTranslation('step10');
  const [cityId, setCityId] = useState<number | undefined>();
  const [type, setType] = useState<MarketType | undefined>();
  const [page, setPage] = useState(0);
  const [sort, setSort] = useState<DataTableSort>({ column: 'name', direction: 'asc' });
  const [editing, setEditing] = useState<MarketResponse | null>(null);
  const [open, setOpen] = useState(false);

  const { data: cities } = useCities();
  const { data, isLoading } = useMarkets({
    cityId,
    type,
    active: undefined,
    page,
    size: 10,
    sort: `${sort.column},${sort.direction}`,
  });
  const createMut = useAdminCreateMarket();
  const updateMut = useAdminUpdateMarket();
  const deactivateMut = useAdminDeactivateMarket();

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: '',
      cityId: 1,
      marketType: 'DAILY',
      isActive: true,
    },
  });

  const columns = useMemo(
    () => [
      { id: 'name', header: t('markets.columns.name'), sortable: true, render: (r: MarketResponse) => r.name },
      { id: 'city', header: t('markets.columns.city'), render: (r: MarketResponse) => r.city.name },
      { id: 'type', header: t('markets.columns.type'), render: (r: MarketResponse) => r.marketType },
      {
        id: 'status',
        header: t('markets.columns.status'),
        render: (r: MarketResponse) => (
          <Badge variant={r.isActive ? 'success' : 'neutral'}>
            {r.isActive ? t('products.active') : t('products.inactive')}
          </Badge>
        ),
      },
      {
        id: 'actions',
        header: '',
        render: (r: MarketResponse) => (
          <span className="flex gap-2">
            <Button size="sm" variant="secondary" onClick={() => openEdit(r)}>
              {t('markets.edit')}
            </Button>
            {r.isActive && (
              <Button size="sm" variant="danger" onClick={() => deactivateMut.mutate(r.id)}>
                {t('markets.deactivate')}
              </Button>
            )}
          </span>
        ),
      },
    ],
    [t, deactivateMut],
  );

  function openCreate() {
    setEditing(null);
    form.reset({
      name: '',
      cityId: cities?.[0]?.id ?? 1,
      marketType: 'DAILY',
      isActive: true,
    });
    setOpen(true);
  }

  function openEdit(market: MarketResponse) {
    setEditing(market);
    form.reset({
      name: market.name,
      cityId: market.city.id,
      address: market.address ?? '',
      lat: market.lat ?? undefined,
      lng: market.lng ?? undefined,
      marketType: market.marketType,
      isActive: market.isActive,
    });
    setOpen(true);
  }

  async function onSubmit(values: FormValues) {
    const body = { ...values, schedule: {} };
    if (editing) {
      await updateMut.mutateAsync({ id: editing.id, body });
    } else {
      await createMut.mutateAsync(body);
    }
    setOpen(false);
  }

  return (
    <>
      <header className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-2xl font-bold text-primary">{t('markets.title')}</h1>
        <Button onClick={openCreate}>{t('markets.new')}</Button>
      </header>

      <div className="mb-4 flex flex-wrap gap-3">
        <select
          className="rounded-lg border px-3 py-2"
          value={cityId ?? ''}
          onChange={(e) => setCityId(e.target.value ? Number(e.target.value) : undefined)}
        >
          <option value="">{t('markets.filter_city')}</option>
          {cities?.map((c) => (
            <option key={c.id} value={c.id}>
              {c.name}
            </option>
          ))}
        </select>
        <select
          className="rounded-lg border px-3 py-2"
          value={type ?? ''}
          onChange={(e) => setType((e.target.value || undefined) as MarketType | undefined)}
        >
          <option value="">{t('markets.filter_type')}</option>
          {(['DAILY', 'WEEKLY', 'WHOLESALE', 'SUPERMARKET', 'OTHER'] as MarketType[]).map((mt) => (
            <option key={mt} value={mt}>
              {mt}
            </option>
          ))}
        </select>
      </div>

      <DataTable
        columns={columns}
        data={data?.content ?? []}
        loading={isLoading}
        rowKey={(r) => r.id}
        sort={sort}
        onSort={setSort}
      />
      {data && (
        <Pagination page={page} totalPages={data.totalPages} total={data.total} onPageChange={setPage} />
      )}

      <Modal
        open={open}
        title={editing ? t('markets.edit') : t('markets.new')}
        onClose={() => setOpen(false)}
        footer={<Button onClick={form.handleSubmit(onSubmit)}>{t('markets.edit')}</Button>}
      >
        <form className="grid gap-3" onSubmit={form.handleSubmit(onSubmit)}>
          <input className="rounded border px-3 py-2" {...form.register('name')} />
          <select className="rounded border px-3 py-2" {...form.register('cityId')}>
            {cities?.map((c) => (
              <option key={c.id} value={c.id}>
                {c.name}
              </option>
            ))}
          </select>
          <select className="rounded border px-3 py-2" {...form.register('marketType')}>
            {(['DAILY', 'WEEKLY', 'WHOLESALE', 'SUPERMARKET', 'OTHER'] as const).map((mt) => (
              <option key={mt} value={mt}>
                {mt}
              </option>
            ))}
          </select>
          <input className="rounded border px-3 py-2" type="number" step="any" placeholder="lat" {...form.register('lat')} />
          <input className="rounded border px-3 py-2" type="number" step="any" placeholder="lng" {...form.register('lng')} />
          <input className="rounded border px-3 py-2" {...form.register('address')} />
        </form>
      </Modal>
    </>
  );
}
