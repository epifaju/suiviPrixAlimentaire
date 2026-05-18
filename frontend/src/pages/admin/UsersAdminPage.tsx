import { useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslation } from 'react-i18next';
import {
  useAdminUsers,
  useCreateUser,
  useDeactivateUser,
  useResetUserPassword,
  useUpdateUser,
} from '@/api/useAdminUsers';
import { RoleBadge } from '@/components/admin/RoleBadge';
import { DataTable, type DataTableSort } from '@/components/ui/DataTable';
import { Button } from '@/components/ui/Button';
import { Modal } from '@/components/ui/Modal';
import { Badge } from '@/components/ui/Badge';
import { Pagination } from '@/components/ui/Pagination';
import { useToast } from '@/components/ui/Toast';
import type { UserResponse } from '@/types/admin';
import type { UserRole } from '@/types/common';

const schema = z.object({
  email: z.string().email(),
  fullName: z.string().min(2),
  phone: z.string().optional(),
  role: z.enum(['USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN']),
  isActive: z.boolean(),
});

type FormValues = z.infer<typeof schema>;

export function UsersAdminPage() {
  const { t } = useTranslation('step10');
  const toast = useToast();
  const [role, setRole] = useState<string>('');
  const [active, setActive] = useState<boolean | undefined>();
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [sort, setSort] = useState<DataTableSort>({ column: 'createdAt', direction: 'desc' });
  const [editing, setEditing] = useState<UserResponse | null>(null);
  const [open, setOpen] = useState(false);

  const { data, isLoading } = useAdminUsers(
    role || undefined,
    active,
    search || undefined,
    page,
    10,
    `${sort.column},${sort.direction}`,
  );
  const createMut = useCreateUser();
  const updateMut = useUpdateUser();
  const deactivateMut = useDeactivateUser();
  const resetMut = useResetUserPassword();

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { email: '', fullName: '', role: 'COLLECTOR', isActive: true },
  });

  const columns = useMemo(
    () => [
      { id: 'fullName', header: t('users.columns.name'), sortable: true, render: (r: UserResponse) => r.fullName },
      { id: 'email', header: t('users.columns.email'), render: (r: UserResponse) => r.email },
      { id: 'role', header: t('users.columns.role'), render: (r: UserResponse) => <RoleBadge role={r.role} /> },
      {
        id: 'isActive',
        header: t('users.columns.status'),
        render: (r: UserResponse) => (
          <Badge variant={r.isActive ? 'success' : 'neutral'}>
            {r.isActive ? t('products.active') : t('products.inactive')}
          </Badge>
        ),
      },
      {
        id: 'actions',
        header: '',
        render: (r: UserResponse) => (
          <span className="flex flex-wrap gap-2">
            <Button size="sm" variant="secondary" onClick={() => openEdit(r)}>
              {t('users.edit')}
            </Button>
            {r.isActive && (
              <Button size="sm" variant="danger" onClick={() => deactivateMut.mutate(r.id)}>
                {t('users.deactivate')}
              </Button>
            )}
            <Button
              size="sm"
              variant="ghost"
              onClick={async () => {
                const msg = await resetMut.mutateAsync(r.id);
                toast.show('info', msg || t('users.temp_password'));
              }}
            >
              {t('users.reset_password')}
            </Button>
          </span>
        ),
      },
    ],
    [t, deactivateMut, resetMut, toast],
  );

  function openCreate() {
    setEditing(null);
    form.reset({ email: '', fullName: '', role: 'COLLECTOR', isActive: true });
    setOpen(true);
  }

  function openEdit(user: UserResponse) {
    setEditing(user);
    form.reset({
      email: user.email,
      fullName: user.fullName,
      phone: user.phone ?? '',
      role: user.role as FormValues['role'],
      isActive: user.isActive,
    });
    setOpen(true);
  }

  async function onSubmit(values: FormValues) {
    const body = { ...values, role: values.role as UserRole };
    if (editing) {
      await updateMut.mutateAsync({ id: editing.id, body });
    } else {
      await createMut.mutateAsync(body);
      toast.show('info', t('users.temp_password'));
    }
    setOpen(false);
  }

  return (
    <>
      <header className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-2xl font-bold text-primary">{t('users.title')}</h1>
        <Button onClick={openCreate}>{t('users.new')}</Button>
      </header>

      <div className="mb-4 flex flex-wrap gap-3">
        <select className="rounded-lg border px-3 py-2" value={role} onChange={(e) => setRole(e.target.value)}>
          <option value="">{t('users.filter_role')}</option>
          {(['ADMIN', 'VALIDATOR', 'COLLECTOR', 'ANALYST', 'USER'] as const).map((r) => (
            <option key={r} value={r}>
              {r}
            </option>
          ))}
        </select>
        <select
          className="rounded-lg border px-3 py-2"
          value={active === undefined ? '' : active ? '1' : '0'}
          onChange={(e) =>
            setActive(e.target.value === '' ? undefined : e.target.value === '1')
          }
        >
          <option value="">{t('users.filter_status')}</option>
          <option value="1">{t('products.active')}</option>
          <option value="0">{t('products.inactive')}</option>
        </select>
        <input
          className="rounded-lg border px-3 py-2"
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder={t('users.columns.email')}
        />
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
        title={editing ? t('users.edit') : t('users.new')}
        onClose={() => setOpen(false)}
        footer={<Button onClick={form.handleSubmit(onSubmit)}>{t('users.edit')}</Button>}
      >
        <form className="grid gap-3" onSubmit={form.handleSubmit(onSubmit)}>
          <input className="rounded border px-3 py-2" {...form.register('email')} />
          <input className="rounded border px-3 py-2" {...form.register('fullName')} />
          <input className="rounded border px-3 py-2" {...form.register('phone')} />
          <select className="rounded border px-3 py-2" {...form.register('role')}>
            {(['USER', 'COLLECTOR', 'VALIDATOR', 'ANALYST', 'ADMIN'] as const).map((r) => (
              <option key={r} value={r}>
                {r}
              </option>
            ))}
          </select>
        </form>
      </Modal>
    </>
  );
}

