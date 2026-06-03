import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import { User, Monitor } from '@element-plus/icons-vue'
import StatCard from '../common/StatCard.vue'

// Mock Element Plus components
const mockElIcon = { template: '<span class="el-icon"><slot /></span>' }
const mockTop = { template: '<span>Top</span>' }
const mockBottom = { template: '<span>Bottom</span>' }

describe('StatCard Component', () => {
  const globalMocks = {
    global: {
      stubs: {
        'el-icon': mockElIcon,
        Top: mockTop,
        Bottom: mockBottom
      }
    }
  }

  it('should render value and label', () => {
    const wrapper = mount(StatCard, {
      ...globalMocks,
      props: {
        icon: User,
        value: 1234,
        label: '总用户数'
      }
    })

    expect(wrapper.find('.stat-value').text()).toBe('1234')
    expect(wrapper.find('.stat-label').text()).toBe('总用户数')
  })

  it('should apply custom color to border', () => {
    const wrapper = mount(StatCard, {
      ...globalMocks,
      props: {
        icon: User,
        value: 100,
        label: '用户',
        color: '#409EFF'
      }
    })

    const card = wrapper.find('.stat-card')
    expect(card.attributes('style')).toContain('border-left-color: #409EFF')
  })

  it('should apply default color when not provided', () => {
    const wrapper = mount(StatCard, {
      ...globalMocks,
      props: {
        icon: User,
        value: 100,
        label: '用户'
      }
    })

    const card = wrapper.find('.stat-card')
    expect(card.exists()).toBe(true)
  })

  it('should show upward trend with positive value', () => {
    const wrapper = mount(StatCard, {
      ...globalMocks,
      props: {
        icon: User,
        value: 100,
        label: '用户',
        trend: 12.5
      }
    })

    const trend = wrapper.find('.stat-trend')
    expect(trend.exists()).toBe(true)
    expect(trend.classes()).toContain('trend-up')
    expect(trend.text()).toContain('12.5%')
  })

  it('should show downward trend with negative value', () => {
    const wrapper = mount(StatCard, {
      ...globalMocks,
      props: {
        icon: User,
        value: 100,
        label: '用户',
        trend: -8.3
      }
    })

    const trend = wrapper.find('.stat-trend')
    expect(trend.exists()).toBe(true)
    expect(trend.classes()).toContain('trend-down')
    expect(trend.text()).toContain('8.3%')
  })

  it('should not show trend when not provided', () => {
    const wrapper = mount(StatCard, {
      ...globalMocks,
      props: {
        icon: User,
        value: 100,
        label: '用户'
      }
    })

    expect(wrapper.find('.stat-trend').exists()).toBe(false)
  })

  it('should handle string values', () => {
    const wrapper = mount(StatCard, {
      ...globalMocks,
      props: {
        icon: Monitor,
        value: '98.5%',
        label: '系统健康'
      }
    })

    expect(wrapper.find('.stat-value').text()).toBe('98.5%')
  })
})
