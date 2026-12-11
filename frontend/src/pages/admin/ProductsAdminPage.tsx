// ============================================================
// Fichier : frontend/src/pages/admin/ProductsAdminPage.tsx
// Étape   : Admin produits – CRUD + image catalogue
// Rôle    : Gestion admin des produits (create/edit avec imageUrl)
// ============================================================

import { useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslation } from 'react-i18next';
import { useProducts } from '@/api/useProducts';
import {
  useAdminCreateProduct,
  useAdminDeactivateProduct,
  useAdminUpdateProduct,
} from '@/api/useAdminCatalog';
import { ProductImageUploadField } from '@/components/forms/ProductImageUploadField';
import { DataTable, type DataTableSort } from '@/components/ui/DataTable';
import { Button } from '@/components/ui/Button';
import { Modal } from '@/components/ui/Modal';
import { Badge } from '@/components/ui/Badge';
import { Pagination } from '@/components/ui/Pagination';
import { localizedCategory } from '@/lib/productLabels';
import type { ProductRequest, ProductResponse } from '@/types/product';

const schema = z.object({
  name: z.string().min(2),
  category: z.string().min(2),
  categoryPt: z.string().optional(),
  defaultUnit: z.string().min(1),
  description: z.string().optional(),
  descriptionPt: z.string().optional(),
  imageUrl: z.string().nullable().optional(),
  isActive: z.boolean(),
});

type FormValues = z.infer<typeof schema>;

export function ProductsAdminPage() {
  const { t: tCommon, i18n } = useTranslation();
  const { t } = useTranslation('step10');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [sort, setSort] = useState<DataTableSort>({ column: 'name', direction: 'asc' });
  const [editing, setEditing] = useState<ProductResponse | null>(null);
  const [open, setOpen] = useState(false);

  const { data, isLoading } = useProducts({
    search: search || undefined,
    active: undefined,
    page,
    size: 10,
    sort: `${sort.column},${sort.direction}`,
  });
  const createMut = useAdminCreateProduct();
  const updateMut = useAdminUpdateProduct();
  const deactivateMut = useAdminDeactivateProduct();

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      name: '',
      category: '',
      categoryPt: '',
      defaultUnit: 'kg',
      description: '',
      descriptionPt: '',
      imageUrl: null,
      isActive: true,
    },
  });

  const imageUrl = form.watch('imageUrl');

  const columns = useMemo(
    () => [
      {
        id: 'image',
        header: t('products.columns.image'),
        render: (r: ProductResponse) =>
          r.imageUrl ? (
            <img
              src={r.imageUrl}
              alt={t('products.image_alt')}
              className="h-10 w-10 rounded object-cover"
            />
          ) : (
            <span className="inline-block h-10 w-10 rounded bg-slate-100" aria-hidden />
          ),
      },
      { id: 'name', header: t('products.columns.name'), sortable: true, render: (r: ProductResponse) => r.name },
      {
        id: 'category',
        header: t('products.columns.category'),
        sortable: true,
        render: (r: ProductResponse) =>
          localizedCategory(r.category, r.categoryPt, i18n.language, tCommon),
      },
      { id: 'defaultUnit', header: t('products.columns.unit'), render: (r: ProductResponse) => r.defaultUnit },
      {
        id: 'status',
        header: t('products.columns.status'),
        render: (r: ProductResponse) => (
          <Badge variant={r.isActive ? 'success' : 'neutral'}>
            {r.isActive ? t('products.active') : t('products.inactive')}
          </Badge>
        ),
      },
      {
        id: 'actions',
        header: '',
        render: (r: ProductResponse) => (
          <span className="flex gap-2">
            <Button size="sm" variant="secondary" onClick={() => openEdit(r)}>
              {t('products.edit')}
            </Button>
            {r.isActive && (
              <Button size="sm" variant="danger" onClick={() => deactivateMut.mutate(r.id)}>
                {t('products.deactivate')}
              </Button>
            )}
          </span>
        ),
      },
    ],
    [t, tCommon, i18n.language, deactivateMut],
  );

  function openCreate() {
    setEditing(null);
    form.reset({
      name: '',
      category: '',
      categoryPt: '',
      defaultUnit: 'kg',
      description: '',
      descriptionPt: '',
      imageUrl: null,
      isActive: true,
    });
    setOpen(true);
  }

  function openEdit(product: ProductResponse) {
    setEditing(product);
    form.reset({
      name: product.name,
      category: product.category,
      categoryPt: product.categoryPt ?? '',
      defaultUnit: product.defaultUnit,
      description: product.description ?? '',
      descriptionPt: product.descriptionPt ?? '',
      imageUrl: product.imageUrl ?? null,
      isActive: product.isActive,
    });
    setOpen(true);
  }

  async function onSubmit(values: FormValues) {
    const body: ProductRequest = {
      name: values.name,
      category: values.category,
      categoryPt: values.categoryPt || undefined,
      defaultUnit: values.defaultUnit,
      description: values.description || undefined,
      descriptionPt: values.descriptionPt || undefined,
      imageUrl: values.imageUrl ?? null,
      variants: [],
      isActive: values.isActive,
    };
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
        <h1 className="text-2xl font-bold text-primary">{t('products.title')}</h1>
        <Button onClick={openCreate}>{t('products.new')}</Button>
      </header>

      <input
        className="mb-4 w-full max-w-md rounded-lg border border-slate-300 px-3 py-2"
        placeholder={t('products.columns.name')}
        value={search}
        onChange={(e) => {
          setSearch(e.target.value);
          setPage(0);
        }}
      />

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
        title={editing ? t('products.edit') : t('products.new')}
        onClose={() => setOpen(false)}
        footer={
          <Button onClick={form.handleSubmit(onSubmit)} disabled={createMut.isPending || updateMut.isPending}>
            {t('products.edit')}
          </Button>
        }
      >
        <form className="grid gap-3" onSubmit={form.handleSubmit(onSubmit)}>
          <input className="rounded border px-3 py-2" {...form.register('name')} placeholder={t('products.columns.name')} />
          <input
            className="rounded border px-3 py-2"
            {...form.register('category')}
            placeholder={t('products.category_fr_placeholder')}
          />
          <input
            className="rounded border px-3 py-2"
            {...form.register('categoryPt')}
            placeholder={t('products.category_pt_placeholder')}
          />
          <input className="rounded border px-3 py-2" {...form.register('defaultUnit')} placeholder={t('products.columns.unit')} />
          <textarea
            className="rounded border px-3 py-2"
            rows={2}
            {...form.register('description')}
            placeholder={t('products.description_fr_placeholder')}
          />
          <textarea
            className="rounded border px-3 py-2"
            rows={2}
            {...form.register('descriptionPt')}
            placeholder={t('products.description_pt_placeholder')}
          />
          <ProductImageUploadField
            value={imageUrl}
            onChange={(url) => form.setValue('imageUrl', url, { shouldDirty: true })}
            disabled={createMut.isPending || updateMut.isPending}
          />
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" {...form.register('isActive')} />
            {t('products.active')}
          </label>
        </form>
      </Modal>
    </>
  );
}
