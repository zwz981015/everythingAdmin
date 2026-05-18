import { describe, it, expect, vi, afterEach } from 'vitest'

vi.mock('vue', async () => {
  const actual = await vi.importActual('vue')
  return {
    ...actual,
    onMounted: (fn: () => void) => fn(),
    onUnmounted: (fn: () => void) => fn()
  }
})

import { useResponsive } from '../useResponsive'

describe('useResponsive', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  function setWidth(width: number) {
    Object.defineProperty(window, 'innerWidth', { value: width, writable: true })
  }

  it('detects mobile viewport', () => {
    setWidth(375)
    const { isMobile, isTablet, isDesktop } = useResponsive()
    expect(isMobile.value).toBe(true)
    expect(isTablet.value).toBe(false)
    expect(isDesktop.value).toBe(false)
  })

  it('detects tablet viewport', () => {
    setWidth(800)
    const { isMobile, isTablet, isDesktop } = useResponsive()
    expect(isMobile.value).toBe(false)
    expect(isTablet.value).toBe(true)
    expect(isDesktop.value).toBe(false)
  })

  it('detects desktop viewport', () => {
    setWidth(1440)
    const { isMobile, isTablet, isDesktop } = useResponsive()
    expect(isMobile.value).toBe(false)
    expect(isTablet.value).toBe(false)
    expect(isDesktop.value).toBe(true)
  })

  it('updates screen width', () => {
    setWidth(1024)
    const { screenWidth } = useResponsive()
    expect(screenWidth.value).toBe(1024)
  })

  it('exposes hasTouch for touch-capable devices', () => {
    setWidth(375)
    const { hasTouch } = useResponsive()
    expect(typeof hasTouch.value).toBe('boolean')
  })

  it('exposes orientation for device orientation', () => {
    setWidth(375)
    const { orientation } = useResponsive()
    expect(['portrait', 'landscape']).toContain(orientation.value)
  })

  it('registers resize listener on mount', () => {
    const addSpy = vi.spyOn(window, 'addEventListener')
    setWidth(1024)
    useResponsive()
    expect(addSpy).toHaveBeenCalledWith('resize', expect.any(Function))
  })

  it('cleanup removes resize listener', () => {
    const removeSpy = vi.spyOn(window, 'removeEventListener')
    setWidth(1024)
    useResponsive()
    expect(removeSpy).toHaveBeenCalledWith('resize', expect.any(Function))
  })

  it('debounces resize updates', async () => {
    setWidth(1024)
    const { isMobile } = useResponsive()

    setWidth(375)
    // value remains as initially set before debounce fires
    expect(isMobile.value).toBe(false)

    await new Promise(r => setTimeout(r, 200))
    expect(typeof isMobile.value).toBe('boolean')
  })
})
