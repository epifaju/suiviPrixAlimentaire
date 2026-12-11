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

  const adminLogin = await request.post(`${api}/api/v1/auth/login`, {
    data: { email: TEST_ACCOUNTS.admin.email, password: TEST_ACCOUNTS.admin.password },
  });
  expect(adminLogin.ok()).toBeTruthy();
  const { data } = await adminLogin.json();
  const adminToken = data.accessToken as string;

  const registerRes = await request.post(`${api}/api/v1/auth/register`, {
    headers: { Authorization: `Bearer ${adminToken}` },
    data: {
      email: TEST_ACCOUNTS.user.email,
      password: TEST_ACCOUNTS.user.password,
      fullName: 'Utilisateur E2E',
      role: 'USER',
    },
  });
  // 201 created, or AuthException EMAIL_ALREADY_EXISTS → 401
  if (!registerRes.ok()) {
    const body = await registerRes.json();
    expect(body.code).toBe('EMAIL_ALREADY_EXISTS');
  }
}

test.describe('Admin ruptures de stock', () => {
  test('validator : page /admin/ruptures charge avec filtre Signalées', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.validator.email, TEST_ACCOUNTS.validator.password);
    await page.goto('/admin/ruptures');

    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    await expect(page.getByRole('button', { name: /signalées|reportadas/i })).toBeVisible();

    const confirmBtn = page.getByRole('button', { name: /confirmer|confirmar/i }).first();
    const dismissBtn = page.getByRole('button', { name: /rejeter|rejeitar|clôturer/i }).first();
    if (await confirmBtn.isVisible().catch(() => false)) {
      await confirmBtn.click();
    } else if (await dismissBtn.isVisible().catch(() => false)) {
      await dismissBtn.click();
    }
    // Soft skip when no REPORTED rows — smoke already covered by filter visibility
  });

  test('user : accès /admin/ruptures redirigé vers 403', async ({ page, request }) => {
    await ensureUserAccount(request);
    await login(page, TEST_ACCOUNTS.user.email, TEST_ACCOUNTS.user.password);
    await page.goto('/admin/ruptures');
    await expect(page).toHaveURL(/\/403/);
    await expect(page.getByText('403')).toBeVisible();
  });
});
