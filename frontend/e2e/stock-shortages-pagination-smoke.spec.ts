// ============================================================
// Fichier : frontend/e2e/stock-shortages-pagination-smoke.spec.ts
// Étape : P1 – Smoke ruptures paginées
// Rôle : VALIDATOR voit liste + contrôles pagination si multi-pages
// ============================================================

import { test, expect } from '@playwright/test';
import { login, TEST_ACCOUNTS } from './helpers';

test.describe('Stock shortages pagination smoke', () => {
  test('validator : /admin/ruptures expose filtres et PageResponse UI', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.validator.email, TEST_ACCOUNTS.validator.password);
    await page.goto('/admin/ruptures');

    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    await expect(page.getByRole('button', { name: /signalées|reportadas/i })).toBeVisible();
    await expect(page.getByRole('button', { name: /confirmées|confirmadas/i })).toBeVisible();
    await expect(page.getByRole('button', { name: /rejetées|rejeitadas|clôtur/i })).toBeVisible();

    const pagination = page.getByLabel(/pagination/i);
    if (await pagination.isVisible().catch(() => false)) {
      await expect(pagination.getByRole('button', { name: /suivant|next|próximo/i })).toBeVisible();
    }
  });
});
