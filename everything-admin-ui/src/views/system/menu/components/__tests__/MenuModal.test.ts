import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import MenuModal from '../MenuModal.vue'

vi.mock('@/api/modules', () => ({
  menuApi: {
    tree: vi.fn().mockResolvedValue({ code: 200, data: [] }),
    getById: vi.fn().mockResolvedValue({
      code: 200,
      data: { id: 1, parentId: 0, name: '测试菜单', code: 'test', type: 'C', path: 'test', icon: 'Setting', component: 'test/index', sort: 0, status: 1 }
    }),
    create: vi.fn().mockResolvedValue({ code: 200 }),
    update: vi.fn().mockResolvedValue({ code: 200 })
  },
  formDefinitionApi: {
    page: vi.fn().mockResolvedValue({
      code: 200,
      data: {
        records: [
          { id: 1, formName: '请假表单', formKey: 'leave_form', status: 1 },
          { id: 2, formName: '报销表单', formKey: 'expense_form', status: 1 }
        ],
        total: 2
      }
    })
  }
}))

const stubs = {
  'el-dialog': { template: '<div><slot /><slot name="footer" /></div>', props: ['modelValue', 'title', 'width', 'closeOnClickModal'] },
  'el-form': {
    template: '<form><slot /></form>',
    props: ['model', 'rules', 'labelWidth'],
    methods: {
      validate: vi.fn((cb: (valid: boolean) => void) => cb(true)),
      resetFields: vi.fn()
    }
  },
  'el-form-item': { template: '<div><slot /></div>', props: ['label', 'prop'] },
  'el-input': { template: '<input />', props: ['modelValue', 'disabled', 'placeholder', 'readonly'] },
  'el-tree-select': { template: '<select />', props: ['modelValue', 'data', 'props', 'checkStrictly', 'clearable', 'placeholder'] },
  'el-input-number': { template: '<input type="number" />', props: ['modelValue', 'min', 'max'] },
  'el-radio-group': { template: '<div><slot /></div>', props: ['modelValue'] },
  'el-radio': { template: '<label><slot /></label>', props: ['label', 'value'] },
  'el-popover': { template: '<div><slot name="reference" /><slot /></div>', props: ['placement', 'width', 'trigger'] },
  'el-button': { template: '<button><slot /></button>', props: ['type', 'loading'] },
  'el-icon': { template: '<span><slot /></span>' },
  'el-select': {
    template: '<select><slot /></select>',
    props: ['modelValue', 'placeholder', 'clearable', 'filterable'],
    emits: ['update:modelValue', 'change']
  },
  'el-option': { template: '<option />', props: ['label', 'value'] }
}

describe('MenuModal', () => {
  const mountModal = () =>
    mount(MenuModal, { global: { stubs } })

  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('renders modal', () => {
    const wrapper = mountModal()
    expect(wrapper.exists()).toBe(true)
  })

  it('exposes open method', () => {
    const wrapper = mountModal()
    expect(typeof (wrapper.vm as any).open).toBe('function')
  })

  it('shows form selector when type is C', async () => {
    const wrapper = mountModal()
    const vm = wrapper.vm as any

    vm.open()
    await flushPromises()

    expect(vm.form.type).toBe('C')
  })

  it('loads form definitions on open', async () => {
    const { formDefinitionApi } = await import('@/api/modules')
    const wrapper = mountModal()
    const vm = wrapper.vm as any

    vm.open()
    await flushPromises()

    expect(formDefinitionApi.page).toHaveBeenCalledWith({ status: 1, pageSize: 999 })
  })

  it('auto-fills component and formKey when form is selected', async () => {
    const wrapper = mountModal()
    const vm = wrapper.vm as any

    vm.open()
    await flushPromises()

    vm.onFormSelect('leave_form')
    await flushPromises()

    expect(vm.form.component).toBe('system/form/FormDataByFormKey')
    expect(vm.form.formKey).toBe('leave_form')
  })

  it('resets formKey on close', async () => {
    const wrapper = mountModal()
    const vm = wrapper.vm as any

    vm.open()
    await flushPromises()

    vm.onFormSelect('leave_form')
    expect(vm.form.formKey).toBe('leave_form')

    vm.handleClose()
    expect(vm.form.formKey).toBe('')
    expect(vm.form.component).toBe('')
  })

  it('includes formKey in submitted data', async () => {
    const { menuApi } = await import('@/api/modules')
    const wrapper = mountModal()
    const vm = wrapper.vm as any

    vm.open()
    await flushPromises()

    vm.form.name = '测试表单菜单'
    vm.form.path = 'system/form/render'
    vm.onFormSelect('leave_form')

    await vm.handleSubmit()
    await flushPromises()

    expect(menuApi.create).toHaveBeenCalledWith(
      expect.objectContaining({ formKey: 'leave_form', component: 'system/form/FormDataByFormKey' })
    )
  })

  it('loads existing menu data with formKey on edit', async () => {
    const { menuApi } = await import('@/api/modules')
    const wrapper = mountModal()
    const vm = wrapper.vm as any

    vm.open(1)
    await flushPromises()

    expect(menuApi.getById).toHaveBeenCalledWith(1)
    expect(vm.form.formKey).toBeDefined()
  })
})
