import { describe, it, expect, vi, beforeEach, beforeAll } from 'vitest'

const mockElMessageError = vi.fn()
const mockRouterPush = vi.fn()

// Use vi.hoisted to ensure variables are available in mock factories
const { requestInterceptorRef, requestErrorRef, responseInterceptorRef, responseErrorRef } = vi.hoisted(() => {
  return {
    requestInterceptorRef: { value: null as any },
    requestErrorRef: { value: null as any },
    responseInterceptorRef: { value: null as any },
    responseErrorRef: { value: null as any }
  }
})

vi.mock('axios', () => {
  const mockInstance = {
    interceptors: {
      request: {
        use: (onFulfilled: any, onRejected: any) => {
          requestInterceptorRef.value = onFulfilled
          requestErrorRef.value = onRejected
        }
      },
      response: {
        use: (onFulfilled: any, onRejected: any) => {
          responseInterceptorRef.value = onFulfilled
          responseErrorRef.value = onRejected
        }
      }
    }
  }
  return {
    default: {
      create: () => mockInstance
    }
  }
})

vi.mock('element-plus', () => ({
  ElMessage: {
    error: mockElMessageError,
    success: vi.fn()
  }
}))

vi.mock('@/router', () => ({
  default: {
    push: mockRouterPush
  }
}))

describe('API Request Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    localStorage.clear()
  })

  beforeAll(async () => {
    await import('../request')
  })

  const getRequestInterceptor = () => requestInterceptorRef.value
  const getRequestErrorInterceptor = () => requestErrorRef.value
  const getResponseInterceptor = () => responseInterceptorRef.value
  const getResponseErrorInterceptor = () => responseErrorRef.value

  describe('request interceptor', () => {
    it('should add Authorization header when token exists', () => {
      localStorage.setItem('token', 'my-jwt-token')
      const config = { headers: {} }

      const result = getRequestInterceptor()(config)

      expect(result.headers.Authorization).toBe('Bearer my-jwt-token')
    })

    it('should not add Authorization header when no token', () => {
      const config: { headers: Record<string, string> } = { headers: {} }

      getRequestInterceptor()(config)

      expect(config.headers.Authorization).toBeUndefined()
    })

    it('should reject on request error', async () => {
      const error = new Error('Request setup failed')
      await expect(getRequestErrorInterceptor()(error)).rejects.toThrow('Request setup failed')
    })
  })

  describe('response interceptor - success', () => {
    it('should return response data for successful code 200', () => {
      const response = {
        data: { code: 200, data: { id: 1 }, message: 'success' },
        config: {},
        headers: {}
      }

      const result = getResponseInterceptor()(response)
      expect(result).toEqual({ code: 200, data: { id: 1 }, message: 'success' })
    })

    it('should handle blob response directly', () => {
      const blobData = new Blob(['test'])
      const response = {
        data: blobData,
        config: { responseType: 'blob' },
        headers: { 'content-type': 'application/octet-stream' }
      }

      const result = getResponseInterceptor()(response)
      expect(result).toBe(blobData)
    })

    it('should reject blob response with JSON error content-type', async () => {
      const response = {
        data: '{"code":400,"message":"文件格式错误"}',
        config: { responseType: 'blob' },
        headers: { 'content-type': 'application/json' }
      }

      await expect(getResponseInterceptor()(response)).rejects.toThrow('文件格式错误')
      expect(mockElMessageError).toHaveBeenCalledWith('文件格式错误')
    })

    it('should reject blob response with invalid JSON', async () => {
      const response = {
        data: 'not-json',
        config: { responseType: 'blob' },
        headers: { 'content-type': 'application/json' }
      }

      await expect(getResponseInterceptor()(response)).rejects.toThrow('请求失败')
      expect(mockElMessageError).toHaveBeenCalledWith('请求失败')
    })
  })

  describe('response interceptor - errors', () => {
    it('should reject non-200 code with error message', async () => {
      const response = {
        data: { code: 400, message: '参数错误' },
        config: {},
        headers: {}
      }

      await expect(getResponseInterceptor()(response)).rejects.toThrow('参数错误')
      expect(mockElMessageError).toHaveBeenCalledWith('参数错误')
    })

    it('should use default message when none provided', async () => {
      const response = {
        data: { code: 500 },
        config: {},
        headers: {}
      }

      await expect(getResponseInterceptor()(response)).rejects.toThrow('请求失败')
      expect(mockElMessageError).toHaveBeenCalledWith('请求失败')
    })

    it('should redirect to login on 401 and clear token', async () => {
      localStorage.setItem('token', 'expired')
      const response = {
        data: { code: 401, message: '未授权' },
        config: {},
        headers: {}
      }

      await expect(getResponseInterceptor()(response)).rejects.toThrow()
      expect(localStorage.getItem('token')).toBeNull()
      expect(mockRouterPush).toHaveBeenCalledWith('/login')
    })
  })

  describe('response error interceptor', () => {
    it('should reject with error message', async () => {
      const error = new Error('Network Error')
      await expect(getResponseErrorInterceptor()(error)).rejects.toThrow('Network Error')
      expect(mockElMessageError).toHaveBeenCalledWith('Network Error')
    })

    it('should use default message for error without message', async () => {
      const error = {}
      await expect(getResponseErrorInterceptor()(error)).rejects.toBeDefined()
      expect(mockElMessageError).toHaveBeenCalledWith('网络错误')
    })
  })
})
