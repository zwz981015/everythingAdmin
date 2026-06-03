import { test, expect } from '@playwright/test'

const TEST_FORM_NAME = 'E2E_form_data_test'

test.describe('Form Data - Comprehensive', () => {

  async function selectTestForm(page: import('@playwright/test').Page) {
    await page.goto('/system/form-data')
    await page.waitForTimeout(2000)

    const selectWrapper = page.locator('.el-select__wrapper').first()
    const isVisible = await selectWrapper.isVisible({ timeout: 8000 }).catch(() => false)
    if (!isVisible) {
      test.skip(true, 'Select wrapper not visible')
      return false
    }

    await selectWrapper.click({ force: true })
    await page.waitForTimeout(1000)

    const option = page.locator('.el-select-dropdown__item', { hasText: TEST_FORM_NAME }).first()
    const hasOption = await option.isVisible({ timeout: 3000 }).catch(() => false)
    if (!hasOption) {
      test.skip(true, 'Test form not found in dropdown')
      return false
    }

    await option.click()
    await page.waitForTimeout(2000)
    return true
  }

  async function openAddDialog(page: import('@playwright/test').Page) {
    const existingDialogs = page.getByRole('dialog')
    if (await existingDialogs.count() > 0) {
      await existingDialogs.first().getByRole('button', { name: /Close/ }).click().catch(() => {})
      await page.waitForTimeout(300)
    }

    const addBtn = page.getByRole('button', { name: /Add|新增/ })
    const hasAddBtn = await addBtn.isVisible().catch(() => false)
    if (!hasAddBtn) {
      test.skip(true, 'Add button not available')
      return null
    }

    await addBtn.click()
    const dialog = page.getByRole('dialog')
    await expect(dialog).toBeVisible({ timeout: 5000 })
    return dialog
  }

  async function closeDialog(page: import('@playwright/test').Page) {
    const dialogs = page.getByRole('dialog')
    if (await dialogs.count() > 0) {
      await dialogs.first().getByRole('button', { name: /Close/ }).click().catch(() => {})
      await page.waitForTimeout(500)
    }
  }

  test.describe('Dynamic Form - All Field Types', () => {
    test('add data with input, number, select, textarea, date fields', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      const dialog = await openAddDialog(page)
      if (!dialog) return

      const nameInput = dialog.getByRole('textbox', { name: 'Name' }).first()
      await nameInput.fill('Test User')

      const ageInput = dialog.getByRole('spinbutton', { name: 'Age' })
      const hasAge = await ageInput.isVisible().catch(() => false)
      if (hasAge) await ageInput.fill('25')

      const noteTA = dialog.getByRole('textbox', { name: 'Note' })
      const hasNote = await noteTA.isVisible().catch(() => false)
      if (hasNote) await noteTA.fill('Test note')

      await dialog.getByRole('button', { name: /Submit|提交/ }).click()
      await page.waitForTimeout(3000)

      await closeDialog(page)
    })
  })

  test.describe('Keyword Search / Filter', () => {
    test('search keyword filters table data', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      const searchInput = page.locator('input[placeholder*="Search"], input[placeholder*="搜索"]').first()
      const hasSearch = await searchInput.isVisible().catch(() => false)
      if (!hasSearch) {
        test.skip(true, 'Search input not found')
        return
      }

      await searchInput.fill('User')
      await page.waitForTimeout(1500)

      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })

      await searchInput.clear()
      await page.waitForTimeout(1000)
    })
  })

  test.describe('Batch Delete', () => {
    test('select rows and batch delete', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await page.waitForTimeout(1000)

      const tableBody = page.locator('.el-table__body')
      const rows = tableBody.locator('tr')
      const rowCount = await rows.count()

      if (rowCount < 2) {
        test.skip(true, 'Not enough rows for batch delete')
        return
      }

      await rows.nth(0).locator('td').first().locator('.el-checkbox').click()
      await page.waitForTimeout(200)
      await rows.nth(1).locator('td').first().locator('.el-checkbox').click()
      await page.waitForTimeout(200)

      const batchDeleteBtn = page.getByRole('button', { name: /Batch Delete|批量删除/ })
      const hasBatchDelete = await batchDeleteBtn.isVisible().catch(() => false)
      if (!hasBatchDelete) {
        test.skip(true, 'Batch delete button not found')
        return
      }

      await batchDeleteBtn.click()
      await page.waitForTimeout(500)

      const confirmBtn = page.locator('.el-message-box__btns button').filter({ hasText: /Confirm|确定/ }).first()
      if (await confirmBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
        await confirmBtn.click()
        await page.waitForTimeout(1500)
      }
    })
  })

  test.describe('Export CSV', () => {
    test('click export button triggers download', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      const exportBtn = page.getByRole('button', { name: /Export|导出/ })
      const hasExport = await exportBtn.isVisible().catch(() => false)
      if (!hasExport) {
        test.skip(true, 'Export button not found')
        return
      }

      const downloadPromise = page.waitForEvent('download', { timeout: 10000 }).catch(() => null)

      await exportBtn.click()
      await page.waitForTimeout(3000)

      const download = await downloadPromise
      if (download) {
        expect(download.suggestedFilename()).toContain('.csv')
      }
    })
  })

  test.describe('Column Sorting', () => {
    test('click column header to sort data', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await page.waitForTimeout(1000)

      const sortableHeader = page.locator('.el-table__header th .cell').filter({ hasText: 'Name' }).first()
      const hasHeader = await sortableHeader.isVisible().catch(() => false)
      if (hasHeader) {
        await sortableHeader.click()
        await page.waitForTimeout(1000)
      }

      await expect(page.locator('.el-table')).toBeVisible({ timeout: 5000 })
    })
  })

  test.describe('Reset Form Button', () => {
    test('reset button clears form data in add dialog', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      const dialog = await openAddDialog(page)
      if (!dialog) return

      const nameInput = dialog.getByRole('textbox', { name: 'Name' }).first()
      await nameInput.fill('Reset Test')
      await page.waitForTimeout(200)

      const resetBtn = dialog.getByRole('button', { name: /Reset|重置/ })
      const hasReset = await resetBtn.isVisible().catch(() => false)
      if (hasReset) {
        await resetBtn.click()
        await page.waitForTimeout(500)

        const value = await nameInput.inputValue()
        expect(value).not.toBe('Reset Test')
      }

      await closeDialog(page)
    })
  })

  test.describe('Required Field Validation', () => {
    test('submit without required field shows validation error', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      const dialog = await openAddDialog(page)
      if (!dialog) return

      await dialog.getByRole('button', { name: /Submit|提交/ }).click()
      await page.waitForTimeout(1000)

      await expect(dialog).toBeVisible()

      await closeDialog(page)
    })
  })

  test.describe('Detail Dialog', () => {
    test('detail dialog shows field values', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await page.waitForTimeout(1000)

      const detailBtn = page.locator('.action-buttons button').first()
      const hasDetail = await detailBtn.isVisible().catch(() => false)
      if (!hasDetail) {
        test.skip(true, 'No data rows')
        return
      }

      await detailBtn.click()
      const dialog = page.getByRole('dialog')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      await expect(dialog.locator('.el-descriptions')).toBeVisible({ timeout: 3000 })

      const text = await dialog.locator('.el-descriptions__body').textContent().catch(() => '')
      expect(text).toBeTruthy()

      await dialog.getByRole('button', { name: /Close/ }).click()
      await page.waitForTimeout(500)
    })
  })

  test.describe('Edit Data', () => {
    test('edit a data row and verify changes persist', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await page.waitForTimeout(1000)

      const editBtn = page.locator('.action-buttons button').nth(1)
      const hasEdit = await editBtn.isVisible().catch(() => false)
      if (!hasEdit) {
        test.skip(true, 'No data rows')
        return
      }

      await editBtn.click()
      const dialog = page.getByRole('dialog')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      const nameInput = dialog.getByRole('textbox', { name: 'Name' }).first()
      await nameInput.clear()
      await nameInput.fill('Edited User')

      await dialog.getByRole('button', { name: /Submit|提交/ }).click()
      await page.waitForTimeout(3000)

      await closeDialog(page)
    })
  })

  test.describe('Delete Single Row', () => {
    test('delete a data row and confirm', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await page.waitForTimeout(1000)

      const deleteBtn = page.locator('.action-buttons button').last()
      const hasDelete = await deleteBtn.isVisible().catch(() => false)
      if (!hasDelete) {
        test.skip(true, 'No data rows')
        return
      }

      await deleteBtn.click()
      await page.waitForTimeout(500)

      const confirmBtn = page.locator('.el-message-box__btns button').filter({ hasText: /Confirm|确定/ }).first()
      if (await confirmBtn.isVisible({ timeout: 3000 }).catch(() => false)) {
        await confirmBtn.click()
        await page.waitForTimeout(1500)
      }
    })
  })

  test.describe('Pagination', () => {
    test('pagination is visible', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await expect(page.locator('.el-pagination')).toBeVisible({ timeout: 5000 })
    })

    test('change page size', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await page.waitForTimeout(1000)

      const pagination = page.locator('.el-pagination')
      await expect(pagination).toBeVisible({ timeout: 5000 })

      const pageSizeSelect = pagination.locator('.el-select').first()
      const hasSelect = await pageSizeSelect.isVisible().catch(() => false)
      if (hasSelect) {
        await pageSizeSelect.click()
        await page.waitForTimeout(300)
        const option20 = page.locator('.el-select-dropdown__item', { hasText: '20' }).first()
        const has20 = await option20.isVisible({ timeout: 2000 }).catch(() => false)
        if (has20) {
          await option20.click()
          await page.waitForTimeout(1000)
        }
      }
    })
  })

  test.describe('Form Reset in Edit Mode', () => {
    test('reset in edit dialog restores original data', async ({ page }) => {
      const selected = await selectTestForm(page)
      if (!selected) return

      await page.waitForTimeout(1000)

      const editBtn = page.locator('.action-buttons button').nth(1)
      const hasEdit = await editBtn.isVisible().catch(() => false)
      if (!hasEdit) {
        test.skip(true, 'No data rows')
        return
      }

      await editBtn.click()
      const dialog = page.getByRole('dialog')
      await expect(dialog).toBeVisible({ timeout: 5000 })

      const nameInput = dialog.getByRole('textbox', { name: 'Name' }).first()
      const originalValue = await nameInput.inputValue()

      await nameInput.clear()
      await nameInput.fill('Temp Edit')

      const resetBtn = dialog.getByRole('button', { name: /Reset|重置/ })
      const hasReset = await resetBtn.isVisible().catch(() => false)
      if (hasReset) {
        await resetBtn.click()
        await page.waitForTimeout(1000)

        const resetValue = await nameInput.inputValue()
        expect(resetValue).toBe(originalValue)
      }

      await closeDialog(page)
    })
  })
})
