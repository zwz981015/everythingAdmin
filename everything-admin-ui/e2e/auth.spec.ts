import { test, expect } from '@playwright/test'
import { login, logout } from './helpers/auth-helper'

test.describe('Authentication', () => {
  test('redirects to login when unauthenticated', async ({ page }) => {
    await page.goto('/dashboard')
    await expect(page).toHaveURL(/\/login/)
  })

  test('login with valid credentials', async ({ page }) => {
    await login(page)
    await expect(page).toHaveURL(/\/dashboard/)
    await expect(page.getByRole('heading', { name: '仪表盘' })).toBeVisible({ timeout: 5000 })
  })

  test('login with invalid credentials shows error', async ({ page }) => {
    await page.goto('/login')
    await page.getByRole('textbox', { name: '请输入用户名' }).fill('wronguser')
    await page.getByRole('textbox', { name: '请输入密码' }).fill('wrongpassword')
    await page.getByRole('button', { name: '登 录' }).click()
    await expect(page.locator('.el-message--error, .el-notification')).toBeVisible({ timeout: 5000 })
  })

  test('logout redirects to login', async ({ page }) => {
    await login(page)
    await logout(page)
    await expect(page).toHaveURL(/\/login/)
  })

  test('login page renders all elements', async ({ page }) => {
    await page.goto('/login')
    await expect(page.getByRole('textbox', { name: '请输入用户名' })).toBeVisible()
    await expect(page.getByRole('button', { name: '登 录' })).toBeVisible()
  })
})
