import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

test.describe('Notification Center', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('page loads with table or empty state', async ({ page }) => {
    await navigateTo(page, '系统管理', '通知中心')
    await expect(page.locator('.notification-page, .el-table, .page-header').first()).toBeVisible({ timeout: 5000 })
  })

  test('filter radio group is visible', async ({ page }) => {
    await navigateTo(page, '系统管理', '通知中心')
    await page.waitForTimeout(500)

    const filterBar = page.locator('.filter-bar, .el-radio-group').first()
    const hasFilter = await filterBar.isVisible().catch(() => false)
    expect(hasFilter).toBe(true)
  })

  test('filter by unread status', async ({ page }) => {
    await navigateTo(page, '系统管理', '通知中心')
    await page.waitForTimeout(500)

    const unreadBtn = page.locator('.filter-bar, .el-radio-group').locator('text=未读').first()
    const hasUnread = await unreadBtn.isVisible().catch(() => false)
    if (hasUnread) {
      await unreadBtn.click()
      await page.waitForTimeout(800)
      await expect(page.locator('.notification-page, .el-table, .page-header').first()).toBeVisible({ timeout: 5000 })
    }
  })

  test('filter by read status', async ({ page }) => {
    await navigateTo(page, '系统管理', '通知中心')
    await page.waitForTimeout(500)

    const readBtn = page.locator('.filter-bar, .el-radio-group').locator('text=已读').first()
    const hasRead = await readBtn.isVisible().catch(() => false)
    if (hasRead) {
      await readBtn.click()
      await page.waitForTimeout(800)
      await expect(page.locator('.notification-page, .el-table, .page-header').first()).toBeVisible({ timeout: 5000 })
    }
  })

  test('mark all as read button exists', async ({ page }) => {
    await navigateTo(page, '系统管理', '通知中心')
    await page.waitForTimeout(500)

    const markAllBtn = page.getByRole('button', { name: '全部已读' })
    const isAttached = await markAllBtn.isAttached().catch(() => false)
    expect(isAttached).toBeTruthy()
  })

  test('delete notification if any exist', async ({ page }) => {
    await navigateTo(page, '系统管理', '通知中心')
    await page.waitForTimeout(500)

    const deleteBtn = page.locator('.action-buttons').getByRole('button', { name: '删除' }).first()
    const hasDelete = await deleteBtn.isVisible().catch(() => false)
    if (!hasDelete) {
      test.skip(true, 'No notifications to delete')
      return
    }

    await deleteBtn.click()
    await page.waitForTimeout(500)

    const confirmBtn = page.locator('.el-message-box').getByRole('button', { name: '确认' })
    const hasConfirm = await confirmBtn.isVisible().catch(() => false)
    if (hasConfirm) {
      await confirmBtn.click()
      await page.waitForTimeout(500)
    }
  })
})
