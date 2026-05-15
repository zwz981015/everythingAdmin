import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import NotificationBell from '../NotificationBell.vue'

const mockConnect = vi.fn()
const mockDisconnect = vi.fn()
const mockFetchUnreadCount = vi.fn()
const mockMarkAsRead = vi.fn()
const mockMarkAllAsRead = vi.fn()
const mockPush = vi.fn()

vi.mock('@/composables/useWebSocket', () => ({
  useWebSocket: () => ({
    connected: { value: false },
    connect: mockConnect,
    disconnect: mockDisconnect
  })
}))

vi.mock('@/stores/notification', () => ({
  useNotificationStore: () => ({
    unreadCount: 3,
    fetchUnreadCount: mockFetchUnreadCount,
    markAsRead: mockMarkAsRead,
    markAllAsRead: mockMarkAllAsRead
  })
}))

vi.mock('@/api/modules/notification', () => ({
  notificationApi: {
    list: vi.fn().mockResolvedValue({ data: { records: [], total: 0 } }),
    markAsRead: vi.fn(),
    markAllAsRead: vi.fn()
  }
}))

vi.mock('vue-router', () => ({
  useRouter: () => ({ push: mockPush })
}))

vi.mock('vue-i18n', () => ({
  useI18n: () => ({
    t: (key: string, params?: Record<string, unknown>) => {
      if (params) return `${key}(${JSON.stringify(params)})`
      const map: Record<string, string> = {
        'notification.title': '通知',
        'notification.markAllRead': '全部已读',
        'notification.viewAll': '查看全部',
        'notification.noNotifications': '暂无通知',
        'notification.typeSystem': '系统',
        'notification.typeMessage': '消息',
        'notification.typeTodo': '待办',
        'notification.typeUnknown': '未知',
        'notification.justNow': '刚刚',
        'notification.minutesAgo': '{n}分钟前',
        'notification.hoursAgo': '{n}小时前',
        'notification.daysAgo': '{n}天前'
      }
      return map[key] || key
    }
  })
}))

describe('NotificationBell Component', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  const mountComponent = () =>
    mount(NotificationBell, {
      global: {
        stubs: {
          'el-badge': { template: '<span class="badge"><slot /></span>', props: ['value', 'max', 'hidden'] },
          'el-icon': { template: '<span class="el-icon"><slot /></span>', props: ['size'] },
          'el-popover': {
            template: '<div class="popover"><slot /><slot name="reference" /></div>',
            props: ['trigger', 'width', 'placement', 'showAfter', 'hideAfter']
          },
          'el-button': {
            template: '<button class="el-button" @click="$emit(\'click\')"><slot /></button>',
            props: ['type', 'link', 'size', 'disabled']
          },
          'el-empty': { template: '<div class="el-empty"><slot /></div>', props: ['description', 'imageSize'] },
          'el-tag': { template: '<span class="el-tag"><slot /></span>', props: ['type', 'size', 'effect'] }
        }
      }
    })

  it('should render notification bell', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('.popover').exists()).toBe(true)
  })

  it('should fetch unread count on mount', () => {
    mountComponent()
    expect(mockFetchUnreadCount).toHaveBeenCalled()
  })

  it('should connect to WebSocket on mount', () => {
    mountComponent()
    expect(mockConnect).toHaveBeenCalled()
  })

  it('should show panel title', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('.panel-title').text()).toBe('通知')
  })

  it('should show mark all read button', () => {
    const wrapper = mountComponent()
    const buttons = wrapper.findAll('.el-button')
    expect(buttons.some(b => b.text().includes('全部已读'))).toBe(true)
  })

  it('should show view all button', () => {
    const wrapper = mountComponent()
    const buttons = wrapper.findAll('.el-button')
    expect(buttons.some(b => b.text().includes('查看全部'))).toBe(true)
  })

  it('should show empty state when no notifications', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('.empty-state').exists()).toBe(true)
  })
})
