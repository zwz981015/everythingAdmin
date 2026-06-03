import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import PublishMenuDialog from '../PublishMenuDialog.vue'

vi.mock('@/api/modules', () => ({
  menuApi: {
    tree: vi.fn().mockResolvedValue({ code: 200, data: [] }),
    publishForm: vi.fn().mockResolvedValue({ code: 200 })
  }
}))

vi.mock('vue-i18n', () => ({
  useI18n: () => ({
    t: (key: string) => key
  })
}))

const stubs = {
  'el-dialog': { template: '<div><slot /><slot name="footer" /></div>', props: ['modelValue', 'title', 'width'] },
  'el-form': { template: '<form><slot /></form>', props: ['model', 'rules', 'labelWidth'], methods: { validate: vi.fn().mockResolvedValue(true), resetFields: vi.fn() } },
  'el-form-item': { template: '<div><slot /></div>', props: ['label', 'prop'] },
  'el-input': { template: '<input />', props: ['modelValue', 'disabled', 'placeholder', 'readonly'] },
  'el-tree-select': { template: '<select />', props: ['modelValue', 'data', 'props', 'checkStrictly', 'clearable', 'placeholder'] },
  'el-input-number': { template: '<input type="number" />', props: ['modelValue', 'min', 'max'] },
  'el-popover': { template: '<div><slot name="reference" /><slot /></div>', props: ['placement', 'width', 'trigger'] },
  'el-button': { template: '<button><slot /></button>', props: ['type', 'loading'] },
  'el-icon': { template: '<span><slot /></span>' }
}

describe('PublishMenuDialog', () => {
  const mountDialog = () =>
    mount(PublishMenuDialog, { global: { stubs } })

  it('renders dialog', () => {
    const wrapper = mountDialog()
    expect(wrapper.exists()).toBe(true)
  })

  it('exposes open method', () => {
    const wrapper = mountDialog()
    expect(typeof (wrapper.vm as any).open).toBe('function')
  })
})
