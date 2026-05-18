import { ref } from 'vue'

export type ThemeMode = 'light' | 'dark'

const THEME_KEY = 'theme-mode'
const isDark = ref(false)
let userSetPreference = false

function applyClass(dark: boolean) {
  const html = document.documentElement
  if (dark) {
    html.classList.add('dark')
  } else {
    html.classList.remove('dark')
  }
}

export function useTheme() {
  const initTheme = () => {
    const saved = localStorage.getItem(THEME_KEY) as ThemeMode | null
    if (saved) {
      userSetPreference = true
      isDark.value = saved === 'dark'
    } else {
      userSetPreference = false
      isDark.value = window.matchMedia('(prefers-color-scheme: dark)').matches
    }
    applyClass(isDark.value)

    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
      if (!userSetPreference) {
        isDark.value = e.matches
        applyClass(isDark.value)
      }
    })
  }

  const toggleTheme = () => {
    userSetPreference = true
    isDark.value = !isDark.value
    applyClass(isDark.value)
    localStorage.setItem(THEME_KEY, isDark.value ? 'dark' : 'light')
  }

  const setTheme = (mode: ThemeMode) => {
    userSetPreference = true
    isDark.value = mode === 'dark'
    applyClass(isDark.value)
    localStorage.setItem(THEME_KEY, mode)
  }

  return {
    isDark,
    initTheme,
    toggleTheme,
    setTheme
  }
}
