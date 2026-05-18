import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { useProductCategories, useProducts } from '@/api/useProducts';
import { usePriceComparison } from '@/api/usePrices';
import { Layout } from '@/components/layout/Layout';
import { Card } from '@/components/ui/Card';
import { EmptyState } from '@/components/ui/EmptyState';
import { Input } from '@/components/ui/Input';
import { Pagination } from '@/components/ui/Pagination';
import { Select } from '@/components/ui/Select';
import { Spinner } from '@/components/ui/Spinner';
import { useSelectedCity } from '@/hooks/useSelectedCity';
import { formatPrice } from '@/lib/format';
import {
  categoryOptionLabel,
  localizedCategory,
  localizedProductName,
  localizedUnit,
} from '@/lib/productLabels';

function ProductRow({ productId, name, category, unit }: { productId: number; name: string; category: string; unit: string }) {
  const navigate = useNavigate();
  const { cityId, isReady } = useSelectedCity();
  const { data } = usePriceComparison(productId, cityId, undefined, undefined, { enabled: isReady });
  const avg = data?.cheapestMarket?.avgPrice ?? data?.markets?.[0]?.avgPrice;
  return (
    <Card
      onClick={() => navigate(`/prix/${productId}`)}
      header={name}
      footer={category}
    >
      <p className="text-lg font-semibold text-primary">
        {avg != null ? formatPrice(avg) : '—'} <span className="text-sm font-normal">/ {unit}</span>
      </p>
    </Card>
  );
}

export function ProductSearchPage() {
  const { t, i18n } = useTranslation();
  const [params, setParams] = useSearchParams();
  const [search, setSearch] = useState(params.get('search') ?? '');
  const [category, setCategory] = useState('');
  const [page, setPage] = useState(0);
  const { data: categories } = useProductCategories();
  const { data, isLoading } = useProducts({ search, category: category || undefined, page, size: 12 });

  useEffect(() => {
    const next = new URLSearchParams();
    if (search.trim()) next.set('search', search.trim());
    setParams(next, { replace: true });
  }, [search, setParams]);

  return (
    <Layout>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t('prices.catalog_title')}</h1>
      <section className="mb-6 grid gap-4 md:grid-cols-3">
        <Input
          label={t('common.search')}
          value={search}
          onChange={(e) => setSearch(e.target.value)}
          placeholder={t('prices.search_products')}
        />
        <Select
          label={t('common.category')}
          value={category}
          options={[
            { value: '', label: t('common.all_categories') },
            ...(categories ?? []).map((c) => ({
              value: c.value,
              label: categoryOptionLabel(c, i18n.language, t),
            })),
          ]}
          onChange={setCategory}
        />
      </section>

      {isLoading ? (
        <Spinner className="mx-auto" />
      ) : !data?.content.length ? (
        <EmptyState title={t('prices.no_products')} description={t('prices.try_other_filters')} />
      ) : (
        <>
          <ul className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {data.content.map((product) => (
              <li key={product.id}>
                <ProductRow
                  productId={product.id}
                  name={localizedProductName(product.name, product.namePt, i18n.language)}
                  category={localizedCategory(product.category, product.categoryPt, i18n.language, t)}
                  unit={localizedUnit(product.defaultUnit, i18n.language)}
                />
                <Link to={`/prix/${product.id}`} className="sr-only">
                  {localizedProductName(product.name, product.namePt, i18n.language)}
                </Link>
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
    </Layout>
  );
}
