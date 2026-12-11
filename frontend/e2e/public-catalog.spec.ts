import { test, expect } from '@playwright/test';
import { setLanguage } from './helpers';

test.describe('Consultation publique', () => {
  test('accueil et catalogue produits', async ({ page }) => {
    await page.goto('/');
    await expect(page.getByRole('heading', { level: 1 })).toBeVisible();

    await page.goto('/produits');
    await expect(page.getByRole('heading', { name: /catalogue|catálogo/i })).toBeVisible();
    await expect(page.getByText(/riz|arroz/i).first()).toBeVisible();
  });

  test('catalogue en portugais affiche noms localisés', async ({ page }) => {
    await page.goto('/produits');
    await setLanguage(page, 'pt');
    await expect(page.getByText('Farinha').first()).toBeVisible({ timeout: 10_000 });
  });

  test('comparaison prix pour un produit', async ({ page }) => {
    await page.goto('/prix/13');
    await expect(page).toHaveURL(/\/prix\/13/);
    await expect(page.getByRole('heading', { level: 1 })).toContainText(/lait|leite/i);
  });
});
