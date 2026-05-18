import { useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useProducts } from '@/api/useProducts';
import {
  localizedCategory,
  localizedProductName,
  localizedUnit,
} from '@/lib/productLabels';
import { Input } from '@/components/ui/Input';
import { Select } from '@/components/ui/Select';

interface ProductSearchSelectProps {
  onSelect: (product: { id: number; name: string; unit: string; category?: string }) => void;
}

export function ProductSearchSelect({ onSelect }: ProductSearchSelectProps) {
  const { t, i18n } = useTranslation();
  const [search, setSearch] = useState('');
  const [selected, setSelected] = useState('');
  const { data } = useProducts({ search, size: 20 });

  const options = useMemo(
    () =>
      (data?.content ?? []).map((p) => {
        const name = localizedProductName(p.name, p.namePt, i18n.language);
        const category = localizedCategory(p.category, p.categoryPt, i18n.language, t);
        return { value: String(p.id), label: `${name} (${category})` };
      }),
    [data?.content, i18n.language, t],
  );

  return (
    <div className="grid gap-3 md:grid-cols-2">
      <Input
        label={t('common.search')}
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        placeholder={t('step9.search_product_placeholder')}
      />
      <Select
        label={t('step9.select_product')}
        value={selected}
        options={[{ value: '', label: '—' }, ...options]}
        onChange={(v) => {
          setSelected(v);
          const product = data?.content.find((p) => String(p.id) === v);
          if (product) {
            onSelect({
              id: product.id,
              name: localizedProductName(product.name, product.namePt, i18n.language),
              unit: localizedUnit(product.defaultUnit, i18n.language),
              category: product.category,
            });
            setSelected('');
            setSearch('');
          }
        }}
      />
    </div>
  );
}
