import { test, expect } from '@playwright/test'

test.describe('Security', () => {
  test.describe('Security Headers', () => {
    test('API responses include X-Content-Type-Options', async ({ request }) => {
      const resp = await request.get('/api/actuator/health')
      expect(resp.headers()['x-content-type-options']).toBe('nosniff')
    })

    test('API responses include X-Frame-Options', async ({ request }) => {
      const resp = await request.get('/api/actuator/health')
      expect(resp.headers()['x-frame-options']).toBe('DENY')
    })

    test('API responses include X-XSS-Protection', async ({ request }) => {
      const resp = await request.get('/api/actuator/health')
      expect(resp.headers()['x-xss-protection']).toBe('1; mode=block')
    })

    test('API responses include Strict-Transport-Security', async ({ request }) => {
      const resp = await request.get('/api/actuator/health')
      expect(resp.headers()['strict-transport-security']).toBeDefined()
    })

    test('API responses include Referrer-Policy', async ({ request }) => {
      const resp = await request.get('/api/actuator/health')
      expect(resp.headers()['referrer-policy']).toBe('strict-origin-when-cross-origin')
    })

    test('API responses include Cache-Control', async ({ request }) => {
      const resp = await request.get('/api/actuator/health')
      expect(resp.headers()['cache-control']).toBeDefined()
    })
  })

  test.describe('Rate Limiting', () => {
    test('login endpoint enforces rate limiting', async ({ request }) => {
      let blockedCount = 0

      for (let i = 0; i < 15; i++) {
        const resp = await request.post('/api/auth/login', {
          data: { username: `test-${i}`, password: 'wrong' },
          failOnStatusCode: false,
        })
        if (resp.status() === 429) {
          blockedCount++
        }
      }

      expect(blockedCount, `rate limiting blocked ${blockedCount} requests`).toBeGreaterThan(0)
    })
  })

  test.describe('CORS Protection', () => {
    test('rejects requests from disallowed origins', async ({ request }) => {
      const resp = await request.get('/api/auth/login', {
        headers: { Origin: 'https://evil.example.com' },
        failOnStatusCode: false,
      })
      expect(resp.status()).toBe(403)
    })

    test('allows requests from same origin', async ({ request }) => {
      const resp = await request.get('/api/auth/login', {
        headers: { Origin: 'http://localhost:5173' },
        failOnStatusCode: false,
      })
      expect(resp.status()).toBeLessThan(403)
    })
  })
})
