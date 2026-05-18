import { ref, readonly, onMounted, onUnmounted } from 'vue'

const MOBILE_BREAKPOINT = 768
const TABLET_BREAKPOINT = 1024
const DEBOUNCE_MS = 150

export function useResponsive() {
  const isMobile = ref(false)
  const isTablet = ref(false)
  const isDesktop = ref(true)
  const screenWidth = ref(0)
  const hasTouch = ref(false)
  const orientation = ref<'portrait' | 'landscape'>('landscape')

  let timer: ReturnType<typeof setTimeout> | null = null

  const update = () => {
    screenWidth.value = window.innerWidth
    isMobile.value = window.innerWidth < MOBILE_BREAKPOINT
    isTablet.value = window.innerWidth >= MOBILE_BREAKPOINT && window.innerWidth < TABLET_BREAKPOINT
    isDesktop.value = window.innerWidth >= TABLET_BREAKPOINT
    hasTouch.value = 'ontouchstart' in window || navigator.maxTouchPoints > 0
    orientation.value = window.innerWidth > window.innerHeight ? 'landscape' : 'portrait'
  }

  const debouncedUpdate = () => {
    if (timer) clearTimeout(timer)
    timer = setTimeout(update, DEBOUNCE_MS)
  }

  onMounted(() => {
    update()
    window.addEventListener('resize', debouncedUpdate)
  })

  onUnmounted(() => {
    if (timer) clearTimeout(timer)
    window.removeEventListener('resize', debouncedUpdate)
  })

  return {
    isMobile: readonly(isMobile),
    isTablet: readonly(isTablet),
    isDesktop: readonly(isDesktop),
    screenWidth: readonly(screenWidth),
    hasTouch: readonly(hasTouch),
    orientation: readonly(orientation)
  }
}
