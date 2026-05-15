import { describe, it, expect, vi, beforeEach } from 'vitest'

const mockActivate = vi.fn()
const mockDeactivate = vi.fn()
const mockSubscribe = vi.fn().mockReturnValue({ unsubscribe: vi.fn() })

vi.mock('@stomp/stompjs', () => ({
  Client: vi.fn().mockImplementation((config) => {
    mockClientConfig = config
    return {
      active: false,
      activate: mockActivate,
      deactivate: mockDeactivate,
      subscribe: mockSubscribe
    }
  })
}))

vi.mock('sockjs-client', () => ({
  default: vi.fn().mockImplementation(() => ({}))
}))

vi.mock('@/stores/user', () => ({
  useUserStore: () => ({ token: 'test-jwt-token' })
}))

vi.mock('vue', async () => {
  const actual = await vi.importActual('vue')
  return {
    ...actual,
    onUnmounted: vi.fn()
  }
})

let mockClientConfig: any

describe('useWebSocket Composable', () => {
  beforeEach(() => {
    vi.clearAllMocks()
    vi.resetModules()
    mockClientConfig = null
  })

  describe('connect', () => {
    it('should create STOMP client with correct config', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { connect } = useWebSocket()

      connect(vi.fn())

      expect(mockClientConfig).toBeDefined()
      expect(mockClientConfig.connectHeaders).toEqual({
        Authorization: 'Bearer test-jwt-token'
      })
      expect(mockClientConfig.reconnectDelay).toBe(5000)
    })

    it('should call activate on connect', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { connect } = useWebSocket()

      connect(vi.fn())

      expect(mockActivate).toHaveBeenCalled()
    })
  })

  describe('disconnect', () => {
    it('should deactivate client and reset connected state after connect', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { connect, disconnect, connected } = useWebSocket()

      connect(vi.fn())
      disconnect()

      expect(mockDeactivate).toHaveBeenCalled()
      expect(connected.value).toBe(false)
    })

    it('should handle disconnect when not connected', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { disconnect, connected } = useWebSocket()

      // Should not throw when client is null
      disconnect()

      expect(connected.value).toBe(false)
    })
  })

  describe('connected ref', () => {
    it('should start as false', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { connected } = useWebSocket()

      expect(connected.value).toBe(false)
    })
  })

  describe('onConnect callback', () => {
    it('should set connected to true and subscribe to notifications', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { connect, connected } = useWebSocket()

      const onMessage = vi.fn()
      connect(onMessage)

      if (mockClientConfig?.onConnect) {
        mockClientConfig.onConnect()
      }

      expect(connected.value).toBe(true)
      expect(mockSubscribe).toHaveBeenCalledWith(
        '/user/queue/notifications',
        onMessage
      )
    })
  })

  describe('onDisconnect callback', () => {
    it('should set connected to false', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { connect, connected } = useWebSocket()

      connect(vi.fn())

      if (mockClientConfig?.onDisconnect) {
        mockClientConfig.onDisconnect()
      }

      expect(connected.value).toBe(false)
    })
  })

  describe('onStompError callback', () => {
    it('should set connected to false on STOMP error', async () => {
      const { useWebSocket } = await import('../useWebSocket')
      const { connect, connected } = useWebSocket()

      connect(vi.fn())

      if (mockClientConfig?.onConnect) {
        mockClientConfig.onConnect()
      }
      expect(connected.value).toBe(true)

      if (mockClientConfig?.onStompError) {
        mockClientConfig.onStompError()
      }

      expect(connected.value).toBe(false)
    })
  })
})
