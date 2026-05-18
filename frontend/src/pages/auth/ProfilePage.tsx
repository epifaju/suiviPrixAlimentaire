import { useTranslation } from 'react-i18next';
import { Layout } from '@/components/layout/Layout';
import { Card } from '@/components/ui/Card';
import { useAuthStore } from '@/store/authStore';

export function ProfilePage() {
  const { t } = useTranslation();
  const user = useAuthStore((s) => s.user);

  return (
    <Layout>
      <h1 className="mb-6 text-2xl font-bold text-primary">{t('auth.profile_title')}</h1>
      <Card header={t('auth.account_info')}>
        <ul className="space-y-2 text-sm">
          <li>
            <strong>{t('auth.email')}:</strong> {user?.email}
          </li>
          <li>
            <strong>{t('auth.full_name')}:</strong> {user?.fullName}
          </li>
          <li>
            <strong>{t('auth.role')}:</strong> {user?.role}
          </li>
          <li>
            <strong>{t('auth.phone')}:</strong> {user?.phone ?? '—'}
          </li>
        </ul>
      </Card>
      <Card className="mt-4" header={t('auth.alerts_section')}>
        <p className="text-sm text-slate-600">{t('auth.alerts_coming_soon')}</p>
      </Card>
    </Layout>
  );
}
