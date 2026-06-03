import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import UserDropdown from '../layout/components/UserDropdown.vue'

vi.mock('vue-i18n', () => ({
  useI18n: () => ({
    locale: { value: 'zh' },
    t: (key: string) => key
  })
}))

vi.mock('@/stores/user', () => ({
  useUserStore: () => ({
    userInfo: { nickname: '管理员', username: 'admin', avatar: '' },
    logout: vi.fn().mockResolvedValue(undefined)
  })
}))

vi.mock('vue-router', () => ({
  useRouter: () => ({ push: vi.fn() })
}))

vi.mock('element-plus', () => ({
  ElMessage: { success: vi.fn(), error: vi.fn(), info: vi.fn() }
}))

describe('UserDropdown Component', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  const mountComponent = () =>
    mount(UserDropdown, {
      global: {
        stubs: {
          'el-dropdown': { template: '<div class="el-dropdown" @click="$emit(\'command\', \'profile\')"><slot /><slot name="dropdown" /></div>', emits: ['command'] },
          'el-dropdown-menu': { template: '<div class="el-dropdown-menu"><slot /></div>' },
          'el-dropdown-item': { template: '<div class="el-dropdown-item"><slot /></div>', props: ['command'] },
          'el-avatar': { template: '<div class="el-avatar"><slot /></div>', props: ['src', 'size'] },
          'el-icon': { template: '<span class="el-icon"><slot /></span>' }
        }
      }
    })

  it('should render user trigger area', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('.user-trigger').exists()).toBe(true)
  })

  it('should display user nickname', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('.username').text()).toBe('管理员')
  })

  it('should have dropdown items', () => {
    const wrapper = mountComponent()
    const items = wrapper.findAll('.el-dropdown-item')
    expect(items.length).toBeGreaterThanOrEqual(3)
  })

  it('should show profile option', () => {
    const wrapper = mountComponent()
    expect(wrapper.text()).toContain('route.profile')
  })

  it('should show logout option', () => {
    const wrapper = mountComponent()
    expect(wrapper.text()).toContain('common.logout')
  })
})
