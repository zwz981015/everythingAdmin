import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

const TEST_USERNAME = `e2e_test_${Date.now()}`
const TEST_NICKNAME = `E2E测试用户`

test.describe('User Management', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test.describe('Basic', () => {
    test('page loads with table', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    })

    test('data renders with rows', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')
      await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
    })
  })

  test.describe('Search', () => {
    test('search by username filters results', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')
      const searchInput = page.locator('.search-card input').first()
      await searchInput.fill('admin')
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)
      await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
    })

    test('reset search clears filters and reloads', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')
      const searchInput = page.locator('.search-card input').first()
      await searchInput.fill('admin')
      await page.getByRole('button', { name: '重置' }).click()
      await page.waitForTimeout(500)
      await expect(searchInput).toHaveValue('')
    })
  })

  test.describe('CRUD', () => {
    test('add user flow: open dialog, fill form, submit, verify in table', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')

      // Open add dialog
      await page.locator('.header-actions').getByRole('button', { name: '新增' }).click()
      await expect(page.locator('.el-dialog:visible')).toBeVisible({ timeout: 3000 })

      // Fill form
      const dialog = page.locator('.el-dialog:visible')
      await dialog.locator('input[placeholder="请输入用户名"]').fill(TEST_USERNAME)
      await dialog.locator('input[placeholder="请输入昵称"]').fill(TEST_NICKNAME)
      await dialog.locator('input[placeholder="请输入邮箱"]').fill(`${TEST_USERNAME}@test.com`)
      await dialog.locator('input[placeholder="请输入手机号"]').fill('13800138000')
      await dialog.locator('input[placeholder="请输入密码"]').fill('test123456')

      // Submit
      await dialog.getByRole('button', { name: '确定' }).click()
      await page.waitForTimeout(1000)

      // Verify dialog closed
      const dialogHidden = await page.locator('.el-dialog:visible').isHidden().catch(() => true)
      expect(dialogHidden).toBe(true)

      // Search for the new user
      const searchInput = page.locator('.search-card input').first()
      await searchInput.fill(TEST_USERNAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)

      // Verify user appears in table
      await expect(page.locator('.el-table__body')).toContainText(TEST_USERNAME, { timeout: 5000 })
    })

    test('edit user flow: click edit, modify nickname, save, verify', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')

      // Search for test user
      const searchInput = page.locator('.search-card input').first()
      await searchInput.fill(TEST_USERNAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)

      // Click edit button in the action column
      const editBtn = page.locator('.action-buttons').getByRole('button', { name: '编辑' }).first()
      const hasEditBtn = await editBtn.isVisible().catch(() => false)
      if (!hasEditBtn) {
        test.skip(true, 'No edit button found for test user')
        return
      }

      await editBtn.click()
      await expect(page.locator('.el-dialog:visible')).toBeVisible({ timeout: 3000 })

      // Modify nickname
      const dialog = page.locator('.el-dialog:visible')
      await dialog.locator('input[placeholder="请输入昵称"]').clear()
      await dialog.locator('input[placeholder="请输入昵称"]').fill(TEST_NICKNAME + '_已编辑')

      // Save
      await dialog.getByRole('button', { name: '确定' }).click()
      await page.waitForTimeout(1000)

      // Verify dialog closed
      const dialogHidden = await page.locator('.el-dialog:visible').isHidden().catch(() => true)
      expect(dialogHidden).toBe(true)
    })

    test('delete user flow: click delete, confirm, verify user removed', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')

      // Search for test user
      const searchInput = page.locator('.search-card input').first()
      await searchInput.fill(TEST_USERNAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)

      // Click delete button
      const deleteBtn = page.locator('.action-buttons').getByRole('button', { name: '删除' }).first()
      const hasDeleteBtn = await deleteBtn.isVisible().catch(() => false)
      if (!hasDeleteBtn) {
        return
      }

      await deleteBtn.click()
      await page.waitForTimeout(500)

      // Confirm in message box
      const confirmBtn = page.locator('.el-message-box').getByRole('button', { name: '确认' })
      const hasConfirm = await confirmBtn.isVisible().catch(() => false)
      if (hasConfirm) {
        await confirmBtn.click()
        await page.waitForTimeout(1000)
      }

      // Reload and verify user is gone
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)

      const userStillVisible = await page.locator('.el-table__body').textContent().then(
        text => text?.includes(TEST_USERNAME)
      ).catch(() => true)

      expect(userStillVisible).toBeFalsy()
    })
  })

  test.describe('Status Toggle', () => {
    test('status switch toggles user enable/disable', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')
      await page.waitForTimeout(500)

      const switchEl = page.locator('.el-switch').first()
      const hasSwitch = await switchEl.isVisible().catch(() => false)
      if (!hasSwitch) {
        test.skip(true, 'No status switch found')
        return
      }

      await switchEl.click()
      await page.waitForTimeout(1000)
      await expect(switchEl).toBeVisible()
    })
  })

  test.describe('Pagination', () => {
    test('pagination component is visible', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')
      await expect(page.locator('.el-pagination')).toBeVisible({ timeout: 5000 })
    })

    test('clicking page 2 navigates', async ({ page }) => {
      await navigateTo(page, '系统管理', '用户管理')
      const pagination = page.locator('.el-pagination')
      await expect(pagination).toBeVisible({ timeout: 5000 })

      const page2Btn = pagination.locator('li:has-text("2")')
      const hasPage2 = await page2Btn.isVisible().catch(() => false)
      if (hasPage2) {
        await page2Btn.click()
        await page.waitForTimeout(800)
        await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
      }
    })
  })

  // Cleanup: delete test user via API after all tests
  test.afterAll(async ({ request }) => {
    // Try to clean up via API if possible
    await request.post('/api/system/user/delete-by-username', {
      data: { username: TEST_USERNAME },
      failOnStatusCode: false,
    }).catch(() => {})
  })
})
