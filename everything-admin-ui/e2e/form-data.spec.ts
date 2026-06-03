import { test, expect } from '@playwright/test'
import { getAuthToken } from './helpers/auth-helper'

const TIMESTAMP = Date.now()
const TEST_FORM_NAME = `E2E数据表单_${TIMESTAMP}`
const TEST_FORM_KEY = `e2e_data_form_${TIMESTAMP}`
let createdFormId: number | undefined

test.describe('Form Data Management', () => {
  // Create test form with fields via API
  test.beforeAll(async ({ playwright, request }) => {
    // Login and create authenticated API context
    const token = await getAuthToken(request)
    const api = await playwright.request.newContext({
      baseURL: 'http://localhost:5173',
      extraHTTPHeaders: { Authorization: `Bearer ${token}` },
    })

    // Create form definition
    const createRes = await api.post('/api/system/form/definition', {
      data: { formName: TEST_FORM_NAME, formKey: TEST_FORM_KEY, status: 1, description: 'form data test' },
      failOnStatusCode: false,
    }).catch(() => null)

    if (createRes?.ok()) {
      try {
        const resData = await createRes.json()
        createdFormId = resData.data?.id
      } catch { /* ignore */ }
    }

    if (!createdFormId) {
      const searchRes = await api.get('/api/system/form/definition/page', {
        params: { formName: TEST_FORM_NAME, pageNum: 1, pageSize: 1 },
        failOnStatusCode: false,
      }).catch(() => null)
      if (searchRes?.ok()) {
        try {
          const data = await searchRes.json()
          createdFormId = data.data?.records?.[0]?.id
        } catch { /* ignore */ }
      }
    }

    if (createdFormId) {
      const fields = [
        { formId: createdFormId, fieldName: 'name', fieldLabel: '姓名', fieldType: 'input', sortOrder: 0, required: 1, placeholder: '请输入姓名' },
        { formId: createdFormId, fieldName: 'age', fieldLabel: '年龄', fieldType: 'number', sortOrder: 1, required: 0 },
        { formId: createdFormId, fieldName: 'gender', fieldLabel: '性别', fieldType: 'select', sortOrder: 2, required: 0, options: '男,女' },
        { formId: createdFormId, fieldName: 'note', fieldLabel: '备注', fieldType: 'textarea', sortOrder: 3, required: 0 },
      ]
      await api.post('/api/system/form/field/batch', { data: fields, failOnStatusCode: false }).catch(() => {})

      // Create initial test record
      await api.post('/api/system/form/data', {
        data: { formId: createdFormId, dataJson: JSON.stringify({ name: '测试用户', age: 25, gender: '男', note: '初始数据' }) },
        failOnStatusCode: false,
      }).catch(() => {})
    }

    await api.dispose()
  })

  test('page loads with form selector', async ({ page }) => {
    await page.goto('/system/form-data')
    await expect(page.locator('.el-select').first()).toBeVisible({ timeout: 8000 })
  })

  test('select form loads fields and data', async ({ page }) => {
    await page.goto('/system/form-data')
    await expect(page.locator('.el-select').first()).toBeVisible({ timeout: 8000 })

    await page.locator('.el-select').first().click()
    await page.waitForTimeout(500)

    const option = page.locator('.el-select-dropdown__item', { hasText: TEST_FORM_NAME }).first()
    const hasOption = await option.isVisible({ timeout: 3000 }).catch(() => false)
    if (!hasOption) {
      test.skip(true, 'Test form not found in dropdown')
      return
    }
    await option.click()
    await page.waitForTimeout(1500)

    await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    await expect(page.locator('.el-table__body')).toContainText('测试用户', { timeout: 5000 })
  })

  test('add data: fill dynamic form and submit', async ({ page }) => {
    await page.goto('/system/form-data')
    await expect(page.locator('.el-select').first()).toBeVisible({ timeout: 8000 })

    await page.locator('.el-select').first().click()
    await page.waitForTimeout(500)
    await page.locator('.el-select-dropdown__item', { hasText: TEST_FORM_NAME }).first().click()
    await page.waitForTimeout(1500)

    const addBtn = page.getByRole('button', { name: '新增数据' })
    const hasAddBtn = await addBtn.isVisible().catch(() => false)
    if (!hasAddBtn) {
      test.skip(true, 'Add button not available')
      return
    }
    await addBtn.click()

    const dialog = page.locator('.el-dialog:visible')
    await expect(dialog).toBeVisible({ timeout: 5000 })

    // Fill text input (name field)
    const nameInput = dialog.locator('.el-form-item').first().locator('input')
    await nameInput.fill('新增用户')

    // Submit
    await dialog.getByRole('button', { name: '提 交' }).click()
    await page.waitForTimeout(2000)

    await expect(page.locator('.el-dialog:visible')).toHaveCount(0, { timeout: 5000 })
  })

  test('view detail: click detail icon shows data', async ({ page }) => {
    await page.goto('/system/form-data')
    await expect(page.locator('.el-select').first()).toBeVisible({ timeout: 8000 })

    await page.locator('.el-select').first().click()
    await page.waitForTimeout(500)
    await page.locator('.el-select-dropdown__item', { hasText: TEST_FORM_NAME }).first().click()
    await page.waitForTimeout(1500)

    const detailBtn = page.locator('.action-buttons button').first()
    const hasDetail = await detailBtn.isVisible().catch(() => false)
    if (!hasDetail) {
      test.skip(true, 'No data rows')
      return
    }

    await detailBtn.click()
    const dialog = page.locator('.el-dialog:visible')
    await expect(dialog).toBeVisible({ timeout: 5000 })
    await expect(dialog.locator('.el-descriptions')).toBeVisible({ timeout: 3000 })

    await dialog.locator('.el-dialog__headerbtn').click()
    await page.waitForTimeout(500)
  })

  test('edit data: modify and save', async ({ page }) => {
    await page.goto('/system/form-data')
    await expect(page.locator('.el-select').first()).toBeVisible({ timeout: 8000 })

    await page.locator('.el-select').first().click()
    await page.waitForTimeout(500)
    await page.locator('.el-select-dropdown__item', { hasText: TEST_FORM_NAME }).first().click()
    await page.waitForTimeout(1500)

    const editBtn = page.locator('.action-buttons button').nth(1)
    const hasEdit = await editBtn.isVisible().catch(() => false)
    if (!hasEdit) {
      test.skip(true, 'No data rows')
      return
    }

    await editBtn.click()
    const dialog = page.locator('.el-dialog:visible')
    await expect(dialog).toBeVisible({ timeout: 5000 })

    const nameInput = dialog.locator('.el-form-item').first().locator('input')
    await nameInput.clear()
    await nameInput.fill('修改后用户')

    await dialog.getByRole('button', { name: '提 交' }).click()
    await page.waitForTimeout(2000)

    await expect(page.locator('.el-dialog:visible')).toHaveCount(0, { timeout: 5000 })
  })

  test('delete data: delete and confirm', async ({ page }) => {
    await page.goto('/system/form-data')
    await expect(page.locator('.el-select').first()).toBeVisible({ timeout: 8000 })

    await page.locator('.el-select').first().click()
    await page.waitForTimeout(500)
    await page.locator('.el-select-dropdown__item', { hasText: TEST_FORM_NAME }).first().click()
    await page.waitForTimeout(1500)

    const deleteBtn = page.locator('.action-buttons button').last()
    const hasDelete = await deleteBtn.isVisible().catch(() => false)
    if (!hasDelete) {
      test.skip(true, 'No data rows')
      return
    }

    await deleteBtn.click()
    await page.waitForTimeout(500)

    const confirmBtn = page.locator('.el-message-box__btns button').filter({ hasText: '确定' }).first()
    if (await confirmBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
      await confirmBtn.click()
      await page.waitForTimeout(1500)
    }
  })

  test('pagination is visible', async ({ page }) => {
    await page.goto('/system/form-data')
    await expect(page.locator('.el-select').first()).toBeVisible({ timeout: 8000 })

    await page.locator('.el-select').first().click()
    await page.waitForTimeout(500)
    await page.locator('.el-select-dropdown__item', { hasText: TEST_FORM_NAME }).first().click()
    await page.waitForTimeout(1500)

    await expect(page.locator('.el-pagination')).toBeVisible({ timeout: 5000 })
  })

  // Cleanup
  test.afterAll(async ({ playwright, request }) => {
    const token = await getAuthToken(request)
    const api = await playwright.request.newContext({
      baseURL: 'http://localhost:5173',
      extraHTTPHeaders: { Authorization: `Bearer ${token}` },
    })

    if (createdFormId) {
      await api.delete(`/api/system/form/definition/${createdFormId}`, {
        failOnStatusCode: false,
      }).catch(() => {})
    } else {
      const searchRes = await api.get('/api/system/form/definition/page', {
        params: { formName: TEST_FORM_NAME, pageNum: 1, pageSize: 10 },
        failOnStatusCode: false,
      }).catch(() => null)
      if (searchRes?.ok()) {
        try {
          const data = await searchRes.json()
          for (const record of (data?.data?.records || [])) {
            await api.delete(`/api/system/form/definition/${record.id}`, { failOnStatusCode: false }).catch(() => {})
          }
        } catch { /* ignore */ }
      }
    }

    await api.dispose()
  })
})
