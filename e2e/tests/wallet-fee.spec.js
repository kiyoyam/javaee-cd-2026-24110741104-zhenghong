const { test, expect } = require('@playwright/test');
const { register, recharge } = require('../helpers/api');
const { loginUi } = require('../helpers/ui');

test('提现弹窗按 1%（最低 1 元）内扣并实时预览到账金额', async ({ page }) => {
  const runner = await register('RUNNER', 'r3ui');
  await recharge(runner.token, 600);
  await loginUi(page, runner.username);

  await page.goto('/wallet', { waitUntil: 'networkidle' });
  await page.getByRole('button', { name: '提现', exact: true }).click();
  const dialog = page.locator('.el-dialog').filter({ hasText: '申请提现' });
  await expect(dialog).toBeVisible();

  let text = (await dialog.innerText()).replace(/\s+/g, ' ');
  expect(text).toContain('手续费 ¥1.00');
  expect(text).toContain('预计到账 ¥9.00');
  expect(text).toContain('最低 1.00 元');

  const input = dialog.locator('input').first();
  await input.fill('200');
  await input.press('Tab');
  await expect
    .poll(async () => (await dialog.innerText()).replace(/\s+/g, ' '))
    .toContain('手续费 ¥2.00');
  text = (await dialog.innerText()).replace(/\s+/g, ' ');
  expect(text).toContain('预计到账 ¥198.00');
});
