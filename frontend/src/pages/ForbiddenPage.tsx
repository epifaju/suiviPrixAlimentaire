import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { Layout } from '@/components/layout/Layout';
import { Button } from '@/components/ui/Button';
import { EmptyState } from '@/components/ui/EmptyState';

export function ForbiddenPage() {
  const { t } = useTranslation();
  return (
    <Layout>
      <EmptyState
        title="403"
        description={t('errors.forbidden')}
        action={
          <Link to="/">
            <Button>{t('nav.home')}</Button>
          </Link>
        }
      />
    </Layout>
  );
}
