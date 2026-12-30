const { expect } = require('@playwright/test');
const { USER_PASSWORD } = require('./api');

async function loginUi(page, username, password = USER_PASSWORD) {
  await page.goto('/login', { waitUntil: 'networkidle' });
  await page.getByPlaceholder('请输入账号').fill(username);
  await page.getByPlaceholder('请输入密码').fill(password);
  await page.getByRole('button', { name: /登\s*录/ }).click();
  await page.waitForURL('**/tasks', { timeout: 15000 });
}

async function openReceivedTab(page) {
  await page.goto('/evaluations', { waitUntil: 'networkidle' });
  await page.getByRole('tab', { name: /我收到的/ }).click();
  await expect(page.locator('.rec-item').first()).toBeVisible();
}

module.exports = { loginUi, openReceivedTab };
