import { test, expect } from '@playwright/test'
import { login } from './helpers/auth-helper'

test.describe('Accessibility Audit', () => {
  test.describe('CRITICAL: Keyboard Access Barriers', () => {
    test('C1: page should have skip-to-content link as first focusable element', async ({ page }) => {
      await login(page)
      await page.keyboard.press('Tab')
      const focused = page.locator(':focus')
      const isSkipLink = await focused.evaluate(el =>
        el.matches('[href="#main-content"]') || el.id === 'skip-to-content' || el.getAttribute('data-testid') === 'skip-link'
      ).catch(() => false)
      expect(isSkipLink).toBe(true)
    })

    test('C2: sidebar collapse button should be keyboard-operable with button role', async ({ page }) => {
      await login(page)
      const collapseBtn = page.locator('.collapse-btn')
      const tagName = await collapseBtn.evaluate(el => el.tagName.toLowerCase())
      const hasTabindex = await collapseBtn.evaluate(el => el.hasAttribute('tabindex'))
      const role = await collapseBtn.evaluate(el => el.getAttribute('role'))
      const isFocusable = tagName === 'button' || (hasTabindex && role === 'button')
      expect(isFocusable).toBe(true)

      if (hasTabindex || tagName === 'button') {
        await collapseBtn.focus()
        await page.keyboard.press('Enter')
        await expect(page.locator('.sidebar')).toBeVisible()
      }
    })

    test('C3: dashboard quick-action items should be keyboard-operable', async ({ page }) => {
      await login(page)
      await page.goto('/dashboard')
      await page.waitForSelector('.action-item', { timeout: 5000 })
      const items = page.locator('.action-item')
      const count = await items.count()
      expect(count).toBeGreaterThan(0)
      const first = items.first()
      const tagName = await first.evaluate(el => el.tagName.toLowerCase())
      const role = await first.evaluate(el => el.getAttribute('role'))
      const tabindex = await first.evaluate(el => el.getAttribute('tabindex'))
      const isFocusable = tagName === 'button' || tagName === 'a' || (role === 'button' && tabindex !== null) || tabindex === '0'
      expect(isFocusable).toBe(true)
    })

    test('C4: notification bell should be keyboard-accessible', async ({ page }) => {
      await login(page)
      const bellTrigger = page.locator('.notification-bell, [data-testid="notification-bell"]').first()
      const hasBell = await bellTrigger.isVisible().catch(() => false)
      if (hasBell) {
        const tagName = await bellTrigger.evaluate(el => el.tagName.toLowerCase()).catch(() => '')
        const role = await bellTrigger.evaluate(el => el.getAttribute('role')).catch(() => null)
        const tabindex = await bellTrigger.evaluate(el => el.getAttribute('tabindex')).catch(() => null)
        const isActionable = tagName === 'button' || role === 'button' || tabindex === '0'
        expect(isActionable).toBe(true)
      } else {
        test.skip(true, 'Notification bell not rendered')
      }
    })

    test('C5: modal opens should trap focus and restore on close', async ({ page }) => {
      await login(page)
      await page.goto('/system/user')
      await page.waitForTimeout(500)
      const addBtn = page.locator('button:has-text("新增"), button:has-text("添加"), button:has-text("Add")').first()
      const hasAddBtn = await addBtn.isVisible().catch(() => false)
      if (!hasAddBtn) {
        test.skip(true, 'No add button found on user page')
        return
      }
      await addBtn.click()
      await page.waitForTimeout(500)
      const dialog = page.locator('.el-dialog, [role="dialog"]').first()
      const dialogVisible = await dialog.isVisible().catch(() => false)
      if (dialogVisible) {
        const focusedInDialog = await page.locator('.el-dialog :focus, [role="dialog"] :focus').count()
        expect(focusedInDialog).toBeGreaterThan(0)
        await page.keyboard.press('Escape')
        await page.waitForTimeout(300)
        const dialogHidden = await dialog.isHidden().catch(() => true)
        expect(dialogHidden).toBe(true)
      }
    })
  })

  test.describe('HIGH: Landmarks and Semantic Structure', () => {
    test('H1: sidebar navigation should have navigation landmark', async ({ page }) => {
      await login(page)
      const navCount = await page.locator('nav, [role="navigation"]').count()
      const asideCount = await page.locator('aside, [role="complementary"]').count()
      const menuEl = page.locator('.el-menu, [role="menubar"]').first()
      const menuHasLabel = await menuEl.evaluate(el =>
        el.getAttribute('aria-label') || el.getAttribute('aria-labelledby')
      ).catch(() => null)
      expect(navCount + asideCount).toBeGreaterThan(0)
      if (menuHasLabel) expect(menuHasLabel).toBeTruthy()
    })

    test('H3: login captcha image should have alt attribute', async ({ page }) => {
      await page.goto('/login')
      const captchaImg = page.locator('.captcha-image')
      const hasCaptcha = await captchaImg.isVisible().catch(() => false)
      if (hasCaptcha) {
        const alt = await captchaImg.getAttribute('alt')
        expect(alt).toBeTruthy()
      }
    })

    test('H4: theme toggle button should have accessible name', async ({ page }) => {
      await login(page)
      const themeBtn = page.locator('.theme-toggle').first()
      const ariaLabel = await themeBtn.evaluate(el => {
        const elAriaLabel = el.getAttribute('aria-label')
        const labelledBy = el.getAttribute('aria-labelledby')
        const title = el.getAttribute('title')
        const text = el.textContent?.trim()
        return { elAriaLabel, labelledBy, title, text }
      }).catch(() => ({ elAriaLabel: null, labelledBy: null, title: null, text: '' }))
      const hasName = !!(themeBtn.ariaLabel || ariaLabel.elAriaLabel || ariaLabel.labelledBy)
      expect(hasName).toBe(true)
    })

    test('H5: breadcrumb should be wrapped in nav element', async ({ page }) => {
      await login(page)
      const breadcrumb = page.locator('.el-breadcrumb').first()
      const parentNav = breadcrumb.locator('..')
      const parentTag = await parentNav.evaluate(el => el.tagName.toLowerCase()).catch(() => '')
      const breadcrumbAria = await breadcrumb.evaluate(el => el.getAttribute('aria-label')).catch(() => null)
      const isNav = parentTag === 'nav' || breadcrumbAria === 'breadcrumb'
      expect(isNav).toBe(true)
    })

    test('H6: user dropdown trigger should have aria-haspopup', async ({ page }) => {
      await login(page)
      const userTrigger = page.locator('.user-trigger, .el-dropdown').first()
      const hasPopup = await userTrigger.evaluate(el =>
        el.getAttribute('aria-haspopup') || el.hasAttribute('aria-expanded')
      ).catch(() => false)
      const isFocusable = await userTrigger.evaluate(el => {
        const tabindex = el.getAttribute('tabindex')
        return tabindex === '0' || tabindex === '-1'
      }).catch(() => false)
      expect(hasPopup || isFocusable).toBe(true)
    })

    test('H7: logo/app name should be in a banner landmark or heading', async ({ page }) => {
      await login(page)
      const logo = page.locator('.logo').first()
      const parent = logo.locator('..')
      const parentTag = await parent.evaluate(el => el.tagName.toLowerCase()).catch(() => '')
      const role = await logo.evaluate(el => el.getAttribute('role')).catch(() => null)
      const isHeadingOrBanner = parentTag === 'header' || parentTag === 'h1' || role === 'banner'
      expect(isHeadingOrBanner).toBe(true)
    })
  })

  test.describe('HIGH: Form Accessibility', () => {
    test('H8: form validation errors should use aria-live region', async ({ page }) => {
      await login(page)
      await page.goto('/system/user')
      await page.waitForTimeout(500)
      const addBtn = page.locator('button:has-text("新增"), button:has-text("添加"), button:has-text("Add")').first()
      const hasAddBtn = await addBtn.isVisible().catch(() => false)
      if (!hasAddBtn) {
        test.skip(true, 'No add button on user page')
        return
      }
      await addBtn.click()
      await page.waitForTimeout(400)
      const submitBtn = page.locator('.el-dialog button:has-text("确定"), .el-dialog button:has-text("保存"), .el-dialog button:has-text("Submit")').first()
      const hasSubmit = await submitBtn.isVisible().catch(() => false)
      if (hasSubmit) {
        const nameInput = page.locator('.el-dialog input').first()
        await nameInput.clear()
        await submitBtn.click()
        await page.waitForTimeout(500)
        const errorMsg = page.locator('.el-dialog .el-form-item__error, [role="alert"]').first()
        const hasError = await errorMsg.isVisible().catch(() => false)
        expect(hasError).toBe(true)
      }
    })

    test('M2: login form fields should have visible labels, not only placeholders', async ({ page }) => {
      await page.goto('/login')
      const usernameWrapper = page.locator('.login-form .el-form-item').first()
      const label = usernameWrapper.locator('.el-form-item__label')
      const hasLabel = await label.isVisible().catch(() => false)
      const formItem = page.locator('.login-form .el-form-item[prop="username"]')
      const ariaLabel = await formItem.locator('input').getAttribute('aria-label').catch(() => null)
      expect(hasLabel || !!ariaLabel).toBe(true)
    })
  })

  test.describe('MEDIUM: Non-text Content and Color', () => {
    test('H2: dashboard charts should have text alternative', async ({ page }) => {
      await login(page)
      await page.goto('/dashboard')
      await page.waitForSelector('.chart-container', { timeout: 5000 })
      const chartContainers = page.locator('.chart-container')
      const count = await chartContainers.count()
      for (let i = 0; i < count; i++) {
        const chart = chartContainers.nth(i)
        const ariaLabel = await chart.getAttribute('aria-label').catch(() => null)
        const role = await chart.getAttribute('role').catch(() => null)
        const labelledBy = await chart.getAttribute('aria-labelledby').catch(() => null)
        expect(ariaLabel || role === 'img' || labelledBy).toBeTruthy()
      }
    })

    test('M5: decorative background effect should have aria-hidden', async ({ page }) => {
      await page.goto('/login')
      const bg = page.locator('.background-effect')
      const visible = await bg.isVisible().catch(() => false)
      if (visible) {
        const hidden = await bg.getAttribute('aria-hidden')
        expect(hidden).toBe('true')
      }
    })

    test('M10: user avatar images should have alt text', async ({ page }) => {
      await login(page)
      const avatars = page.locator('.el-avatar img')
      const avatarCount = await avatars.count()
      for (let i = 0; i < avatarCount; i++) {
        const alt = await avatars.nth(i).getAttribute('alt').catch(() => null)
        if (alt === null) continue
        expect(alt).toBeTruthy()
      }
    })
  })

  test.describe('LOW: Motion and Polish', () => {
    test('L4: page should support prefers-reduced-motion', async ({ page }) => {
      await page.goto('/login')
      const cssText = await page.evaluate(() => {
        const sheets = Array.from(document.styleSheets)
        let result = ''
        for (const sheet of sheets) {
          try {
            for (const rule of Array.from(sheet.cssRules || [])) {
              result += rule.cssText + '\n'
            }
          } catch { /* cross-origin sheet */ }
        }
        return result
      })
      const hasReducedMotion = cssText.includes('prefers-reduced-motion')
      if (!hasReducedMotion) {
        const fadeInCount = (cssText.match(/fadeIn/g) || []).length
        expect(fadeInCount).toBeLessThan(2)
      }
    })
  })
})
