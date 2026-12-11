import { expect, type Page } from '@playwright/test';

export const TEST_ACCOUNTS = {
  admin: { email: 'admin@foodprice.local', password: 'Password123!' },
  collector: { email: 'collector@foodprice.local', password: 'Password123!' },
  validator: { email: 'validator@foodprice.local', password: 'Password123!' },
  /** Compte USER optionnel — à provisionner via register admin (pas en seed V9). */
  user: { email: 'user-e2e@foodprice.local', password: 'Password123!' },
} as const;

export async function login(page: Page, email: string, password: string) {
  await page.goto('/connexion');
  await page.locator('#login-email').waitFor({ state: 'visible', timeout: 15_000 });
  await page.locator('#login-email').fill(email);
  await page.locator('#login-password').fill(password);
  await page.locator('form button[type="submit"]').click();
  await page.waitForURL((url) => !url.pathname.includes('/connexion'), { timeout: 20_000 });
}

export async function setLanguage(page: Page, code: 'fr' | 'pt') {
  const select = page.getByLabel(/langue|idioma|language/i);
  await select.selectOption(code);
}

/** Attend la fin des spinners Tailwind (listes React Query). */
export async function waitForSpinnersGone(page: Page, timeout = 30_000) {
  await expect(page.locator('.animate-spin')).toHaveCount(0, { timeout });
}
