import { test, expect } from '@playwright/test'
import { login } from './helpers/auth-helper'

test.describe('Profile', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('page loads', async ({ page }) => {
    await page.goto('/profile')
    await expect(page.locator('.el-form, form, .el-card').first()).toBeVisible({ timeout: 5000 })
  })

  test('shows user info section', async ({ page }) => {
    await page.goto('/profile')
    await expect(page.locator('.el-descriptions, .el-form, .el-card').first()).toBeVisible({ timeout: 5000 })
  })
})
