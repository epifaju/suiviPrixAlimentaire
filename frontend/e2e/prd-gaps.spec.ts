import { test, expect } from '@playwright/test';

const base = process.env.E2E_BASE_URL ?? 'http://localhost:15174';
const api = process.env.E2E_API_URL ?? 'http://localhost:8082';

test.describe('PRD gaps – API', () => {
  test('public insights and heatmap return 200', async ({ request }) => {
    const publicRes = await request.get(`${api}/api/v1/insights/public`);
    expect(publicRes.ok()).toBeTruthy();

    const heatmapRes = await request.get(`${api}/api/v1/insights/heatmap?days=7`);
    expect(heatmapRes.ok()).toBeTruthy();
  });
});

test.describe('PRD gaps – UI', () => {
  test('validation page shows source filters for validator', async ({ page }) => {
    await page.goto(`${base}/connexion`);
    await page.getByLabel(/email|correio/i).fill('validator@foodprice.local');
    await page.getByLabel(/mot de passe|palavra-passe|password/i).fill('Password123!');
    await page.getByRole('button', { name: /connexion|entrar|login/i }).click();
    await page.waitForURL(/\/(admin|accueil|produits)/);

    await page.goto(`${base}/admin/validations`);
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    await expect(page.getByRole('button', { name: /collecteur|coletor/i })).toBeVisible();
    await expect(page.getByRole('button', { name: /communauté|comunidade/i })).toBeVisible();
  });

  test('collector entry form has photo upload', async ({ page }) => {
    await page.goto(`${base}/connexion`);
    await page.getByLabel(/email|correio/i).fill('collector@foodprice.local');
    await page.getByLabel(/mot de passe|palavra-passe|password/i).fill('Password123!');
    await page.getByRole('button', { name: /connexion|entrar|login/i }).click();
    await page.waitForURL(/\/(admin|accueil|produits|collecteur)/);

    await page.goto(`${base}/collecteur/saisie`);
    await expect(page.getByText(/photo de preuve|foto de prova/i)).toBeVisible();
  });
});
