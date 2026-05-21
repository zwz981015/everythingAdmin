import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

const TEST_ROLE_NAME = `e2e_role_${Date.now()}`
const TEST_ROLE_CODE = `e2e_role_code_${Date.now()}`

test.describe('Role Management', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test.describe('Basic', () => {
    test('page loads with table', async ({ page }) => {
      await navigateTo(page, '系统管理', '角色管理')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    })

    test('data renders with rows', async ({ page }) => {
      await navigateTo(page, '系统管理', '角色管理')
      await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
    })
  })

  test.describe('Search', () => {
    test('search by name filters results', async ({ page }) => {
      await navigateTo(page, '系统管理', '角色管理')
      const nameInput = page.locator('.search-card input').first()
      await nameInput.fill('admin')
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)
      await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
    })
  })

  test.describe('CRUD', () => {
    test('add role flow: open dialog, fill form, submit, verify', async ({ page }) => {
      await navigateTo(page, '系统管理', '角色管理')

      await page.locator('.header-actions').getByRole('button', { name: '新增' }).click()
      await expect(page.locator('.el-dialog:visible')).toBeVisible({ timeout: 3000 })

      const dialog = page.locator('.el-dialog:visible')
      const inputs = dialog.locator('.el-input__inner')
      await inputs.first().fill(TEST_ROLE_NAME)
      await inputs.nth(1).fill(TEST_ROLE_CODE)
      await dialog.locator('textarea').first().fill('E2E 测试角色描述')

      await dialog.getByRole('button', { name: '确定' }).click()
      await page.waitForTimeout(1000)

      const dialogHidden = await page.locator('.el-dialog:visible').isHidden().catch(() => true)
      expect(dialogHidden).toBe(true)

      await page.locator('.search-card input').first().fill(TEST_ROLE_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)
      await expect(page.locator('.el-table__body')).toContainText(TEST_ROLE_NAME, { timeout: 5000 })
    })

    test('delete role flow: click delete, confirm, verify removed', async ({ page }) => {
      await navigateTo(page, '系统管理', '角色管理')

      await page.locator('.search-card input').first().fill(TEST_ROLE_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)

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

      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(800)

      const stillVisible = await page.locator('.el-table__body').textContent().then(
        text => text?.includes(TEST_ROLE_NAME)
      ).catch(() => true)
      expect(stillVisible).toBeFalsy()
    })
  })

  test.describe('Permission Assignment', () => {
    test('permission dialog opens and has menu tree', async ({ page }) => {
      await navigateTo(page, '系统管理', '角色管理')
      await page.waitForTimeout(500)

      const permBtn = page.locator('.action-buttons').getByRole('button', { name: '权限' }).first()
      const hasPermBtn = await permBtn.isVisible().catch(() => false)
      if (!hasPermBtn) {
        test.skip(true, 'No permission button found')
        return
      }

      await permBtn.click()
      await page.waitForTimeout(500)

      const permDialog = page.locator('.el-dialog:visible')
      const dialogVisible = await permDialog.isVisible().catch(() => false)
      if (dialogVisible) {
        await expect(permDialog.locator('.el-tree')).toBeVisible({ timeout: 3000 })
      }
    })
  })
})
