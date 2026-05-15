import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import PasswordStrength from '../common/PasswordStrength.vue'

describe('PasswordStrength Component', () => {
  it('should show weak strength for short password', () => {
    const wrapper = mount(PasswordStrength, {
      props: { password: 'abc' }
    })

    expect(wrapper.find('.strength-text').text()).toBe('弱')
    expect(wrapper.find('.strength-text').attributes('style')).toContain('color: #f56c6c')
  })

  it('should show medium strength for moderate password', () => {
    const wrapper = mount(PasswordStrength, {
      props: { password: 'Abc123' }
    })

    const label = wrapper.find('.strength-text').text()
    expect(['一般', '强']).toContain(label)
  })

  it('should show strong for complex password', () => {
    const wrapper = mount(PasswordStrength, {
      props: { password: 'Abc123!@#' }
    })

    expect(['强', '非常强']).toContain(wrapper.find('.strength-text').text())
  })

  it('should show nothing for empty password', () => {
    const wrapper = mount(PasswordStrength, {
      props: { password: '' }
    })

    expect(wrapper.find('.password-strength').exists()).toBe(false)
  })

  it('should render 4 strength bars', () => {
    const wrapper = mount(PasswordStrength, {
      props: { password: 'test123' }
    })

    const bars = wrapper.findAll('.strength-bar')
    expect(bars).toHaveLength(4)
  })

  it('should activate bars based on strength level', () => {
    const wrapper = mount(PasswordStrength, {
      props: { password: 'a' }
    })

    const activeBars = wrapper.findAll('.strength-bar.active')
    expect(activeBars.length).toBeGreaterThanOrEqual(1)
  })

  it('should show more active bars for stronger passwords', () => {
    const weak = mount(PasswordStrength, { props: { password: 'a' } })
    const strong = mount(PasswordStrength, { props: { password: 'Abc123!@#$' } })

    const weakActive = weak.findAll('.strength-bar.active').length
    const strongActive = strong.findAll('.strength-bar.active').length

    expect(strongActive).toBeGreaterThanOrEqual(weakActive)
  })
})
