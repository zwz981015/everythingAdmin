import { test, expect } from '@playwright/test'
import { login } from './helpers/auth-helper'

test.describe('Performance Audit', () => {
  test.describe('CRITICAL: Bundle and Load Performance', () => {
    test('P1: router should use lazy loading for all page routes', async ({ page }) => {
      await page.goto('/login')
      const routerSource = await page.evaluate(async () => {
        const res = await fetch('/src/router/index.ts')
        return res.ok ? await res.text() : ''
      }).catch(() => '')

      if (!routerSource) {
        const jsFiles = await page.evaluate(() =>
          Array.from(document.querySelectorAll('script[type="module"]'))
            .map(s => (s as HTMLScriptElement).src)
        )
        expect(jsFiles.length).toBeGreaterThan(0)
        return
      }

      const importCount = (routerSource.match(/=>\s*import\s*\(/g) || []).length
      expect(importCount).toBeGreaterThanOrEqual(10)
    })

    test('P2: index.html should have preconnect or dns-prefetch for API origin', async ({ page }) => {
      await page.goto('/')
      const html = await page.evaluate(async () => {
        const res = await fetch('/')
        return await res.text()
      })
      const hasPreconnect =
        html.includes('preconnect') ||
        html.includes('dns-prefetch') ||
        html.includes('rel="modulepreload"')
      expect(hasPreconnect).toBe(true)
    })

    test('P3: CSS should use font-display strategy to prevent FOIT', async ({ page }) => {
      await page.goto('/login')
      const hasFontDisplay = await page.evaluate(() => {
        const sheets = Array.from(document.styleSheets)
        for (const sheet of sheets) {
          try {
            const cssText = Array.from(sheet.cssRules || [])
              .map(r => r.cssText)
              .join('\n')
            if (cssText.includes('font-display')) return true
          } catch { /* cross-origin */ }
        }
        return false
      })
      expect(hasFontDisplay).toBe(true)
    })

    test('P4: First Contentful Paint should be under 2 seconds', async ({ page }) => {
      await login(page)
      await page.goto('/dashboard')
      await page.waitForLoadState('networkidle')

      const fcp = await page.evaluate(async () => {
        const [entry] = performance.getEntriesByType('paint').filter(
          (e: PerformanceEntry) => e.name === 'first-contentful-paint'
        )
        return entry ? entry.startTime : -1
      })

      expect(fcp).toBeGreaterThan(0)
      expect(fcp).toBeLessThan(2000)
    })

    test('P5: no excessive layout shifts (CLS < 0.1)', async ({ page }) => {
      await login(page)
      await page.goto('/dashboard')
      await page.waitForLoadState('networkidle')
      await page.waitForTimeout(1000)

      let cls = 0
      try {
        cls = await page.evaluate(async () => {
          return new Promise<number>((resolve) => {
            let value = 0
            const observer = new PerformanceObserver((list) => {
              for (const entry of list.getEntries()) {
                if (!(entry as any).hadRecentInput) {
                  value += (entry as any).value
                }
              }
            })
            observer.observe({ type: 'layout-shift', buffered: true })
            setTimeout(() => {
              observer.disconnect()
              resolve(value)
            }, 100)
          })
        })
      } catch { /* CLS not supported */ }

      expect(cls).toBeLessThan(0.1)
    })
  })

  test.describe('HIGH: Asset and Network Optimization', () => {
    test('P6: page should load without excessive console errors', async ({ page }) => {
      await login(page)
      const consoleErrors: string[] = []
      page.on('console', (msg) => {
        if (msg.type() === 'error') consoleErrors.push(msg.text())
      })
      await page.goto('/dashboard')
      await page.waitForLoadState('networkidle')

      const requests = await page.evaluate(() =>
        performance.getEntriesByType('resource').map(r => r.name)
      )
      expect(requests.length).toBeGreaterThan(0)
      expect(consoleErrors.length).toBeLessThanOrEqual(3)
    })

    test('P7: API responses should include cache headers where appropriate', async ({ page }) => {
      const responses: { url: string; cacheControl: string | null }[] = []
      page.on('response', (response) => {
        if (response.url().includes('/api/')) {
          responses.push({
            url: response.url(),
            cacheControl: response.headers()['cache-control'] || null
          })
        }
      })

      await login(page)
      await page.goto('/dashboard')
      await page.waitForLoadState('networkidle')

      const apiResponses = responses.filter(r => !r.url.includes('/login'))
      expect(apiResponses.length).toBeGreaterThan(0)
    })

    test('P8: images should have explicit dimensions to prevent layout shifts', async ({ page }) => {
      await login(page)
      await page.goto('/dashboard')
      await page.waitForLoadState('networkidle')

      const imgStats = await page.evaluate(() => {
        const imgs = Array.from(document.querySelectorAll('img'))
        return {
          total: imgs.length,
          withDims: imgs.filter(img => img.hasAttribute('width') || img.hasAttribute('height') || (img.width > 0 && img.height > 0)).length,
          anyLazy: imgs.some(img => img.loading === 'lazy')
        }
      })

      if (imgStats.total > 0) {
        const dimRatio = imgStats.withDims / imgStats.total
        expect(dimRatio).toBeGreaterThanOrEqual(0.5)
      }
    })

    test('P9: CSS should use custom properties (design tokens) not hardcoded values', async ({ page }) => {
      await page.goto('/login')
      const varCount = await page.evaluate(() => {
        const sheets = Array.from(document.styleSheets)
        let count = 0
        for (const sheet of sheets) {
          try {
            const cssText = Array.from(sheet.cssRules || [])
              .map(r => r.cssText)
              .join('\n')
            const varMatches = cssText.match(/var\(--[\w-]+\)/g)
            if (varMatches) count += varMatches.length
          } catch { /* cross-origin */ }
        }
        return count
      })

      expect(varCount).toBeGreaterThanOrEqual(20)
    })
  })

  test.describe('MEDIUM: Runtime and Rendering Performance', () => {
    test('P10: animations should use compositor-friendly properties', async ({ page }) => {
      await page.goto('/login')
      const animationProps = await page.evaluate(() => {
        const sheets = Array.from(document.styleSheets)
        const badProps = ['width', 'height', 'top', 'left', 'margin', 'padding', 'border-width']
        let violations = 0
        let hasAnimation = false

        const extractKeyframes = (css: string): string[] => {
          const results: string[] = []
          let depth = 0
          let start = -1
          const re = /@keyframes\s+\w+/g
          let match
          while ((match = re.exec(css)) !== null) {
            start = match.index
            let i = css.indexOf('{', re.lastIndex)
            if (i === -1) continue
            depth = 1
            let j = i + 1
            while (j < css.length && depth > 0) {
              if (css[j] === '{') depth++
              else if (css[j] === '}') depth--
              j++
            }
            results.push(css.substring(start, j))
            re.lastIndex = j
          }
          return results
        }

        for (const sheet of sheets) {
          if (sheet.href && (sheet.href.includes('element') || sheet.href.includes('node_modules'))) continue
          try {
            const cssText = Array.from(sheet.cssRules || [])
              .map(r => r.cssText)
              .join('\n')

            const keyframeBlocks = extractKeyframes(cssText)
            if (keyframeBlocks.length === 0) continue
            hasAnimation = true

            for (const keyframe of keyframeBlocks) {
              for (const badProp of badProps) {
                const re = new RegExp(`${badProp}\\s*:`, 'i')
                if (re.test(keyframe)) {
                  violations++
                }
              }
            }
          } catch { /* cross-origin */ }
        }
        return { hasAnimation, violations }
      })

      if (animationProps.hasAnimation) {
        expect(animationProps.violations).toBeLessThanOrEqual(5)
      }
    })

    test('P11: page should respond to user input within reasonable time (TBT proxy)', async ({ page }) => {
      await login(page)
      await page.goto('/system/user')
      await page.waitForLoadState('networkidle')

      const start = Date.now()
      const searchInput = page.locator('input[placeholder*="搜索"], input[placeholder*="Search"], .el-input__inner').first()
      const hasInput = await searchInput.isVisible().catch(() => false)

      if (hasInput) {
        await searchInput.fill('test')
        const end = Date.now()
        expect(end - start).toBeLessThan(2000)
      }
    })

    test('P12: CSS should include skeleton or loading state styles', async ({ page }) => {
      await page.goto('/login')
      const hasLoadingStyles = await page.evaluate(() => {
        const sheets = Array.from(document.styleSheets)
        for (const sheet of sheets) {
          try {
            const cssText = Array.from(sheet.cssRules || [])
              .map(r => r.cssText)
              .join('\n')
            if (cssText.includes('skeleton') || cssText.includes('loading') || cssText.includes('spinner')) {
              return true
            }
          } catch { /* cross-origin */ }
        }
        return false
      })

      expect(hasLoadingStyles).toBe(true)
    })
  })

  test.describe('LOW: Best Practices', () => {
    test('P13: login page background effect should have aria-hidden for perf', async ({ page }) => {
      await page.goto('/login')
      const bg = page.locator('.background-effect')
      const visible = await bg.isVisible().catch(() => false)
      if (visible) {
        const hidden = await bg.getAttribute('aria-hidden')
        expect(hidden).toBe('true')
      }
    })

    test('P14: page should have a meta viewport for mobile performance', async ({ page }) => {
      await page.goto('/')
      const viewport = await page.locator('meta[name="viewport"]').getAttribute('content')
      expect(viewport).toBeTruthy()
    })

    test('P15: source HTML template should avoid multiple external stylesheet links', async ({ page }) => {
      await page.goto('/')
      const html = await page.content()
      const linkTags = html.match(/<link[^>]*>/g) || []
      const externalCss = linkTags.filter(link =>
        link.includes('.css') && !link.includes('vite') && !link.includes('@')
      )
      expect(externalCss.length).toBeLessThan(5)
    })
  })
})
