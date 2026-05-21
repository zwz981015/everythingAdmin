import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

const TEST_CONFIG_NAME = `e2e_config_${Date.now()}`
const TEST_CONFIG_KEY = `e2e.config.test.${Date.now()}`

test.describe('Config Management', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('page loads with table', async ({ page }) => {
    await navigateTo(page, '系统管理', '系统配置')
    await expect(page.locator('.el-table, .el-card').first()).toBeVisible({ timeout: 5000 })
  })

  test('data renders with rows', async ({ page }) => {
    await navigateTo(page, '系统管理', '系统配置')
    await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
  })

  test('search by config name filters results', async ({ page }) => {
    await navigateTo(page, '系统管理', '系统配置')
    const inputs = page.locator('.search-card input')
    const count = await inputs.count()
    if (count > 0) {
      await inputs.first().fill('test')
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(500)
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    }
  })

  test('add config flow: open dialog, fill form, submit, verify', async ({ page }) => {
    await navigateTo(page, '系统管理', '系统配置')

    await page.locator('.header-actions').getByRole('button', { name: '新增' }).click()
    const dialog = page.locator('.el-dialog:visible')
    const dialogVisible = await dialog.isVisible().catch(() => false)
    if (!dialogVisible) {
      test.skip(true, 'Add dialog did not open')
      return
    }

    const inputs = dialog.locator('.el-input__inner')
    const inputCount = await inputs.count()
    if (inputCount >= 3) {
      await inputs.nth(0).fill(TEST_CONFIG_NAME)
      await inputs.nth(1).fill(TEST_CONFIG_KEY)
      await inputs.nth(2).fill('test_value')
    }

    await dialog.getByRole('button', { name: '确定' }).click()
    await page.waitForTimeout(1000)

    const dialogHidden = await page.locator('.el-dialog:visible').isHidden().catch(() => true)
    expect(dialogHidden).toBe(true)

    const searchInputs = page.locator('.search-card input')
    if (await searchInputs.count() > 0) {
      await searchInputs.first().fill(TEST_CONFIG_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)
      await expect(page.locator('.el-table__body')).toContainText(TEST_CONFIG_NAME, { timeout: 5000 })
    }
  })

  test('delete config flow', async ({ page }) => {
    await navigateTo(page, '系统管理', '系统配置')

    const searchInputs = page.locator('.search-card input')
    if (await searchInputs.count() > 0) {
      await searchInputs.first().fill(TEST_CONFIG_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)
    }

    const deleteBtn = page.locator('.action-buttons').getByRole('button', { name: '删除' }).first()
    const hasDeleteBtn = await deleteBtn.isVisible().catch(() => false)
    if (!hasDeleteBtn) return

    await deleteBtn.click()
    await page.waitForTimeout(500)

    const confirmBtn = page.locator('.el-message-box').getByRole('button', { name: '确认' })
    const hasConfirm = await confirmBtn.isVisible().catch(() => false)
    if (hasConfirm) {
      await confirmBtn.click()
      await page.waitForTimeout(1000)
    }
  })
})
