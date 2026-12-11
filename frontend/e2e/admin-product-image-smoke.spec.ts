// ============================================================
// Fichier : frontend/e2e/admin-product-image-smoke.spec.ts
// Étape   : Produit + image – smoke admin
// Statut  : DEFER — nécessite V18 (image_url) + rebuild backend/frontend Docker
// ============================================================
import { test, expect } from '@playwright/test';
import { login, TEST_ACCOUNTS, waitForSpinnersGone } from './helpers';

/**
 * DEFER: stack Docker actuelle = Flyway jusqu’à V17 (pas de colonne products.image_url).
 * Prérequis avant exécution :
 * 1. Rebuild backend pour appliquer V18__add_product_image_url
 * 2. Rebuild frontend avec ProductImageUploadField
 * 3. docker compose up -d --build backend frontend
 *
 * Smoke attendu une fois prêt :
 * - login ADMIN → /admin/produits
 * - ouvrir « nouveau produit »
 * - champ image (choose file) visible
 * - upload JPEG → URL /uploads/products/ renseignée
 */
test.describe.skip('DEFER – admin produit + image catalogue', () => {
  test('admin peut uploader une image produit dans le formulaire', async ({ page }) => {
    await login(page, TEST_ACCOUNTS.admin.email, TEST_ACCOUNTS.admin.password);
    await page.goto('/admin/produits');
    await waitForSpinnersGone(page);

    await page.getByRole('button', { name: /nouveau|novo|new/i }).click();
    await expect(page.getByText(/image|imagem/i).first()).toBeVisible({ timeout: 10_000 });

    // Input file masqué (sr-only) — déclenché via bouton « choisir »
    const fileInput = page.locator('input[type="file"][accept*="image/jpeg"]');
    await expect(fileInput).toHaveCount(1);

    // Fixture minimale JPEG (magic bytes) — à brancher quand V18 est live
    // await fileInput.setInputFiles({ name: 'smoke.jpg', mimeType: 'image/jpeg', buffer: ... });
  });
});
