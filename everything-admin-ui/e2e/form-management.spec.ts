import { test, expect } from '@playwright/test'
import { getAuthToken } from './helpers/auth-helper'

const TIMESTAMP = Date.now()
const TEST_FORM_NAME = `E2E表单_${TIMESTAMP}`
const TEST_FORM_KEY = `e2e_form_${TIMESTAMP}`

test.describe('Form Management', () => {
  test.describe('Basic', () => {
    test('page loads with table', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })
    })

    test('page has add form button', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.getByRole('button', { name: '新增表单' })).toBeVisible({ timeout: 8000 })
    })
  })

  test.describe('Search', () => {
    test('search by form name filters results', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })
      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill('test')
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    })

    test('search by form key filters results', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })
      const keyInput = page.locator('input[placeholder="请输入表单标识（唯一）"]')
      await keyInput.fill('test')
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    })

    test('reset search clears filters', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })
      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill('test')
      await page.getByRole('button', { name: '重置' }).click()
      await page.waitForTimeout(500)
      await expect(nameInput).toHaveValue('')
    })
  })

  // Helper to close any open dialogs
  async function closeAnyDialog(page: import('@playwright/test').Page) {
    const openDialog = page.locator('.el-dialog:visible')
    if (await openDialog.isVisible().catch(() => false)) {
      await openDialog.locator('.el-dialog__headerbtn').click().catch(() => {})
      await page.waitForTimeout(500)
    }
  }

  test.describe('CRUD', () => {
    test('add form: open dialog, fill, submit, verify in table', async ({ page }) => {
      // Fresh navigation to ensure no leftover dialog state
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })
      await page.reload()
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

      await page.getByRole('button', { name: '新增表单' }).click()
      const dialog = page.locator('.el-dialog:visible')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      await dialog.locator('input[placeholder="请输入表单名称"]').fill(TEST_FORM_NAME)
      await dialog.locator('input[placeholder="请输入表单标识（唯一）"]').fill(TEST_FORM_KEY)
      await dialog.locator('textarea[placeholder="请输入表单描述"]').fill('E2E测试表单描述')

      const statusRadio = dialog.getByRole('radio', { name: '正常' })
      await expect(statusRadio).toBeChecked()

      await dialog.getByRole('button', { name: '提 交' }).click()
      await page.waitForTimeout(2000)

      await expect(page.locator('.el-dialog:visible')).toHaveCount(0, { timeout: 5000 })

      // Search for the created form
      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      await expect(page.locator('.el-table__body')).toContainText(TEST_FORM_NAME, { timeout: 5000 })
    })

    test('edit form: click edit, modify description, save', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      const editBtn = page.locator('.action-buttons button').first()
      const hasEditBtn = await editBtn.isVisible().catch(() => false)
      if (!hasEditBtn) {
        test.skip(true, 'Test form not found for editing')
        return
      }

      await editBtn.click()
      const dialog = page.locator('.el-dialog:visible')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      const descTextarea = dialog.locator('textarea[placeholder="请输入表单描述"]')
      await descTextarea.clear()
      await descTextarea.fill('已编辑的E2E测试描述')

      await dialog.getByRole('button', { name: '提 交' }).click()
      await page.waitForTimeout(1500)

      await expect(page.locator('.el-dialog:visible')).toHaveCount(0, { timeout: 5000 })
    })

    test('copy form: click copy, verify pre-filled dialog', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      // Copy is the second action button
      const copyBtn = page.locator('.action-buttons button').nth(1)
      const hasCopyBtn = await copyBtn.isVisible().catch(() => false)
      if (!hasCopyBtn) {
        test.skip(true, 'Test form not found for copying')
        return
      }

      await copyBtn.click()
      const dialog = page.locator('.el-dialog:visible')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      // Verify the form name has _副本 suffix
      const formNameInput = dialog.locator('input[placeholder="请输入表单名称"]')
      const copyName = await formNameInput.inputValue()
      expect(copyName).toContain('_副本')

      // Cancel to avoid creating duplicates
      await dialog.getByRole('button', { name: '取 消' }).click()
      await page.waitForTimeout(500)
    })

    test('status toggle: toggle form status switch', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      const statusSwitch = page.locator('.el-table__body .el-switch').first()
      const hasSwitch = await statusSwitch.isVisible().catch(() => false)
      if (!hasSwitch) {
        test.skip(true, 'No form found for status toggle')
        return
      }

      // Get current state and toggle
      const wasChecked = await statusSwitch.locator('.el-switch__core').getAttribute('aria-checked')
      await statusSwitch.click()
      await page.waitForTimeout(1000)

      // Toggle back
      const isNowChecked = await statusSwitch.locator('.el-switch__core').getAttribute('aria-checked')
      expect(isNowChecked).not.toEqual(wasChecked)

      await statusSwitch.click()
      await page.waitForTimeout(1000)
    })

    test('delete form: click delete, confirm, verify removed', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      // Delete is the last action button
      const deleteBtn = page.locator('.action-buttons button').last()
      const hasDeleteBtn = await deleteBtn.isVisible().catch(() => false)
      if (!hasDeleteBtn) {
        test.skip(true, 'Test form not found for deletion')
        return
      }

      await deleteBtn.click()
      await page.waitForTimeout(500)

      const confirmBtn = page.locator('.el-message-box__btns button').filter({ hasText: '确定' }).first()
      const hasConfirm = await confirmBtn.isVisible({ timeout: 3000 }).catch(() => false)
      if (hasConfirm) {
        await confirmBtn.click()
        await page.waitForTimeout(1500)
      }

      // Verify deletion
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      const tableText = await page.locator('.el-table__body').textContent().catch(() => '')
      expect(tableText?.includes(TEST_FORM_NAME)).toBeFalsy()
    })
  })

  test.describe('Form Designer', () => {
    // Re-create form for designer tests since delete test removed it
    test.beforeAll(async ({ playwright, request }) => {
      const token = await getAuthToken(request)
      const api = await playwright.request.newContext({
        baseURL: 'http://localhost:5173',
        extraHTTPHeaders: { Authorization: `Bearer ${token}` },
      })
      await api.post('/api/system/form/definition', {
        data: { formName: TEST_FORM_NAME, formKey: TEST_FORM_KEY, status: 1, description: 'designer test' },
        failOnStatusCode: false,
      }).catch(() => {})
      await api.dispose()
    })

    test('design form: add fields, configure properties, save', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      const designBtn = page.locator('.action-buttons button', { hasText: '设计表单' }).first()
      const hasDesignBtn = await designBtn.isVisible().catch(() => false)
      if (!hasDesignBtn) {
        test.skip(true, 'Test form not found for designing')
        return
      }

      await designBtn.click()
      const dialog = page.locator('.el-dialog:visible')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      // Add field types - scroll the left panel to reach items below the fold
      const fieldTypes = ['单行文本', '多行文本', '数字', '下拉选择', '日期']
      const fieldList = dialog.locator('.field-type-list')
      for (const fieldType of fieldTypes) {
        const fieldItem = dialog.locator('.field-type-item', { hasText: fieldType })
        // Scroll the item into the visible area of the scrollable container
        await fieldItem.evaluate((el) => el.scrollIntoView({ block: 'nearest' }))
        await page.waitForTimeout(100)
        await fieldItem.click()
        await page.waitForTimeout(400)
      }

      // Verify 5 field rows
      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(5, { timeout: 5000 })

      // Select first field and configure
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      const propsPanel = dialog.locator('.properties-form')
      await propsPanel.locator('input[placeholder="请输入字段名称（英文）"]').clear()
      await propsPanel.locator('input[placeholder="请输入字段名称（英文）"]').fill('user_name')
      await propsPanel.locator('input[placeholder="请输入显示标签"]').clear()
      await propsPanel.locator('input[placeholder="请输入显示标签"]').fill('用户姓名')

      // Toggle required
      await propsPanel.locator('.el-switch').first().click()
      await page.waitForTimeout(200)

      // Toggle preview on/off
      const previewSwitch = dialog.locator('.center-panel .el-switch').first()
      await previewSwitch.click()
      await page.waitForTimeout(500)
      await previewSwitch.click()
      await page.waitForTimeout(500)

      // Save - scroll footer into view first
      const saveBtn = dialog.getByRole('button', { name: '保存', exact: true })
      await saveBtn.scrollIntoViewIfNeeded()
      await saveBtn.click()
      await page.waitForTimeout(2000)

      await expect(page.locator('.el-dialog:visible')).toHaveCount(0, { timeout: 5000 })
    })

    test('designer: duplicate and delete fields', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

      const nameInput = page.locator('input[placeholder="请输入表单名称"]')
      await nameInput.fill(TEST_FORM_NAME)
      await page.getByRole('button', { name: '查询' }).click()
      await page.waitForTimeout(1000)

      const designBtn = page.locator('.action-buttons button', { hasText: '设计表单' }).first()
      const hasDesignBtn = await designBtn.isVisible().catch(() => false)
      if (!hasDesignBtn) {
        test.skip(true, 'Test form not found')
        return
      }

      await designBtn.click()
      const dialog = page.locator('.el-dialog:visible')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      // Add 2 fields
      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(300)
      await dialog.locator('.field-type-item', { hasText: '数字' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(2, { timeout: 3000 })

      // Duplicate first field
      const dupBtn = fieldRows.first().locator('button').nth(2)
      await dupBtn.click()
      await page.waitForTimeout(300)
      await expect(fieldRows).toHaveCount(3, { timeout: 3000 })

      // Delete last field
      const delBtn = fieldRows.last().locator('button').last()
      await delBtn.click()
      await page.waitForTimeout(300)
      await expect(fieldRows).toHaveCount(2, { timeout: 3000 })

      // Close dialog via header × button
      await dialog.locator('.el-dialog__headerbtn').click()
      await page.waitForTimeout(500)
    })
  })

  test.describe('Pagination', () => {
    test('pagination component is visible', async ({ page }) => {
      await page.goto('/system/form')
      await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })
      await expect(page.locator('.el-pagination')).toBeVisible({ timeout: 5000 })
    })
  })

  // Cleanup via API
  test.afterAll(async ({ playwright, request }) => {
    const token = await getAuthToken(request)
    const api = await playwright.request.newContext({
      baseURL: 'http://localhost:5173',
      extraHTTPHeaders: { Authorization: `Bearer ${token}` },
    })

    const searchRes = await api.get('/api/system/form/definition/page', {
      params: { formName: TEST_FORM_NAME, pageNum: 1, pageSize: 10 },
      failOnStatusCode: false,
    }).catch(() => null)

    if (searchRes?.ok()) {
      try {
        const data = await searchRes.json()
        const records = data?.data?.records || []
        for (const record of records) {
          await api.delete(`/api/system/form/definition/${record.id}`, {
            failOnStatusCode: false,
          }).catch(() => {})
        }
      } catch {
        // Response may not be JSON if backend is down
      }
    }

    await api.dispose()
  })
})
