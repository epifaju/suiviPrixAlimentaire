// ============================================================
// Fichier : frontend/e2e/prd-gaps.spec.ts
// Étape : P2 – Gaps PRD (API + UI)
// Rôle : Smoke API isolable via --grep "PRD gaps - API" ; UI via helpers.login
// ============================================================

import { test, expect } from '@playwright/test';
import { login, TEST_ACCOUNTS } from './helpers';

const api = process.env.E2E_API_URL ?? 'http://localhost:8082';

/** Titre describe stable pour CI : npx playwright test e2e/prd-gaps.spec.ts --grep "PRD gaps - API" */
test.describe('PRD gaps - API', () => {
  test('public insights and heatmap return 200', async ({ request }) => {
    const publicRes = await request.get(`${api}/api/v1/insights/public`);
    expect(publicRes.ok()).toBeTruthy();

    const heatmapRes = await request.get(`${api}/api/v1/insights/heatmap?days=7`);
    expect(heatmapRes.ok()).toBeTruthy();
  });
});

test.describe('PRD gaps - UI', () => {
  test('validation page shows source filters for validator', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.validator.email, TEST_ACCOUNTS.validator.password);

    await page.goto('/admin/validations');
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    await expect(page.getByRole('button', { name: /collecteur|coletor/i })).toBeVisible();
    await expect(page.getByRole('button', { name: /communauté|comunidade/i })).toBeVisible();
  });

  test('collector entry form has photo upload', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.collector.email, TEST_ACCOUNTS.collector.password);

    await page.goto('/collecteur/saisie');
    await expect(page.getByText(/photo de preuve|foto de prova/i)).toBeVisible();
  });
});
