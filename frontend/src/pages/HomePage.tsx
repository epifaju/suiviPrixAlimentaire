import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate } from 'react-router-dom';
import { useMarkets } from '@/api/useMarkets';
import { useProducts } from '@/api/useProducts';
import { HomeProductTrend } from '@/components/charts';
import { Layout } from '@/components/layout/Layout';
import { Badge } from '@/components/ui/Badge';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';
import { Spinner } from '@/components/ui/Spinner';
import {
  localizedCategory,
  localizedDescription,
  localizedProductName,
  localizedUnit,
} from '@/lib/productLabels';
import { useSelectedCity } from '@/hooks/useSelectedCity';

export function HomePage() {
  const { t, i18n } = useTranslation();
  const navigate = useNavigate();
  const { city, cityId } = useSelectedCity();
  const [search, setSearch] = useState('');
  const { data: productsPage, isLoading: loadingProducts } = useProducts({ search, size: 5 });
  const { data: marketsPage, isLoading: loadingMarkets } = useMarkets({
    cityId,
    size: 5,
  });

  const featured = productsPage?.content ?? [];
  const trendProducts = featured.slice(0, 3);

  return (
    <Layout>
      <section className="rounded-2xl bg-gradient-to-br from-primary to-secondary px-6 py-10 text-white">
        <h1 className="text-3xl font-bold sm:text-4xl">{t('home.hero_title')}</h1>
        <p className="mt-2 max-w-2xl text-white/90">{t('home.hero_subtitle')}</p>
        <form
          className="mt-6 flex flex-col gap-3 sm:flex-row"
          onSubmit={(e) => {
            e.preventDefault();
            if (search.trim()) navigate(`/produits?search=${encodeURIComponent(search)}`);
          }}
        >
          <Input
            className="flex-1 bg-white text-slate-900"
            placeholder={t('home.search_placeholder')}
            value={search}
            onChange={(e) => setSearch(e.target.value)}
          />
          <Button type="submit" variant="secondary">
            {t('common.search')}
          </Button>
        </form>
        {city && (
          <p className="mt-3 text-sm text-white/80">
            {t('home.selected_city')}: <strong>{city.name}</strong>
          </p>
        )}
      </section>

      <section className="mt-10">
        <h2 className="mb-4 text-xl font-semibold">{t('home.today_prices')}</h2>
        {loadingProducts ? (
          <Spinner />
        ) : (
          <ul className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {featured.map((product) => {
              const productName = localizedProductName(product.name, product.namePt, i18n.language);
              return (
                <li key={product.id}>
                  <Card
                    onClick={() => navigate(`/prix/${product.id}`)}
                    header={productName}
                    footer={
                      <span className="text-sm text-slate-500">
                        {localizedCategory(product.category, product.categoryPt, i18n.language, t)}
                      </span>
                    }
                  >
                    {product.imageUrl && (
                      <img
                        src={product.imageUrl}
                        alt={t('home.product_image_alt', { name: productName })}
                        className="mb-3 h-28 w-full rounded object-cover"
                      />
                    )}
                    <p className="text-sm">
                      {localizedDescription(product.description, product.descriptionPt, i18n.language) ||
                        localizedUnit(product.defaultUnit, i18n.language)}
                    </p>
                    <Link to={`/prix/${product.id}`} className="mt-2 inline-block text-secondary underline">
                      {t('home.view_prices')}
                    </Link>
                  </Card>
                </li>
              );
            })}
          </ul>
        )}
      </section>

      <section className="mt-10">
        <h2 className="mb-4 text-xl font-semibold">{t('home.active_markets')}</h2>
        {loadingMarkets ? (
          <Spinner />
        ) : (
          <ul className="grid gap-4 md:grid-cols-2">
            {(marketsPage?.content ?? []).map((market) => (
              <li key={market.id}>
                <Card header={market.name} footer={market.city.name}>
                  <p className="text-sm text-slate-600">
                    {t('home.products_tracked', { count: market.priceCount })}
                  </p>
                  <Badge variant="info">{market.marketType}</Badge>
                  <Link to={`/marche/${market.id}`} className="mt-2 block text-secondary underline">
                    {t('markets.view_sheet')}
                  </Link>
                </Card>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="mt-10">
        <h2 className="mb-4 text-xl font-semibold">{t('home.trends')}</h2>
        <ul className="grid gap-4 md:grid-cols-3">
          {trendProducts.map((product) => (
            <li key={product.id}>
              <HomeProductTrend
                productId={product.id}
                productName={localizedProductName(product.name, product.namePt, i18n.language)}
              />
            </li>
          ))}
        </ul>
      </section>
    </Layout>
  );
}
