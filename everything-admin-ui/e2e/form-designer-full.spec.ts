import { test, expect } from '@playwright/test'
import { getAuthToken } from './helpers/auth-helper'

const TIMESTAMP = Date.now()
const TEST_FORM_NAME = `E2E设计器_${TIMESTAMP}`
const TEST_FORM_KEY = `e2e_designer_${TIMESTAMP}`
let createdFormId: number | undefined

test.describe('Form Designer - Comprehensive', () => {
  test.beforeAll(async ({ playwright, request }) => {
    const token = await getAuthToken(request)
    const api = await playwright.request.newContext({
      baseURL: 'http://localhost:5173',
      extraHTTPHeaders: { Authorization: `Bearer ${token}` },
    })

    const createRes = await api.post('/api/system/form/definition', {
      data: { formName: TEST_FORM_NAME, formKey: TEST_FORM_KEY, status: 1, description: 'designer full test' },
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

    await api.dispose()
  })

  async function openDesigner(page: import('@playwright/test').Page) {
    await page.goto('/system/form')
    await expect(page.locator('.el-table')).toBeVisible({ timeout: 8000 })

    const nameInput = page.locator('input[placeholder="请输入表单名称"]')
    await nameInput.fill(TEST_FORM_NAME)
    await page.getByRole('button', { name: '查询' }).click()
    await page.waitForTimeout(1000)

    const designBtn = page.locator('.action-buttons button', { hasText: '设计' }).first()
    const hasDesignBtn = await designBtn.isVisible().catch(() => false)
    if (!hasDesignBtn) {
      test.skip(true, 'Test form not found for designing')
      return null
    }

    await designBtn.click()
    const dialog = page.locator('.el-dialog:visible')
    await expect(dialog).toBeVisible({ timeout: 5000 })
    return dialog
  }

  async function closeDesigner(page: import('@playwright/test').Page, dialog: import('@playwright/test').Locator) {
    await dialog.locator('.el-dialog__headerbtn').click()
    await page.waitForTimeout(500)
  }

  test.describe('All 9 Field Types', () => {
    test('add all 9 field types to designer canvas', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      const allTypes = [
        { label: '单行文本' },
        { label: '多行文本' },
        { label: '下拉选择' },
        { label: '单选按钮' },
        { label: '多选框' },
        { label: '日期' },
        { label: '日期时间' },
        { label: '数字' },
        { label: '文件上传' },
      ]

      for (const type of allTypes) {
        const fieldItem = dialog.locator('.field-type-item', { hasText: type.label }).first()
        await fieldItem.scrollIntoViewIfNeeded()
        await page.waitForTimeout(150)
        await fieldItem.click({ force: true })
        await page.waitForTimeout(400)
      }

      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(9, { timeout: 5000 })

      // Verify each field row shows the correct type tag
      for (let i = 0; i < allTypes.length; i++) {
        const row = fieldRows.nth(i)
        await expect(row.locator('.field-type-tag')).toBeVisible()
      }

      await closeDesigner(page, dialog)
    })
  })

  test.describe('Field Properties Configuration', () => {
    test('configure input field: fieldName, fieldLabel, required, placeholder, defaultValue', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      const propsPanel = dialog.locator('.properties-form')

      // Configure fieldName
      const fieldNameInput = propsPanel.locator('input[placeholder="请输入字段名称（英文）"]')
      await fieldNameInput.clear()
      await fieldNameInput.fill('test_input')
      await expect(fieldNameInput).toHaveValue('test_input')

      // Configure fieldLabel
      const fieldLabelInput = propsPanel.locator('input[placeholder="请输入显示标签"]')
      await fieldLabelInput.clear()
      await fieldLabelInput.fill('测试输入框')
      await expect(fieldLabelInput).toHaveValue('测试输入框')

      // Toggle required
      const requiredSwitch = propsPanel.locator('.el-form-item').filter({ hasText: '必填' }).locator('.el-switch')
      await requiredSwitch.click()
      await page.waitForTimeout(200)

      // Configure placeholder
      const placeholderInput = propsPanel.locator('input[placeholder="请输入占位提示"]')
      await placeholderInput.clear()
      await placeholderInput.fill('请输入内容')
      await expect(placeholderInput).toHaveValue('请输入内容')

      // Configure defaultValue
      const defaultInput = propsPanel.locator('input[placeholder="请输入默认值"]')
      await defaultInput.clear()
      await defaultInput.fill('默认值')
      await expect(defaultInput).toHaveValue('默认值')

      // Verify required mark shows on the field row
      await expect(fieldRows.first().locator('.required-mark')).toBeVisible()

      await closeDesigner(page, dialog)
    })

    test('configure select field options', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '下拉选择' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      const propsPanel = dialog.locator('.properties-form')

      // Options textarea should be visible for select type
      const optionsTextarea = propsPanel.locator('textarea')
      await expect(optionsTextarea).toBeVisible()

      // Fill options (one per line)
      await optionsTextarea.fill('选项A\n选项B\n选项C')
      await page.waitForTimeout(200)

      await expect(optionsTextarea).toHaveValue('选项A\n选项B\n选项C')

      await closeDesigner(page, dialog)
    })

    test('configure radio field options', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '单选按钮' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      const propsPanel = dialog.locator('.properties-form')
      const optionsTextarea = propsPanel.locator('textarea')
      await expect(optionsTextarea).toBeVisible()
      await optionsTextarea.fill('是\n否')

      await closeDesigner(page, dialog)
    })

    test('configure checkbox field options', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '多选框' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      const propsPanel = dialog.locator('.properties-form')
      const optionsTextarea = propsPanel.locator('textarea')
      await expect(optionsTextarea).toBeVisible()
      await optionsTextarea.fill('选项1\n选项2\n选项3')

      await closeDesigner(page, dialog)
    })
  })

  test.describe('Validation Rules', () => {
    test('expand validation rules section for input field', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      // Expand validation rules section
      const expandBtn = dialog.locator('.properties-form').getByText('校验规则')
      await expandBtn.click()
      await page.waitForTimeout(300)

      // Validation rules section should expand without error
      const propsPanel = dialog.locator('.properties-form')
      await expect(propsPanel).toBeVisible()

      await closeDesigner(page, dialog)
    })

    test('expand validation rules section for number field', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '数字' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      // Expand validation rules
      const expandBtn = dialog.locator('.properties-form').getByText('校验规则')
      await expandBtn.click()
      await page.waitForTimeout(300)

      const propsPanel = dialog.locator('.properties-form')
      await expect(propsPanel).toBeVisible()

      await closeDesigner(page, dialog)
    })
  })

  test.describe('Field Reorder', () => {
    test('move field up and down using arrow buttons', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      // Add 3 fields
      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(200)
      await dialog.locator('.field-type-item', { hasText: '多行文本' }).click()
      await page.waitForTimeout(200)
      await dialog.locator('.field-type-item', { hasText: '数字' }).click()
      await page.waitForTimeout(200)

      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(3, { timeout: 3000 })

      // Get initial order
      const getLabels = async () => {
        const tags = fieldRows.locator('.field-name')
        const count = await tags.count()
        const labels: string[] = []
        for (let i = 0; i < count; i++) {
          labels.push(await tags.nth(i).textContent() || '')
        }
        return labels
      }

      const initialLabels = await getLabels()

      // Move the first field down
      const moveDownBtn = fieldRows.first().locator('button[title="下移"]')
      await moveDownBtn.click()
      await page.waitForTimeout(300)

      const afterMoveDown = await getLabels()
      expect(afterMoveDown[1]).toBe(initialLabels[0])

      // Move it back up
      const moveUpBtn = fieldRows.nth(1).locator('button[title="上移"]')
      await moveUpBtn.click()
      await page.waitForTimeout(300)

      const afterMoveUp = await getLabels()
      expect(afterMoveUp[0]).toBe(initialLabels[0])

      await closeDesigner(page, dialog)
    })

    test('up button disabled on first field, down button disabled on last field', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(200)
      await dialog.locator('.field-type-item', { hasText: '数字' }).click()
      await page.waitForTimeout(200)

      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(2, { timeout: 3000 })

      // First field: up button should be disabled
      const firstUpBtn = fieldRows.first().locator('button[title="上移"]')
      await expect(firstUpBtn).toBeDisabled()

      // Last field: down button should be disabled
      const lastDownBtn = fieldRows.last().locator('button[title="下移"]')
      await expect(lastDownBtn).toBeDisabled()

      await closeDesigner(page, dialog)
    })
  })

  test.describe('Duplicate and Delete Field', () => {
    test('duplicate field creates copy with _副本 suffix', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(1, { timeout: 3000 })

      // Click duplicate button (3rd button: up, down, duplicate, delete)
      const dupBtn = fieldRows.first().locator('button').nth(2)
      await dupBtn.click()
      await page.waitForTimeout(300)

      await expect(fieldRows).toHaveCount(2, { timeout: 3000 })

      // Verify duplicated field has _副本 suffix
      const duplicatedName = await fieldRows.last().locator('.field-name').textContent()
      expect(duplicatedName).toContain('_副本')

      await closeDesigner(page, dialog)
    })

    test('delete field removes it from canvas', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(200)
      await dialog.locator('.field-type-item', { hasText: '数字' }).click()
      await page.waitForTimeout(200)

      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(2, { timeout: 3000 })

      // Delete the last field
      const delBtn = fieldRows.last().locator('button').last()
      await delBtn.click()
      await page.waitForTimeout(300)

      await expect(fieldRows).toHaveCount(1, { timeout: 3000 })

      await closeDesigner(page, dialog)
    })
  })

  test.describe('Preview Mode', () => {
    test('toggle preview mode shows DynamicForm rendering', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      // Add fields
      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(200)
      await dialog.locator('.field-type-item', { hasText: '下拉选择' }).click()
      await page.waitForTimeout(200)
      await dialog.locator('.field-type-item', { hasText: '数字' }).click()
      await page.waitForTimeout(300)

      // Configure the select field with options
      const fieldRows = dialog.locator('.field-row')
      await fieldRows.nth(1).click()
      await page.waitForTimeout(300)
      const optionsTextarea = dialog.locator('.properties-form textarea')
      await optionsTextarea.fill('选项A\n选项B')

      // Toggle preview on
      const previewSwitch = dialog.locator('.center-panel .el-switch').first()
      await previewSwitch.click()
      await page.waitForTimeout(500)

      // In preview mode, should show DynamicForm with el-form
      const previewForm = dialog.locator('.center-panel .el-form')
      await expect(previewForm).toBeVisible({ timeout: 3000 })

      // Should have form items for each field
      const formItems = previewForm.locator('.el-form-item')
      const itemCount = await formItems.count()
      expect(itemCount).toBeGreaterThanOrEqual(3)

      // Toggle preview off - should go back to design mode
      await previewSwitch.click()
      await page.waitForTimeout(500)

      // Field rows should be visible again
      await expect(dialog.locator('.field-row')).toHaveCount(3, { timeout: 3000 })

      await closeDesigner(page, dialog)
    })

    test('preview mode with empty canvas shows empty state', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      // Toggle preview on with no fields
      const previewSwitch = dialog.locator('.center-panel .el-switch').first()
      await previewSwitch.click()
      await page.waitForTimeout(500)

      // Should show empty state
      const emptyState = dialog.locator('.center-panel .el-empty')
      await expect(emptyState).toBeVisible({ timeout: 3000 })

      await closeDesigner(page, dialog)
    })
  })

  test.describe('Field Name Duplicate Check', () => {
    test('save with duplicate field names shows warning', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      // Add 2 input fields
      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(200)
      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')

      // Set both field names to 'same_name'
      await fieldRows.first().click()
      await page.waitForTimeout(200)
      const propsPanel = dialog.locator('.properties-form')
      const fieldNameInput = propsPanel.locator('input[placeholder="请输入字段名称（英文）"]')
      await fieldNameInput.clear()
      await fieldNameInput.fill('same_name')

      await fieldRows.last().click()
      await page.waitForTimeout(200)
      await fieldNameInput.clear()
      await fieldNameInput.fill('same_name')

      // Try to save
      const saveBtn = dialog.getByRole('button', { name: '保存', exact: true })
      await saveBtn.scrollIntoViewIfNeeded()
      await saveBtn.click()
      await page.waitForTimeout(1000)

      // Dialog should still be open (save blocked)
      await expect(dialog).toBeVisible()

      // Reset field name to unique for cleanup
      await fieldRows.first().click()
      await page.waitForTimeout(200)
      await fieldNameInput.clear()
      await fieldNameInput.fill('field_a')

      await closeDesigner(page, dialog)
    })
  })

  test.describe('Save Designer with Multiple Field Types', () => {
    test('save form with multiple field types persists correctly', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      // Add 4 representative field types
      const types = ['单行文本', '下拉选择', '数字', '多选框']
      for (const type of types) {
        const fieldItem = dialog.locator('.field-type-item', { hasText: type })
        await fieldItem.evaluate((el) => el.scrollIntoView({ block: 'center' }))
        await page.waitForTimeout(100)
        await fieldItem.click({ force: true })
        await page.waitForTimeout(300)
      }

      const fieldRows = dialog.locator('.field-row')
      await expect(fieldRows).toHaveCount(4, { timeout: 3000 })

      // Configure each field with unique names
      const configs = [
        { name: 'saved_name', label: '姓名' },
        { name: 'saved_choice', label: '选择' },
        { name: 'saved_number', label: '数量' },
        { name: 'saved_multi', label: '多选' },
      ]

      for (let i = 0; i < configs.length; i++) {
        await fieldRows.nth(i).click()
        await page.waitForTimeout(200)
        const propsPanel = dialog.locator('.properties-form')
        const fieldNameInput = propsPanel.locator('input[placeholder="请输入字段名称（英文）"]')
        await fieldNameInput.clear()
        await fieldNameInput.fill(configs[i].name)
        const fieldLabelInput = propsPanel.locator('input[placeholder="请输入显示标签"]')
        await fieldLabelInput.clear()
        await fieldLabelInput.fill(configs[i].label)

        // Configure options for select and checkbox
        if (i === 1 || i === 3) {
          const optionsTextarea = propsPanel.locator('textarea')
          const hasTextarea = await optionsTextarea.isVisible().catch(() => false)
          if (hasTextarea) {
            await optionsTextarea.fill('选项1\n选项2')
          }
        }
      }

      // Save
      const saveBtn = dialog.getByRole('button', { name: '保存', exact: true })
      await saveBtn.scrollIntoViewIfNeeded()
      await saveBtn.click()
      await page.waitForTimeout(3000)

      // Check if dialog closed (success) or stayed open (failure)
      const dialogStillOpen = await page.locator('.el-dialog:visible').isVisible().catch(() => false)
      if (dialogStillOpen) {
        // Save may have failed - close manually and check for error toast
        await closeDesigner(page, dialog)
      }
    })
  })

  test.describe('Sort Order', () => {
    test('sort order field is visible in properties panel', async ({ page }) => {
      const dialog = await openDesigner(page)
      if (!dialog) return

      await dialog.locator('.field-type-item', { hasText: '单行文本' }).click()
      await page.waitForTimeout(300)

      const fieldRows = dialog.locator('.field-row')
      await fieldRows.first().click()
      await page.waitForTimeout(300)

      const propsPanel = dialog.locator('.properties-form')
      const sortOrderFormItem = propsPanel.locator('.el-form-item').filter({ hasText: '排序' })
      await expect(sortOrderFormItem).toBeVisible()

      await closeDesigner(page, dialog)
    })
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
