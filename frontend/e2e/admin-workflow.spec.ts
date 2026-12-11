import { test, expect } from '@playwright/test';
import { login, TEST_ACCOUNTS, waitForSpinnersGone } from './helpers';

test.describe('Parcours admin et collecteur', () => {
  test('admin : règles de validation', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.admin.email, TEST_ACCOUNTS.admin.password);
    await page.goto('/admin/regles');
    await expect(page.getByTestId('rules-admin-title')).toBeVisible();
    await expect(page.getByRole('button', { name: /nouvelle règle|nova regra/i })).toBeVisible();
    await waitForSpinnersGone(page);
    await expect(page.getByText(/MEDIAN_DEVIATION|Écart médiane|Desvio da mediana/i).first()).toBeVisible({
      timeout: 15_000,
    });
  });

  test('validateur : file d’attente', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.validator.email, TEST_ACCOUNTS.validator.password);
    await page.goto('/admin/validations');
    await expect(page.getByRole('heading', { name: /validation|validação/i })).toBeVisible();
  });

  test('collecteur : page de saisie', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.collector.email, TEST_ACCOUNTS.collector.password);
    await page.goto('/collecteur/saisie');
    await expect(page).toHaveURL(/\/collecteur\/saisie/);
  });
});
