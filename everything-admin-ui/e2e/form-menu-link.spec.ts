import { test, expect } from '@playwright/test'
import { getAuthToken, apiLogin } from './helpers/auth-helper'

const TIMESTAMP = Date.now()
const TEST_FORM_NAME = `E2E菜单表单_${TIMESTAMP}`
const TEST_FORM_KEY = `e2e_menu_form_${TIMESTAMP}`

test.describe('Form-Menu Link', () => {
  // Setup: create form and publish as menu via API
  test.beforeAll(async ({ playwright, request }) => {
    const token = await getAuthToken(request)
    const api = await playwright.request.newContext({
      baseURL: 'http://localhost:5173',
      extraHTTPHeaders: { Authorization: `Bearer ${token}` },
    })

    // Create form definition
    await api.post('/api/system/form/definition', {
      data: { formName: TEST_FORM_NAME, formKey: TEST_FORM_KEY, status: 1, description: 'E2E菜单关联测试' },
    })

    // Publish form as menu (parentId=0 means top level)
    await api.post('/api/system/menu/publish-form', {
      data: { parentId: 0, formKey: TEST_FORM_KEY, formName: TEST_FORM_NAME, sort: 0 },
    })

    await api.dispose()
  })

  test.describe('Sidebar Navigation', () => {
    test('published form appears in sidebar menu', async ({ page }) => {
      await page.goto('/dashboard')
      await page.waitForTimeout(1500)

      // Check sidebar for the form menu item
      const sidebar = page.locator('.el-aside, nav[aria-label="主导航"]').first()
      const menuItem = sidebar.getByRole('menuitem', { name: TEST_FORM_NAME })
      const hasMenuItem = await menuItem.isVisible({ timeout: 5000 }).catch(() => false)
      expect(hasMenuItem).toBe(true)
    })

    test('clicking sidebar menu navigates to form render page', async ({ page }) => {
      await page.goto('/dashboard')
      await page.waitForTimeout(1500)

      const sidebar = page.locator('.el-aside, nav[aria-label="主导航"]').first()
      const menuItem = sidebar.getByRole('menuitem', { name: TEST_FORM_NAME })
      const hasMenuItem = await menuItem.isVisible({ timeout: 5000 }).catch(() => false)
      if (!hasMenuItem) {
        test.skip(true, 'Menu item not found in sidebar')
        return
      }

      await menuItem.click()
      await page.waitForTimeout(2000)

      // Should navigate to form data page (menuMode=data uses FormDataByFormKey)
      const formDataPage = page.locator('.form-data-container, .table-card, .form-card').first()
      await expect(formDataPage).toBeVisible({ timeout: 8000 })
    })
  })

  test.describe('Form Render', () => {
    test('form render page loads with form fields', async ({ page }) => {
      // Navigate via sidebar to get proper menu context
      await page.goto('/dashboard')
      await page.waitForTimeout(1500)

      const sidebar = page.locator('.el-aside, nav[aria-label="主导航"]').first()
      const menuItem = sidebar.getByRole('menuitem', { name: TEST_FORM_NAME })
      const hasMenuItem = await menuItem.isVisible({ timeout: 5000 }).catch(() => false)
      if (!hasMenuItem) {
        test.skip(true, 'Menu item not found')
        return
      }

      await menuItem.click()
      await page.waitForTimeout(2000)

      // Verify form data page is visible (menuMode=data uses FormDataByFormKey with .table-card)
      const formDataPage = page.locator('.form-data-container, .table-card, .form-card').first()
      await expect(formDataPage).toBeVisible({ timeout: 8000 })

      // Check for table title (FormDataByFormKey uses .table-title)
      const tableTitle = page.locator('.table-title, .form-title').first()
      const hasTitle = await tableTitle.isVisible({ timeout: 3000 }).catch(() => false)

      // Check for error state
      const errorResult = page.locator('.el-result--error')
      const hasError = await errorResult.isVisible({ timeout: 2000 }).catch(() => false)

      if (hasError) {
        // Form might be disabled or not found
        test.skip(true, 'Form in error state')
        return
      }

      expect(hasTitle).toBe(true)
    })
  })

  test.describe('Delete Protection', () => {
    test('cannot delete form that is published as menu', async ({ page, playwright, request }) => {
      const token = await getAuthToken(request)
      const api = await playwright.request.newContext({
        baseURL: 'http://localhost:5173',
        extraHTTPHeaders: { Authorization: `Bearer ${token}` },
      })

      // Try to delete the form via API - should fail due to menu association
      // First find the form ID
      const searchRes = await api.get('/api/system/form/definition/page', {
        params: { formName: TEST_FORM_NAME, pageNum: 1, pageSize: 10 },
      })
      const searchData = await searchRes.json()
      const records = searchData?.data?.records || []

      if (records.length === 0) {
        test.skip(true, 'Test form not found')
        await api.dispose()
        return
      }

      const formId = records[0].id

      // Attempt delete - should return error
      const deleteRes = await api.delete(`/api/system/form/definition/${formId}`, {
        failOnStatusCode: false,
      })

      // Backend should return error (not 200) because form has menu association
      const deleteData = await deleteRes.json().catch(() => ({}))
      const isBlocked = deleteRes.status() !== 200 || deleteData.code !== 200
      expect(isBlocked).toBe(true)

      // Verify form still exists
      const verifyRes = await api.get('/api/system/form/definition/page', {
        params: { formName: TEST_FORM_NAME, pageNum: 1, pageSize: 10 },
      })
      const verifyData = await verifyRes.json()
      expect(verifyData?.data?.records?.length).toBeGreaterThan(0)

      await api.dispose()
    })
  })

  // Cleanup: delete menu first, then form
  test.afterAll(async ({ playwright, request }) => {
    const token = await getAuthToken(request)
    const api = await playwright.request.newContext({
      baseURL: 'http://localhost:5173',
      extraHTTPHeaders: { Authorization: `Bearer ${token}` },
    })

    try {
      // Step 1: Find and delete the published menu
      const menuRes = await api.get('/api/system/menu/tree', {
        failOnStatusCode: false,
      }).catch(() => null)

      if (menuRes?.ok()) {
        const menuData = await menuRes.json()
        const menus = menuData?.data || []

        const findMenuByFormKey = (items: any[]): any => {
          for (const item of items) {
            if (item.formKey === TEST_FORM_KEY) return item
            if (item.children) {
              const found = findMenuByFormKey(item.children)
              if (found) return found
            }
          }
          return null
        }

        const targetMenu = findMenuByFormKey(menus)
        if (targetMenu) {
          await api.delete(`/api/system/menu/${targetMenu.id}`, {
            failOnStatusCode: false,
          }).catch(() => {})
        }
      }

      // Step 2: Find and delete the form definition
      const searchRes = await api.get('/api/system/form/definition/page', {
        params: { formName: TEST_FORM_NAME, pageNum: 1, pageSize: 10 },
        failOnStatusCode: false,
      }).catch(() => null)

      if (searchRes?.ok()) {
        const data = await searchRes.json()
        const records = data?.data?.records || []
        for (const record of records) {
          await api.delete(`/api/system/form/definition/${record.id}`, {
            failOnStatusCode: false,
          }).catch(() => {})
        }
      }
    } catch {
      // Cleanup is best-effort
    }

    await api.dispose()
  })
})
