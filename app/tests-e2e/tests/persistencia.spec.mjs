import { test, expect } from '@playwright/test';

const ADMIN_USER = process.env.LOCKER_ADMIN_USER || 'encargado';
const ADMIN_PASS = process.env.LOCKER_ADMIN_PASSWORD || 'ClaveE2ESintetica#2026';

test('CP-CN-15 (browser): datos y saldos persisten tras reinicio del proceso Spring Boot', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Usuario').fill(ADMIN_USER);
  await page.getByLabel('Contraseña').fill(ADMIN_PASS);
  await page.getByRole('button', { name: 'Iniciar sesión' }).click();
  await expect(page).toHaveURL(/\/$/);

  await page.goto('/deudas');
  await expect(page.locator('tr', { hasText: 'EST-1002' }).first()).toContainText('60.00');
  await expect(page.locator('tr', { hasText: 'EST-1001' }).first()).toContainText('0.00');
  await expect(page.locator('tr', { hasText: 'EST-1003' }).first()).toContainText('0.00');
});
