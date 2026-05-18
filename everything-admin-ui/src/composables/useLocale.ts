import { ref } from 'vue'

export const LOCALE_KEY = 'locale'
export const SUPPORTED_LOCALES = ['zh', 'en'] as const
export type SupportedLocale = (typeof SUPPORTED_LOCALES)[number]
export const DEFAULT_LOCALE: SupportedLocale = 'zh'

function isValidLocale(value: string): value is SupportedLocale {
  return SUPPORTED_LOCALES.includes(value as SupportedLocale)
}

function getInitialLocale(): SupportedLocale {
  const saved = localStorage.getItem(LOCALE_KEY)
  if (saved && isValidLocale(saved)) {
    return saved
  }
  return DEFAULT_LOCALE
}

const locale = ref<SupportedLocale>(getInitialLocale())

export function useLocale() {
  const initLocale = () => {
    locale.value = getInitialLocale()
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
