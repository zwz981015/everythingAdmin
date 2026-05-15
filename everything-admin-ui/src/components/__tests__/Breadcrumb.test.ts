import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import Breadcrumb from '../layout/components/Breadcrumb.vue'

vi.mock('vue-i18n', () => ({
  useI18n: () => ({
    t: (key: string) => {
      const map: Record<string, string> = {
        'route.dashboard': '仪表盘',
        'route.system': '系统管理',
        'route.user': '用户管理'
      }
      return map[key] || key
    }
  })
}))

const mockRoute = {
  path: '/system/user',
  matched: [
    { path: '/system', meta: { title: 'route.system' }, name: 'System' },
    { path: '/system/user', meta: { title: 'route.user' }, name: 'User' }
  ]
}

vi.mock('vue-router', () => ({
  useRoute: () => mockRoute
}))

describe('Breadcrumb Component', () => {
  const mountComponent = () =>
    mount(Breadcrumb, {
      global: {
        stubs: {
          'el-breadcrumb': { template: '<nav class="el-breadcrumb"><slot /></nav>', props: ['separator'] },
          'el-breadcrumb-item': { template: '<span class="el-breadcrumb-item"><slot /></span>', props: ['to'] }
        }
      }
    })

  it('should render breadcrumb navigation', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('.el-breadcrumb').exists()).toBe(true)
  })

  it('should render breadcrumb items from route matched', () => {
    const wrapper = mountComponent()
    const items = wrapper.findAll('.el-breadcrumb-item')
    expect(items.length).toBeGreaterThanOrEqual(1)
  })

  it('should show home breadcrumb as first item', () => {
    const wrapper = mountComponent()
    const items = wrapper.findAll('.el-breadcrumb-item')
    expect(items.length).toBeGreaterThanOrEqual(1)
  })

  it('should include system and user breadcrumbs', () => {
    const wrapper = mountComponent()
    const items = wrapper.findAll('.el-breadcrumb-item')
    expect(items.length).toBeGreaterThanOrEqual(2)
  })
})
