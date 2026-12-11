import { FormEvent, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useLogin } from '@/api/useAuth';
import { Layout } from '@/components/layout/Layout';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';
import { useToast } from '@/components/ui/Toast';
import type { LoginRequest } from '@/types/auth';

export function LoginPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const location = useLocation();
  const login = useLogin();
  const toast = useToast();
  const [form, setForm] = useState<LoginRequest>({ email: '', password: '' });

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await login.mutateAsync(form);
      const redirect = (location.state as { from?: { pathname: string } })?.from?.pathname ?? '/';
      navigate(redirect, { replace: true });
    } catch {
      toast.show('error', t('errors.invalid_credentials'));
    }
  };

  return (
    <Layout>
      <Card className="mx-auto max-w-md" header={t('auth.login_title')}>
        <form className="space-y-4" onSubmit={onSubmit}>
          <Input
            id="login-email"
            name="email"
            label={t('auth.email')}
            type="email"
            required
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
          />
          <Input
            id="login-password"
            name="password"
            label={t('auth.password')}
            type="password"
            required
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
          />
          <Button type="submit" className="w-full" loading={login.isPending}>
            {t('auth.login')}
          </Button>
        </form>
        <p className="mt-4 text-center text-sm text-slate-600">
          {t('auth.no_account')}{' '}
          <Link to="/inscription" className="text-secondary underline">
            {t('auth.register')}
          </Link>
        </p>
        <p className="mt-2 text-center text-sm">
          <Link to="/" className="text-secondary underline">
            {t('nav.home')}
          </Link>
        </p>
      </Card>
    </Layout>
  );
}
