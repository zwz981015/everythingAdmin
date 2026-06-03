import type { Page, APIRequestContext } from '@playwright/test'
import * as fs from 'fs'
import * as path from 'path'

const ROUTE_MAP: Record<string, string> = {
  '用户管理': '/system/user',
  '角色管理': '/system/role',
  '菜单管理': '/system/menu',
  '部门管理': '/system/dept',
  '表单管理': '/system/form',
  '表单数据': '/system/form-data',
}

const AUTH_FILE = path.join(process.cwd(), 'playwright/.auth/user.json')

interface LoginResult {
  code: number
  message: string
  data: {
    token: string
    userInfo: Record<string, unknown>
  }
}

/**
 * Get the auth token from the saved storage state file.
 * Falls back to API login if the file doesn't exist.
 */
export async function getAuthToken(request: APIRequestContext): Promise<string> {
  try {
    if (fs.existsSync(AUTH_FILE)) {
      const state = JSON.parse(fs.readFileSync(AUTH_FILE, 'utf-8'))
      const origin = state.origins?.[0]
      if (origin) {
        const tokenEntry = origin.localStorage?.find((e: { name: string }) => e.name === 'token')
        if (tokenEntry?.value) return tokenEntry.value
      }
    }
  } catch {
    // Fall through to API login
  }
  return apiLogin(request)
}

/**
 * Login via API and return the JWT token.
 */
export async function apiLogin(request: APIRequestContext, username = 'admin', password = 'admin123'): Promise<string> {
  // Get captcha (if enabled)
  let captchaKey = ''
  let captchaCode = ''
  try {
    const captchaRes = await request.get('/api/system/captcha/generate', { failOnStatusCode: false })
    if (captchaRes.ok()) {
      const captchaJson = await captchaRes.json()
      if (captchaJson.data) {
        captchaKey = captchaJson.data.captchaKey || ''
        captchaCode = captchaJson.data.code || ''
      }
    }
  } catch {
    // Captcha disabled
  }

  // Login
  const loginBody: Record<string, string> = { username, password }
  if (captchaKey && captchaCode) {
    loginBody.captchaKey = captchaKey
    loginBody.captchaCode = captchaCode
  }

  const loginRes = await request.post('/api/auth/login', { data: loginBody })
  const loginJson: LoginResult = await loginRes.json()

  if (loginJson.code !== 200 || !loginJson.data?.token) {
    throw new Error(`API login failed: ${loginJson.message || 'unknown error'}`)
  }

  return loginJson.data.token
}

/**
 * Login via UI - injects token into localStorage.
 * Use this when you need a browser page to be authenticated
 * (e.g., for auth.spec.ts login/logout flow tests).
 */
export async function login(page: Page, username = 'admin', password = 'admin123') {
  const token = await apiLogin(page.request, username, password)

  await page.goto('/login')
  await page.evaluate((token) => {
    localStorage.setItem('token', token)
  }, token)

  await page.goto('/dashboard')
  await page.waitForLoadState('networkidle')
}

export async function logout(page: Page) {
  await openUserMenu(page)
  await page.getByRole('menuitem', { name: '退出登录' }).click()
  await page.waitForURL('**/login', { timeout: 10000 })
}

export async function openUserMenu(page: Page) {
  const isMobile = page.viewportSize()?.width !== undefined && page.viewportSize()!.width < 768
  if (isMobile) {
    await page.locator('.user-dropdown, .el-avatar, .avatar').first().click({ force: true })
  } else {
    await page.getByRole('button', { name: '管理员' }).click()
  }
  await page.waitForTimeout(300)
}

export async function navigateTo(page: Page, parentMenu: string, subMenu: string) {
  const route = ROUTE_MAP[subMenu]
  if (route) {
    await page.goto(route)
    await page.waitForTimeout(300)
  }
}
