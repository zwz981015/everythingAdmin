import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

test.describe('Menu Management', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('page loads', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await expect(page.locator('table, .el-table, .el-tree').first()).toBeVisible({ timeout: 5000 })
  })

  test('table renders', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await expect(page.locator('table, .el-table').first()).toBeVisible({ timeout: 5000 })
  })
})
