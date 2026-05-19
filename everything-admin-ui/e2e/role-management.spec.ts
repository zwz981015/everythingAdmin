import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

test.describe('Role Management', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('page loads', async ({ page }) => {
    await navigateTo(page, '系统管理', '角色管理')
    await expect(page.locator('table, .el-table').first()).toBeVisible({ timeout: 5000 })
  })

  test('data renders', async ({ page }) => {
    await navigateTo(page, '系统管理', '角色管理')
    await expect(page.locator('table tbody tr, .el-table__body tr').first()).toBeVisible({ timeout: 5000 })
  })
})
