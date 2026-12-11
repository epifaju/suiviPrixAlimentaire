import { test, expect } from '@playwright/test';

const base = process.env.E2E_BASE_URL ?? 'http://localhost:15174';

test.describe('Phase 2', () => {
  test('observatoire public loads with heatmap section', async ({ page }) => {
    await page.goto(`${base}/observatoire`);
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
    await expect(page.getByText(/carte des prix|mapa de preços/i)).toBeVisible();
  });

  test('contribuer page shows login hint when anonymous', async ({ page }) => {
    await page.goto(`${base}/contribuer`);
    // Texte partagé entre <p> et <button> → cibler le paragraphe (évite strict mode)
    await expect(page.getByRole('paragraph').filter({ hasText: /connectez-vous|inicie sessão/i })).toBeVisible();
  });
});
