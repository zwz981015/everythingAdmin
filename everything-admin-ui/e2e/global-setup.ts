import { fileURLToPath } from 'url'
import { dirname, join } from 'path'
import * as fs from 'fs'

const __filename = fileURLToPath(import.meta.url)
const __dirname = dirname(__filename)
const AUTH_FILE = join(__dirname, '../playwright/.auth/user.json')

async function globalSetup(config: { use: { baseURL?: string } }) {
  const baseURL = config.use?.baseURL || 'http://localhost:5173'
  fs.mkdirSync(dirname(AUTH_FILE), { recursive: true })

  // Login via API using fetch
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }

  // Get captcha (if enabled)
  let captchaKey = ''
  let captchaCode = ''
  try {
    const captchaRes = await fetch(`${baseURL}/api/system/captcha/generate`)
    if (captchaRes.ok) {
      const captchaJson = await captchaRes.json()
      if (captchaJson.data) {
        captchaKey = captchaJson.data.captchaKey || ''
        captchaCode = captchaJson.data.code || ''
      }
    }
  } catch {
    // Captcha disabled
  }

  // Login
  const loginBody: Record<string, string> = { username: 'admin', password: 'admin123' }
  if (captchaKey && captchaCode) {
    loginBody.captchaKey = captchaKey
    loginBody.captchaCode = captchaCode
  }

  const loginRes = await fetch(`${baseURL}/api/auth/login`, {
    method: 'POST',
    headers,
    body: JSON.stringify(loginBody),
  })
  const loginJson = await loginRes.json()

  if (loginJson.code !== 200 || !loginJson.data?.token) {
    throw new Error(`Global setup login failed: ${loginJson.message || 'unknown error'}`)
  }

  // Save storage state
  const storageState = {
    cookies: [],
    origins: [
      {
        origin: baseURL,
        localStorage: [
          { name: 'token', value: loginJson.data.token },
          { name: 'userInfo', value: JSON.stringify(loginJson.data.userInfo) },
        ],
      },
    ],
  }

  fs.writeFileSync(AUTH_FILE, JSON.stringify(storageState, null, 2))
}

export default globalSetup
