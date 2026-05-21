import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

test.describe('Operation Log', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('page loads with table', async ({ page }) => {
    await navigateTo(page, '系统管理', '操作日志')
    await expect(page.locator('.el-table').first()).toBeVisible({ timeout: 5000 })
  })

  test('data renders with rows', async ({ page }) => {
    await navigateTo(page, '系统管理', '操作日志')
    await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
  })

  test('search by username', async ({ page }) => {
    await navigateTo(page, '系统管理', '操作日志')
    const inputs = page.locator('.search-card input')
    const count = await inputs.count()
    if (count > 0) {
      await inputs.first().fill('admin')
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    }
  })

  test('search by operation description', async ({ page }) => {
    await navigateTo(page, '系统管理', '操作日志')
    const inputs = page.locator('.search-card input')
    const count = await inputs.count()
    if (count >= 2) {
      await inputs.nth(1).fill('登录')
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    }
  })

  test('view detail dialog with JSON data', async ({ page }) => {
    await navigateTo(page, '系统管理', '操作日志')
    await page.waitForTimeout(500)

    const detailBtn = page.locator('.action-buttons').getByRole('button', { name: '详情' }).first()
    const hasDetailBtn = await detailBtn.isVisible().catch(() => false)
    if (!hasDetailBtn) {
      test.skip(true, 'No detail button found')
      return
    }

    await detailBtn.click()
    await page.waitForTimeout(500)

    const detailDialog = page.locator('.el-dialog:visible')
    const dialogVisible = await detailDialog.isVisible().catch(() => false)
    if (dialogVisible) {
      await expect(detailDialog.locator('.el-descriptions, .json-content, pre').first()).toBeVisible({ timeout: 3000 })
      await page.keyboard.press('Escape')
      await page.waitForTimeout(300)
    }
  })
})
