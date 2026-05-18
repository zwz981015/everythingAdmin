import { describe, it, expect } from 'vitest'
import zh from '../locales/zh'
import en from '../locales/en'

function getAllKeys(obj: Record<string, unknown>, prefix = ''): string[] {
  return Object.entries(obj).flatMap(([key, value]) => {
    const fullKey = prefix ? `${prefix}.${key}` : key
    if (typeof value === 'object' && value !== null && !Array.isArray(value)) {
      return [fullKey, ...getAllKeys(value as Record<string, unknown>, fullKey)]
    }
    return [fullKey]
  })
}

describe('locale 翻译文件', () => {
  describe('键结构一致性', () => {
    it('zh 和 en 拥有相同的顶层模块', () => {
      const zhKeys = Object.keys(zh).sort()
      const enKeys = Object.keys(en).sort()
      expect(zhKeys).toEqual(enKeys)
    })

    it('zh 和 en 拥有完全相同的所有键路径', () => {
      const zhAllKeys = getAllKeys(zh).sort()
      const enAllKeys = getAllKeys(en).sort()
      expect(zhAllKeys).toEqual(enAllKeys)
    })
  })

  describe('必需模块', () => {
    const requiredModules = [
      'common', 'route', 'dashboard', 'login',
      'user', 'role', 'menu', 'dept', 'dict',
      'config', 'logLogin', 'logOperation', 'online',
      'file', 'profile', 'monitor', 'notification',
      'cache', 'export', 'error'
    ]

    requiredModules.forEach((mod) => {
      it(`zh 包含 '${mod}' 模块`, () => {
        expect(zh).toHaveProperty(mod)
      })
      it(`en 包含 '${mod}' 模块`, () => {
        expect(en).toHaveProperty(mod)
      })
    })
  })

  describe('login 模块内容', () => {
    const requiredKeys = [
      'login.brandSubtitle',
      'login.welcomeBack',
      'login.pleaseLogin',
      'login.usernamePlaceholder',
      'login.passwordPlaceholder',
      'login.captchaPlaceholder',
      'login.rememberMe',
      'login.forgotPassword',
      'login.loginButton',
      'login.noAccount',
      'login.registerNow',
      'login.loginSuccess',
      'login.loginFailed',
      'login.captchaFailed',
      'login.usernameRequired',
      'login.usernameLength',
      'login.passwordRequired',
      'login.passwordLength',
      'login.feature1',
      'login.feature2',
      'login.feature3',
      'login.captchaRefresh'
    ]

    requiredKeys.forEach((key) => {
      it(`包含键: ${key}`, () => {
        const parts = key.split('.')
        let current: Record<string, unknown> = zh
        for (const part of parts) {
          expect(current).toHaveProperty(part)
          current = current[part] as Record<string, unknown>
        }
      })
    })
  })

  describe('error 模块内容', () => {
    it('包含 notFound 和 goHome', () => {
      expect(zh.error).toHaveProperty('notFound')
      expect(zh.error).toHaveProperty('goHome')
      expect(en.error).toHaveProperty('notFound')
      expect(en.error).toHaveProperty('goHome')
    })
  })
})
