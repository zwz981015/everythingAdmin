import { describe, it, expect, beforeEach, vi } from 'vitest'
import { useLocale, SUPPORTED_LOCALES, DEFAULT_LOCALE, LOCALE_KEY } from '../useLocale'

const localStorageMock = (() => {
  let store: Record<string, string> = {}
  return {
    getItem: vi.fn((key: string) => store[key] ?? null),
    setItem: vi.fn((key: string, value: string) => { store[key] = value }),
    removeItem: vi.fn((key: string) => { delete store[key] }),
    clear: () => { store = {} }
  }
})()

Object.defineProperty(window, 'localStorage', { value: localStorageMock })

describe('useLocale', () => {
  beforeEach(() => {
    localStorageMock.clear()
    vi.clearAllMocks()
  })

  describe('当前语言', () => {
    it('从 localStorage 读取已保存的语言偏好', () => {
      localStorageMock.setItem(LOCALE_KEY, 'en')
      const { locale } = useLocale()
      expect(locale.value).toBe('en')
    })

    it('localStorage 无值时返回默认语言 (zh)', () => {
      const { locale } = useLocale()
      expect(locale.value).toBe(DEFAULT_LOCALE)
    })

    it('localStorage 中有不支持的语言代码时返回默认语言', () => {
      localStorageMock.setItem(LOCALE_KEY, 'fr')
      const { locale } = useLocale()
      expect(locale.value).toBe(DEFAULT_LOCALE)
    })
  })

  describe('切换语言', () => {
    it('setLocale 更新响应式 locale 值', () => {
      const { locale, setLocale } = useLocale()
      setLocale('en')
      expect(locale.value).toBe('en')
    })

    it('setLocale 将语言偏好持久化到 localStorage', () => {
      const { setLocale } = useLocale()
      setLocale('en')
      expect(localStorageMock.setItem).toHaveBeenCalledWith(LOCALE_KEY, 'en')
    })

    it('setLocale 传入不支持的语言时抛出错误', () => {
      const { setLocale } = useLocale()
      expect(() => setLocale('fr' as 'zh')).toThrow()
    })

    it('toggleLocale 在 zh/en 之间来回切换', () => {
      const { locale, toggleLocale } = useLocale()
      expect(locale.value).toBe('zh')
      toggleLocale()
      expect(locale.value).toBe('en')
      toggleLocale()
      expect(locale.value).toBe('zh')
    })

    it('当前为非默认语言时 toggleLocale 切换回默认语言', () => {
      localStorageMock.setItem(LOCALE_KEY, 'en')
      const { locale, toggleLocale } = useLocale()
      expect(locale.value).toBe('en')
      toggleLocale()
      expect(locale.value).toBe('zh')
    })
  })

  describe('SUPPORTED_LOCALES', () => {
    it('包含 zh 和 en', () => {
      expect(SUPPORTED_LOCALES).toEqual(['zh', 'en'])
    })
  })
})
