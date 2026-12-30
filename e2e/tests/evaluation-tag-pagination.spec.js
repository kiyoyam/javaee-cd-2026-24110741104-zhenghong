const { test, expect } = require('@playwright/test');
const { seedReceivedEvaluations } = require('../helpers/api');
const { loginUi, openReceivedTab } = require('../helpers/ui');

test('第 2 页点击标签云后回到第 1 页并显示匹配评价', async ({ page }) => {
  const data = await seedReceivedEvaluations(9);
  await loginUi(page, data.runner.username);
  await openReceivedTab(page);

  await expect(page.locator('.rec-item')).toHaveCount(8);
  const pagerNumbers = page.locator('.el-pager li.number');
  await expect(pagerNumbers.filter({ hasText: /^2$/ })).toBeVisible();
  await pagerNumbers.filter({ hasText: /^2$/ }).click();
  await page.waitForFunction(() => {
    const active = document.querySelector('.el-pager li.number.is-active');
    return active && active.textContent.trim() === '2';
  });
  await expect(page.locator('.rec-item')).toHaveCount(1);
  const page2Text = await page.locator('.rec-item').innerText();
  expect(data.page2Titles.some((title) => page2Text.includes(title))).toBe(true);
  expect(page2Text).not.toContain(data.filterTitle);

  await page.locator('.tag-cloud .tag-clickable').filter({ hasText: data.filterTag }).first().click();
  await expect(page.locator('.filter-bar')).toBeVisible();
  await expect(page.locator('.filter-bar')).toContainText(data.filterTag);
  await expect(page.locator('.rec-item')).toHaveCount(1);
  await expect(page.locator('.rec-item')).toContainText(data.filterTitle);
  await expect(page.locator('.el-empty')).toHaveCount(0);
});
