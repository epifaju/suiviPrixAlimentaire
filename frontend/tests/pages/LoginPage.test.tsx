import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { describe, expect, it, vi, beforeEach } from 'vitest';
import { LoginPage } from '@/pages/auth/LoginPage';

const mutateAsync = vi.fn();
const navigate = vi.fn();

vi.mock('react-i18next', () => ({
  useTranslation: () => ({ t: (key: string) => key }),
}));

vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return { ...actual, useNavigate: () => navigate };
});

vi.mock('@/api/useAuth', () => ({
  useLogin: () => ({
    mutateAsync,
    isPending: false,
  }),
}));

vi.mock('@/components/ui/Toast', () => ({
  useToast: () => ({ show: vi.fn() }),
}));

vi.mock('@/components/layout/Layout', () => ({
  Layout: ({ children }: { children: React.ReactNode }) => (
    <div data-testid="layout-mock">{children}</div>
  ),
}));

describe('LoginPage', () => {
  beforeEach(() => {
    mutateAsync.mockReset();
    navigate.mockReset();
  });

  it('affiche une erreur sur mauvais identifiants', async () => {
    mutateAsync.mockRejectedValueOnce(new Error('invalid'));
    const user = userEvent.setup();

    render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>,
    );

    await user.type(screen.getByLabelText('auth.email'), 'bad@test.local');
    await user.type(screen.getByLabelText('auth.password'), 'wrong');
    await user.click(screen.getByRole('button', { name: 'auth.login' }));

    await waitFor(() => expect(mutateAsync).toHaveBeenCalled());
    expect(navigate).not.toHaveBeenCalled();
  });

  it('redirige vers / après login réussi', async () => {
    mutateAsync.mockResolvedValueOnce({ accessToken: 'token' });
    const user = userEvent.setup();

    render(
      <MemoryRouter>
        <LoginPage />
      </MemoryRouter>,
    );

    await user.type(screen.getByLabelText('auth.email'), 'admin@foodprice.local');
    await user.type(screen.getByLabelText('auth.password'), 'Password123!');
    await user.click(screen.getByRole('button', { name: 'auth.login' }));

    await waitFor(() => expect(navigate).toHaveBeenCalledWith('/', { replace: true }));
  });
});
