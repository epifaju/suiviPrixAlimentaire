import { useTranslation } from 'react-i18next';
import { EmptyState } from '@/components/ui/EmptyState';

interface AdminPlaceholderPageProps {
  titleKey: string;
}

export function AdminPlaceholderPage({ titleKey }: AdminPlaceholderPageProps) {
  const { t } = useTranslation();
  return (
    <>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t(titleKey)}</h1>
      <EmptyState title={t(titleKey)} description={t('common.empty')} />
    </>
  );
}
