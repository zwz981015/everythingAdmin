// @ts-nocheck - vue-tsc has inference issues with Directive.mounted + local variables
import { describe, it, expect, vi, beforeEach } from 'vitest'
import { permission, permissionDisabled } from '../permission'

vi.mock('@/stores/user', () => ({
  useUserStore: () => ({
    buttonPermissions: ['system:user:view', 'system:role:view']
  })
}))

describe('Permission Directives', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('v-permission (hide)', () => {
    it('should hide element when permission not granted', () => {
      const el = document.createElement('div')
      el.style.display = 'block'
      const binding = { value: 'system:user:add' }
      permission.mounted(el, binding)
      expect(el.style.display).toBe('none')
    })

    it('should show element when permission granted', () => {
      const el = document.createElement('div')
      el.style.display = 'block'
      const binding = { value: 'system:user:view' }
      permission.mounted(el, binding)
      expect(el.style.display).toBe('block')
    })

    it('should do nothing when value is empty', () => {
      const el = document.createElement('div')
      el.style.display = 'block'
      const binding = { value: '' }
      permission.mounted(el, binding)
      expect(el.style.display).toBe('block')
    })
  })

  describe('v-permission-disabled (disable)', () => {
    it('should disable element when permission not granted', () => {
      const el = document.createElement('button')
      const binding = { value: 'system:user:add' }
      permissionDisabled.mounted(el, binding)
      expect(el.style.cursor).toBe('not-allowed')
      expect(el.style.opacity).toBe('0.5')
      expect((el as HTMLButtonElement).disabled).toBe(true)
    })

    it('should not disable element when permission granted', () => {
      const el = document.createElement('button')
      const binding = { value: 'system:user:view' }
      permissionDisabled.mounted(el, binding)
      expect(el.style.cursor).not.toBe('not-allowed')
      expect((el as HTMLButtonElement).disabled).toBe(false)
    })

    it('should do nothing when value is empty', () => {
      const el = document.createElement('button')
      const binding = { value: '' }
      permissionDisabled.mounted(el, binding)
      expect((el as HTMLButtonElement).disabled).toBe(false)
    })
  })
})
