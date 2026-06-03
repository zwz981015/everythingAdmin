import { useI18n } from 'vue-i18n'

export const LOCALE_KEY = 'locale'
export const SUPPORTED_LOCALES = ['zh', 'en'] as const
export type SupportedLocale = (typeof SUPPORTED_LOCALES)[number]
export const DEFAULT_LOCALE: SupportedLocale = 'zh'

function isValidLocale(value: string): value is SupportedLocale {
  return SUPPORTED_LOCALES.includes(value as SupportedLocale)
}

export function useLocale() {
  const { locale } = useI18n()

  const initLocale = () => {
    const saved = localStorage.getItem(LOCALE_KEY)
    if (saved && isValidLocale(saved)) {
      locale.value = saved
    } else {
      locale.value = DEFAULT_LOCALE
    }
  }

  const setLocale = (value: SupportedLocale) => {
    if (!isValidLocale(value)) {
      throw new Error(`不支持的语言: ${value}`)
    }
    locale.value = value
    localStorage.setItem(LOCALE_KEY, value)
  }

  const toggleLocale = () => {
    const next = locale.value === 'zh' ? 'en' : 'zh'
    setLocale(next)
  }

  return {
    locale,
    initLocale,
    setLocale,
    toggleLocale
  }
}
