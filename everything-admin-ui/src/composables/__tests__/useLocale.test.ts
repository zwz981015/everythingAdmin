import { describe, it, expect, beforeEach, vi } from 'vitest'

const store = vi.hoisted(() => {
  let s: Record<string, string> = {}
  return {
    getItem: vi.fn((key: string) => s[key] ?? null),
    setItem: vi.fn((key: string, value: string) => { s[key] = value }),
    removeItem: vi.fn((key: string) => { delete s[key] }),
    clear: () => { s = {} }
  }
})

vi.stubGlobal('localStorage', store)

let useLocale: typeof import('../useLocale').useLocale
let SUPPORTED_LOCALES: typeof import('../useLocale').SUPPORTED_LOCALES
let DEFAULT_LOCALE: typeof import('../useLocale').DEFAULT_LOCALE
let LOCALE_KEY: typeof import('../useLocale').LOCALE_KEY

beforeAll(async () => {
  const mod = await import('../useLocale')
  useLocale = mod.useLocale
  SUPPORTED_LOCALES = mod.SUPPORTED_LOCALES
  DEFAULT_LOCALE = mod.DEFAULT_LOCALE
  LOCALE_KEY = mod.LOCALE_KEY
})

describe('useLocale', () => {
  beforeEach(() => {
    store.clear()
    vi.clearAllMocks()
    useLocale().initLocale()
  })

  describe('当前语言', () => {
    it('从 localStorage 读取已保存的语言偏好', () => {
      store.setItem(LOCALE_KEY, 'en')
      const { locale, initLocale } = useLocale()
      initLocale()
      expect(locale.value).toBe('en')
    })

    it('localStorage 无值时返回默认语言 (zh)', () => {
      expect(useLocale().locale.value).toBe(DEFAULT_LOCALE)
    })

    it('localStorage 中有不支持的语言代码时返回默认语言', () => {
      store.setItem(LOCALE_KEY, 'fr')
      expect(useLocale().locale.value).toBe(DEFAULT_LOCALE)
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
      expect(store.setItem).toHaveBeenCalledWith(LOCALE_KEY, 'en')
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
      const { setLocale, locale, toggleLocale } = useLocale()
      setLocale('en')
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
