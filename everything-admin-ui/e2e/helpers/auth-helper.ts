import type { Page } from '@playwright/test'

const ROUTE_MAP: Record<string, string> = {
  '用户管理': '/system/user',
  '角色管理': '/system/role',
  '菜单管理': '/system/menu',
  '部门管理': '/system/dept',
}

export async function login(page: Page, username = 'admin', password = 'admin123') {
  await page.goto('/login')
  await page.getByRole('textbox', { name: '请输入用户名' }).fill(username)
  await page.getByRole('textbox', { name: '请输入密码' }).fill(password)
  await page.getByRole('button', { name: '登 录' }).click()
  await page.waitForURL('**/dashboard', { timeout: 15000 })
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
