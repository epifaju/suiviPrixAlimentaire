// ============================================================
// Fichier : frontend/src/pages/auth/SignupPage.tsx
// Étape : P1 – Inscription publique USER
// Rôle : Formulaire /inscription → POST /api/v1/auth/signup
// ============================================================

import { FormEvent, useState } from 'react';
import axios from 'axios';
import { useTranslation } from 'react-i18next';
import { Link, useNavigate } from 'react-router-dom';
import { useSignup } from '@/api/useAuth';
import { Layout } from '@/components/layout/Layout';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Input } from '@/components/ui/Input';
import { useToast } from '@/components/ui/Toast';
import type { ApiResponse } from '@/types/common';
import type { SignupRequest } from '@/types/auth';

interface SignupFormState extends SignupRequest {
  confirmPassword: string;
}

export function SignupPage() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const signup = useSignup();
  const toast = useToast();
  const [form, setForm] = useState<SignupFormState>({
    email: '',
    password: '',
    fullName: '',
    phone: '',
    confirmPassword: '',
  });
  const [fieldError, setFieldError] = useState<string | null>(null);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setFieldError(null);

    if (form.password.length < 8) {
      setFieldError(t('validation.password_min', { min: 8 }));
      return;
    }
    if (form.password !== form.confirmPassword) {
      setFieldError(t('validation.password_mismatch'));
      return;
    }

    const body: SignupRequest = {
      email: form.email.trim(),
      password: form.password,
      fullName: form.fullName.trim(),
      phone: form.phone?.trim() || undefined,
    };

    try {
      await signup.mutateAsync(body);
      toast.show('success', t('auth.signup_success'));
      navigate('/connexion', { replace: true });
    } catch (err) {
      if (axios.isAxiosError(err)) {
        const status = err.response?.status;
        const code = (err.response?.data as ApiResponse<unknown> | undefined)?.code;
        if (status === 409 || code === 'EMAIL_ALREADY_EXISTS') {
          toast.show('error', t('errors.email_already_exists'));
          return;
        }
        if (status === 429 || code === 'RATE_LIMIT_EXCEEDED') {
          toast.show('error', t('errors.rate_limit'));
          return;
        }
      }
      toast.show('error', t('errors.validation_failed'));
    }
  };

  return (
    <Layout>
      <Card className="mx-auto max-w-md" header={t('auth.register_title')}>
        <form className="space-y-4" onSubmit={onSubmit} noValidate>
          <Input
            id="signup-full-name"
            name="fullName"
            label={t('auth.full_name')}
            required
            autoComplete="name"
            value={form.fullName}
            onChange={(e) => setForm({ ...form, fullName: e.target.value })}
          />
          <Input
            id="signup-email"
            name="email"
            label={t('auth.email')}
            type="email"
            required
            autoComplete="email"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
          />
          <Input
            id="signup-phone"
            name="phone"
            label={t('auth.phone')}
            type="tel"
            autoComplete="tel"
            value={form.phone ?? ''}
            onChange={(e) => setForm({ ...form, phone: e.target.value })}
          />
          <Input
            id="signup-password"
            name="password"
            label={t('auth.password')}
            type="password"
            required
            autoComplete="new-password"
            minLength={8}
            value={form.password}
            onChange={(e) => setForm({ ...form, password: e.target.value })}
          />
          <Input
            id="signup-confirm-password"
            name="confirmPassword"
            label={t('auth.confirm_password')}
            type="password"
            required
            autoComplete="new-password"
            value={form.confirmPassword}
            error={fieldError ?? undefined}
            onChange={(e) => setForm({ ...form, confirmPassword: e.target.value })}
          />
          <Button type="submit" className="w-full" loading={signup.isPending}>
            {t('auth.register')}
          </Button>
        </form>
        <p className="mt-4 text-center text-sm text-slate-600">
          {t('auth.already_have_account')}{' '}
          <Link to="/connexion" className="text-secondary underline">
            {t('auth.login')}
          </Link>
        </p>
      </Card>
    </Layout>
  );
}
