import { test, expect } from '@playwright/test'
import { login, navigateTo } from './helpers/auth-helper'

test.describe('Menu Management', () => {
  test.beforeEach(async ({ page }) => {
    await login(page)
  })

  test('page loads with table', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await expect(page.locator('.el-table, .el-tree').first()).toBeVisible({ timeout: 5000 })
  })

  test('tree table renders with rows', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await expect(page.locator('.el-table__body tr').first()).toBeVisible({ timeout: 5000 })
  })

  test('add menu dialog opens', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await page.waitForTimeout(500)
    await page.locator('.header-actions').getByRole('button', { name: '新增' }).click()
    await page.waitForTimeout(500)
    const dialog = page.locator('.el-dialog:visible')
    const dialogVisible = await dialog.isVisible().catch(() => false)
    expect(dialogVisible).toBe(true)
  })

  test('add menu dialog has type radio group', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await page.waitForTimeout(500)
    await page.locator('.header-actions').getByRole('button', { name: '新增' }).click()
    await expect(page.locator('.el-dialog:visible')).toBeVisible({ timeout: 3000 })
    const dialog = page.locator('.el-dialog:visible')
    const radioGroup = dialog.locator('.el-radio-group').first()
    const hasRadio = await radioGroup.isVisible().catch(() => false)
    expect(hasRadio).toBe(true)
  })

  test('edit menu via action button', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await page.waitForTimeout(500)
    const editBtn = page.locator('.action-buttons').getByRole('button', { name: '编辑' }).first()
    const hasEdit = await editBtn.isVisible().catch(() => false)
    if (!hasEdit) { test.skip(true, 'No edit button found'); return }
    await editBtn.click()
    await page.waitForTimeout(500)
    const dialog = page.locator('.el-dialog:visible')
    const dialogVisible = await dialog.isVisible().catch(() => false)
    expect(dialogVisible).toBe(true)
  })

  test('delete menu shows confirmation', async ({ page }) => {
    await navigateTo(page, '系统管理', '菜单管理')
    await page.waitForTimeout(500)
    const deleteBtn = page.locator('.action-buttons').getByRole('button', { name: '删除' }).first()
    const hasDelete = await deleteBtn.isVisible().catch(() => false)
    if (!hasDelete) { test.skip(true, 'No delete button found'); return }
    await deleteBtn.click()
    await page.waitForTimeout(500)
    const msgBox = page.locator('.el-message-box')
    const hasMsgBox = await msgBox.isVisible().catch(() => false)
    expect(hasMsgBox).toBe(true)
  })
})
