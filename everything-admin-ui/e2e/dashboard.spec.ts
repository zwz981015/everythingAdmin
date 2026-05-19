import { test, expect } from '@playwright/test'
import { login } from './helpers/auth-helper'

test.describe('Dashboard', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('dashboard loads after login', async ({ page }) => {
    await page.goto('/dashboard')
    await expect(page.getByRole('heading', { name: '仪表盘' })).toBeVisible({ timeout: 10000 })
  })

  test('dashboard shows stat cards', async ({ page }) => {
    await page.goto('/dashboard')
    await expect(page.locator('.stat-card, [class*="stat"]').first()).toBeVisible({ timeout: 5000 })
  })

  test('mobile dashboard is responsive', async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 })
    await page.goto('/dashboard')
    await expect(page.getByRole('heading', { name: '仪表盘' })).toBeVisible({ timeout: 10000 })
  })
})
