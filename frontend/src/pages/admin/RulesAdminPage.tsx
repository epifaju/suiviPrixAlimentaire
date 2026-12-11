import { useMemo, useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { useTranslation } from 'react-i18next';
import { useProducts } from '@/api/useProducts';
import {
  useCreateValidationRule,
  useDeactivateValidationRule,
  useUpdateValidationRule,
  useValidationRules,
} from '@/api/useValidationRules';
import { DataTable } from '@/components/ui/DataTable';
import { Button } from '@/components/ui/Button';
import { Modal } from '@/components/ui/Modal';
import { Badge } from '@/components/ui/Badge';
import { Select } from '@/components/ui/Select';
import { Spinner } from '@/components/ui/Spinner';
import { localizedProductName } from '@/lib/productLabels';
import { VALIDATION_RULE_TYPES, type ValidationRuleResponse } from '@/types/validationRule';

const schema = z.object({
  productId: z.string(),
  ruleType: z.string().min(1),
  thresholdPct: z.number().min(0).max(100),
  minPrice: z.string().optional(),
  maxPrice: z.string().optional(),
  description: z.string().optional(),
  isActive: z.boolean(),
});

type FormValues = z.infer<typeof schema>;

function toRequest(values: FormValues) {
  return {
    productId: values.productId ? Number(values.productId) : null,
    ruleType: values.ruleType,
    thresholdPct: values.thresholdPct,
    minPrice: values.minPrice?.trim() ? Number(values.minPrice) : null,
    maxPrice: values.maxPrice?.trim() ? Number(values.maxPrice) : null,
    description: values.description?.trim() || null,
    isActive: values.isActive,
  };
}

export function RulesAdminPage() {
  const { t: tCommon, i18n } = useTranslation();
  const { t } = useTranslation('step10');
  const { data: rules = [], isLoading } = useValidationRules();
  const { data: productsPage } = useProducts({ size: 50, active: true });
  const createMut = useCreateValidationRule();
  const updateMut = useUpdateValidationRule();
  const deactivateMut = useDeactivateValidationRule();
  const [editing, setEditing] = useState<ValidationRuleResponse | null>(null);
  const [open, setOpen] = useState(false);

  const productOptions = useMemo(
    () => [
      { value: '', label: t('rules.all_products') },
      ...(productsPage?.content ?? []).map((p) => ({
        value: String(p.id),
        label: localizedProductName(p.name, p.namePt, i18n.language),
      })),
    ],
    [productsPage?.content, i18n.language, t],
  );

  const ruleTypeOptions = useMemo(
    () =>
      VALIDATION_RULE_TYPES.map((type) => ({
        value: type,
        label: t(`rules.types.${type}`),
      })),
    [t],
  );

  const form = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      productId: '',
      ruleType: 'MEDIAN_DEVIATION',
      thresholdPct: 50,
      minPrice: '',
      maxPrice: '',
      description: '',
      isActive: true,
    },
  });

  const openCreate = () => {
    setEditing(null);
    form.reset({
      productId: '',
      ruleType: 'MEDIAN_DEVIATION',
      thresholdPct: 50,
      minPrice: '',
      maxPrice: '',
      description: '',
      isActive: true,
    });
    setOpen(true);
  };

  const openEdit = (rule: ValidationRuleResponse) => {
    setEditing(rule);
    form.reset({
      productId: rule.productId != null ? String(rule.productId) : '',
      ruleType: rule.ruleType,
      thresholdPct: Number(rule.thresholdPct),
      minPrice: rule.minPrice != null ? String(rule.minPrice) : '',
      maxPrice: rule.maxPrice != null ? String(rule.maxPrice) : '',
      description: rule.description ?? '',
      isActive: rule.isActive,
    });
    setOpen(true);
  };

  const onSubmit = form.handleSubmit(async (values) => {
    const body = toRequest(values);
    if (editing) {
      await updateMut.mutateAsync({ id: editing.id, body });
    } else {
      await createMut.mutateAsync(body);
    }
    setOpen(false);
  });

  const columns = useMemo(
    () => [
      {
        id: 'product',
        header: t('rules.columns.product'),
        render: (r: ValidationRuleResponse) =>
          r.productName
            ? localizedProductName(r.productName, null, i18n.language)
            : t('rules.all_products'),
      },
      {
        id: 'ruleType',
        header: t('rules.columns.type'),
        render: (r: ValidationRuleResponse) => t(`rules.types.${r.ruleType}`, r.ruleType),
      },
      {
        id: 'threshold',
        header: t('rules.columns.threshold'),
        render: (r: ValidationRuleResponse) => `${r.thresholdPct}%`,
      },
      {
        id: 'range',
        header: t('rules.columns.range'),
        render: (r: ValidationRuleResponse) =>
          r.minPrice != null || r.maxPrice != null
            ? `${r.minPrice ?? '—'} – ${r.maxPrice ?? '—'}`
            : '—',
      },
      {
        id: 'status',
        header: t('rules.columns.status'),
        render: (r: ValidationRuleResponse) => (
          <Badge variant={r.isActive ? 'success' : 'neutral'}>
            {r.isActive ? t('products.active') : t('products.inactive')}
          </Badge>
        ),
      },
      {
        id: 'actions',
        header: '',
        render: (r: ValidationRuleResponse) => (
          <span className="flex gap-2">
            <Button size="sm" variant="secondary" onClick={() => openEdit(r)}>
              {t('products.edit')}
            </Button>
            {r.isActive && (
              <Button
                size="sm"
                variant="danger"
                loading={deactivateMut.isPending}
                onClick={() => deactivateMut.mutate(r.id)}
              >
                {t('products.deactivate')}
              </Button>
            )}
          </span>
        ),
      },
    ],
    [t, i18n.language, deactivateMut],
  );

  return (
    <>
      <header className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-primary" data-testid="rules-admin-title">
            {t('rules.title')}
          </h1>
          <p className="mt-1 text-sm text-slate-600">{t('rules.subtitle')}</p>
        </div>
        <Button onClick={openCreate}>{t('rules.new')}</Button>
      </header>

      {isLoading ? (
        <Spinner className="mx-auto" />
      ) : (
        <DataTable columns={columns} data={rules} rowKey={(r) => r.id} />
      )}

      <Modal
        open={open}
        onClose={() => setOpen(false)}
        title={editing ? t('rules.edit') : t('rules.new')}
      >
        <form className="space-y-4" onSubmit={onSubmit}>
          <Select
            label={t('rules.columns.product')}
            value={form.watch('productId')}
            options={productOptions}
            onChange={(v) => form.setValue('productId', v)}
          />
          <Select
            label={t('rules.columns.type')}
            value={form.watch('ruleType')}
            options={ruleTypeOptions}
            onChange={(v) => form.setValue('ruleType', v)}
          />
          <label className="block text-sm font-medium text-slate-700">
            {t('rules.columns.threshold')}
            <input
              type="number"
              step="0.1"
              min={0}
              max={100}
              className="mt-1 w-full rounded border px-3 py-2"
              {...form.register('thresholdPct', { valueAsNumber: true })}
            />
          </label>
          <div className="grid gap-3 sm:grid-cols-2">
            <label className="block text-sm font-medium text-slate-700">
              {t('rules.min_price')}
              <input
                type="number"
                step="0.01"
                min={0}
                className="mt-1 w-full rounded border px-3 py-2"
                {...form.register('minPrice')}
              />
            </label>
            <label className="block text-sm font-medium text-slate-700">
              {t('rules.max_price')}
              <input
                type="number"
                step="0.01"
                min={0}
                className="mt-1 w-full rounded border px-3 py-2"
                {...form.register('maxPrice')}
              />
            </label>
          </div>
          <label className="block text-sm font-medium text-slate-700">
            {t('rules.description')}
            <textarea
              className="mt-1 w-full rounded border px-3 py-2"
              rows={3}
              {...form.register('description')}
            />
          </label>
          <label className="flex items-center gap-2 text-sm">
            <input type="checkbox" {...form.register('isActive')} />
            {t('products.active')}
          </label>
          <div className="flex justify-end gap-2">
            <Button type="button" variant="ghost" onClick={() => setOpen(false)}>
              {tCommon('common.cancel')}
            </Button>
            <Button type="submit" loading={createMut.isPending || updateMut.isPending}>
              {tCommon('common.save')}
            </Button>
          </div>
        </form>
      </Modal>
    </>
  );
}
