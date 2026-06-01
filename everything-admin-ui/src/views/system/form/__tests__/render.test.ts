import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'

const { mockFormDef, mockMenus } = vi.hoisted(() => ({
  mockFormDef: {
    definition: { id: 10, formName: '请假表单', formKey: 'leave_form', status: 1 },
    fields: [{ fieldName: 'reason', fieldLabel: '请假原因', fieldType: 'input', required: true, defaultValue: '' }]
  },
  mockMenus: [{
    id: 1, parentId: 0, name: '表单管理', type: 'M', path: 'system/form', children: [
      { id: 2, parentId: 1, name: '请假表单', type: 'C', path: 'system/form/render', formKey: 'leave_form' }
    ]
  }]
}))

vi.mock('@/api/request', () => ({ default: { get: vi.fn(), post: vi.fn(), put: vi.fn(), delete: vi.fn() } }))
vi.mock('@/api/public', () => ({ default: { get: vi.fn(), post: vi.fn() } }))
vi.mock('@/api/modules/publicForm', () => ({
  publicFormApi: { getByKey: vi.fn().mockResolvedValue({ code: 200, data: mockFormDef }) }
}))
vi.mock('@/api/modules/formData', () => ({
  formDataApi: { create: vi.fn().mockResolvedValue({ code: 200 }) }
}))
vi.mock('vue-i18n', () => ({ useI18n: () => ({ t: (key: string) => key }) }))
vi.mock('vue-router', () => ({
  useRoute: () => ({ path: '/system/form/render' }),
  useRouter: () => ({ push: vi.fn() })
}))
vi.mock('@/stores/user', () => ({
  useUserStore: () => ({ menus: mockMenus })
}))

import FormRender from '../render.vue'

const stubs = {
  'el-card': { template: '<div><slot name="header" /><slot /></div>', props: ['shadow'] },
  'el-button': { template: '<button><slot /></button>', props: ['type', 'loading'] },
  'el-icon': { template: '<span><slot /></span>', props: ['size'] },
  'el-result': { template: '<div />', props: ['icon', 'title'] },
  'DynamicForm': {
    template: '<div />',
    props: ['fields', 'modelValue', 'disabled'],
    methods: { validate: vi.fn().mockReturnValue({ valid: true, errors: {} }) }
  }
}

describe('FormRender', () => {
  beforeEach(() => vi.clearAllMocks())

  const mountPage = () => mount(FormRender, { global: { stubs } })

  it('renders loading state initially', () => {
    const wrapper = mountPage()
    expect(wrapper.text()).toContain('common.loading')
  })

  it('loads form definition by formKey from menu tree', async () => {
    const { publicFormApi } = await import('@/api/modules/publicForm')
    mountPage()
    await flushPromises()
    expect(publicFormApi.getByKey).toHaveBeenCalledWith('leave_form')
  })

  it('renders form title after loading', async () => {
    const wrapper = mountPage()
    await flushPromises()
    expect(wrapper.text()).toContain('请假表单')
  })

  it('submits via authenticated API', async () => {
    const { formDataApi } = await import('@/api/modules/formData')
    const wrapper = mountPage()
    await flushPromises()
    const vm = wrapper.vm as any
    vm.formData = { reason: '生病' }
    await vm.handleSubmit()
    await flushPromises()
    expect(formDataApi.create).toHaveBeenCalledWith(expect.objectContaining({ formId: 10 }))
  })
})
