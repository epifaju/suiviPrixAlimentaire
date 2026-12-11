// ============================================================
// Fichier : frontend/e2e/signup-smoke.spec.ts
// Étape : P1 – Smoke inscription publique
// Rôle : Charge /inscription et soumet un compte USER unique
// ============================================================

import { test, expect } from '@playwright/test';

test.describe('Signup smoke', () => {
  test('page /inscription affiche le formulaire et crée un compte', async ({ page }) => {
    const email = `e2e-signup-${Date.now()}@foodprice.local`;

    await page.goto('/inscription');
    await expect(page.getByRole('heading', { level: 1 }).or(page.locator('form'))).toBeVisible();

    await page.locator('#signup-full-name').fill('E2E Signup User');
    await page.locator('#signup-email').fill(email);
    await page.locator('#signup-password').fill('Password123!');
    await page.locator('#signup-confirm-password').fill('Password123!');
    await page.locator('form button[type="submit"]').click();

    await expect(page).toHaveURL(/\/connexion/, { timeout: 20_000 });
  });
});
