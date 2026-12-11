// ============================================================
// Fichier : frontend/e2e/assignments-smoke.spec.ts
// Étape : P1 – Smoke admin assignations
// Rôle : ADMIN voit /admin/assignations ; USER → 403
// ============================================================

import { test, expect, type APIRequestContext } from '@playwright/test';
import { login, TEST_ACCOUNTS } from './helpers';

const api = process.env.E2E_API_URL ?? 'http://localhost:8082';

async function ensureUserAccount(request: APIRequestContext) {
  const existing = await request.post(`${api}/api/v1/auth/login`, {
    data: { email: TEST_ACCOUNTS.user.email, password: TEST_ACCOUNTS.user.password },
  });
  if (existing.ok()) {
    return;
  }

  const signup = await request.post(`${api}/api/v1/auth/signup`, {
    data: {
      email: TEST_ACCOUNTS.user.email,
      password: TEST_ACCOUNTS.user.password,
      fullName: 'Utilisateur E2E',
    },
  });
  if (!signup.ok()) {
    const body = await signup.json().catch(() => ({}));
    expect(['EMAIL_ALREADY_EXISTS', 'RATE_LIMIT_EXCEEDED']).toContain(
      (body as { code?: string }).code,
    );
  }
}

test.describe('Admin assignations smoke', () => {
  test('admin : page /admin/assignations charge', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.admin.email, TEST_ACCOUNTS.admin.password);
    await page.goto('/admin/assignations');

    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    // Éviter .or(getByText(/assignation/)) : match nav + contenu → strict mode
    await expect(
      page.getByRole('button', { name: /nouvelle assignation|nova atribuição/i }),
    ).toBeVisible({ timeout: 15_000 });
  });

  test('user : accès /admin/assignations redirigé vers 403', async ({ page, request }) => {
    await ensureUserAccount(request);
    await login(page, TEST_ACCOUNTS.user.email, TEST_ACCOUNTS.user.password);
    await page.goto('/admin/assignations');
    await expect(page).toHaveURL(/\/403/);
    await expect(page.getByText('403')).toBeVisible();
  });
});
