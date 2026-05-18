import { describe, it, expect, vi, beforeEach } from 'vitest'
import { useTheme } from '../useTheme'

describe('useTheme', () => {
  beforeEach(() => {
    localStorage.clear()
    document.documentElement.classList.remove('dark')
    vi.restoreAllMocks()
  })

  it('initializes with light theme by default', () => {
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: false, addEventListener: vi.fn(), removeEventListener: vi.fn()
    } as any)
    const { isDark, initTheme } = useTheme()
    initTheme()
    expect(isDark.value).toBe(false)
    expect(document.documentElement.classList.contains('dark')).toBe(false)
  })

  it('initializes with dark theme when system prefers dark', () => {
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: true, addEventListener: vi.fn(), removeEventListener: vi.fn()
    } as any)
    const { isDark, initTheme } = useTheme()
    initTheme()
    expect(isDark.value).toBe(true)
    expect(document.documentElement.classList.contains('dark')).toBe(true)
  })

  it('reads saved theme from localStorage', () => {
    localStorage.setItem('theme-mode', 'dark')
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: false, addEventListener: vi.fn(), removeEventListener: vi.fn()
    } as any)
    const { isDark, initTheme } = useTheme()
    initTheme()
    expect(isDark.value).toBe(true)
  })

  it('toggleTheme switches between light and dark', () => {
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: false, addEventListener: vi.fn(), removeEventListener: vi.fn()
    } as any)
    const { isDark, initTheme, toggleTheme } = useTheme()
    initTheme()
    expect(isDark.value).toBe(false)
    toggleTheme()
    expect(isDark.value).toBe(true)
    expect(document.documentElement.classList.contains('dark')).toBe(true)
    toggleTheme()
    expect(isDark.value).toBe(false)
  })

  it('setTheme sets specific mode', () => {
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: false, addEventListener: vi.fn(), removeEventListener: vi.fn()
    } as any)
    const { isDark, initTheme, setTheme } = useTheme()
    initTheme()
    setTheme('dark')
    expect(isDark.value).toBe(true)
    setTheme('light')
    expect(isDark.value).toBe(false)
  })

  it('persists theme to localStorage', () => {
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: false, addEventListener: vi.fn(), removeEventListener: vi.fn()
    } as any)
    const { initTheme, toggleTheme } = useTheme()
    initTheme()
    toggleTheme()
    expect(localStorage.getItem('theme-mode')).toBe('dark')
  })

  it('responds to system preference change when no saved preference', () => {
    let changeCallback: (e: { matches: boolean }) => void
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: false,
      addEventListener: vi.fn((_event: string, cb: any) => {
        changeCallback = cb
      }),
      removeEventListener: vi.fn()
    } as any)
    const { isDark, initTheme } = useTheme()
    initTheme()
    expect(isDark.value).toBe(false)

    changeCallback!({ matches: true })
    expect(isDark.value).toBe(true)
    expect(document.documentElement.classList.contains('dark')).toBe(true)
  })

  it('ignores system preference change when user has saved preference', () => {
    localStorage.setItem('theme-mode', 'light')
    let changeCallback: (e: { matches: boolean }) => void
    vi.spyOn(window, 'matchMedia').mockReturnValue({
      matches: false,
      addEventListener: vi.fn((_event: string, cb: any) => {
        changeCallback = cb
      }),
      removeEventListener: vi.fn()
    } as any)
    const { isDark, initTheme } = useTheme()
    initTheme()
    expect(isDark.value).toBe(false)

    changeCallback!({ matches: true })
    expect(isDark.value).toBe(false)
  })
})
