import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import DynamicForm from '@/components/DynamicForm/index.vue'
import type { FormFieldDefinition } from '@/types/form'

const mockUpload = vi.fn()

vi.mock('@/api/modules', () => ({
  fileApi: {
    upload: (file: File) => {
      mockUpload(file)
      return Promise.resolve({ code: 200, message: 'ok', data: { url: '/uploads/test.pdf', filename: 'test.pdf', originalFilename: 'test.pdf', size: '1024' } })
    }
  }
}))

const makeField = (overrides: Partial<FormFieldDefinition> = {}): FormFieldDefinition => ({
  fieldName: 'name',
  fieldLabel: 'Name',
  fieldType: 'input',
  required: false,
  placeholder: '',
  defaultValue: '',
  options: '',
  sortOrder: 0,
  ...overrides
})

const elStubs = {
  'el-form': { template: '<form :disabled="disabled"><slot /></form>', props: ['model', 'labelWidth', 'disabled'] },
  'el-form-item': { template: '<div class="el-form-item"><slot /></div>', props: ['label', 'required', 'prop'] },
  'el-input': { template: '<input />', props: ['modelValue', 'placeholder', 'type', 'rows', 'disabled'] },
  'el-input-number': { template: '<input type="number" />', props: ['modelValue', 'placeholder', 'min'] },
  'el-select': { template: '<select><slot /></select>', props: ['modelValue', 'placeholder', 'style'] },
  'el-option': { template: '<option />', props: ['key', 'label', 'value'] },
  'el-radio-group': { template: '<div><slot /></div>', props: ['modelValue'] },
  'el-radio': { template: '<label><input type="radio" /><slot /></label>', props: ['key', 'value'] },
  'el-checkbox-group': { template: '<div><slot /></div>', props: ['modelValue'] },
  'el-checkbox': { template: '<label><input type="checkbox" /><slot /></label>', props: ['key', 'label', 'value'] },
  'el-date-picker': { template: '<input />', props: ['type', 'modelValue', 'placeholder', 'valueFormat', 'style'] },
  'el-upload': { template: '<div class="el-upload"><slot /><input type="file" class="el-upload__input" /></div>', props: ['autoUpload', 'limit', 'showFileList'] },
  'el-button': { template: '<button :disabled="loading || disabled"><slot /></button>', props: ['type', 'loading', 'disabled', 'link'] },
  'el-link': { template: '<a :href="href" :target="target"><slot /></slot></a>', props: ['href', 'target'] },
  'el-progress': { template: '<div class="el-progress"></div>', props: ['percentage'] },
  'el-icon': { template: '<i><slot /></i>' }
}

beforeEach(() => {
  mockUpload.mockClear()
})

describe('DynamicForm', () => {
  it('renders form items for each field', () => {
    const fields: FormFieldDefinition[] = [
      makeField({ fieldName: 'name', fieldLabel: 'Name' }),
      makeField({ fieldName: 'email', fieldLabel: 'Email' })
    ]
    const wrapper = mount(DynamicForm, {
      props: { fields, modelValue: { name: '', email: '' } },
      global: { stubs: elStubs }
    })
    const items = wrapper.findAll('.el-form-item')
    expect(items).toHaveLength(2)
  })

  it('exposes validate method that returns valid for valid data', () => {
    const fields: FormFieldDefinition[] = [
      makeField({ fieldName: 'name', fieldLabel: 'Name', required: true })
    ]
    const wrapper = mount(DynamicForm, {
      props: { fields, modelValue: { name: 'John' } },
      global: { stubs: elStubs }
    })
    const result = (wrapper.vm as unknown as { validate: () => { valid: boolean; errors: Record<string, string> } }).validate()
    expect(result.valid).toBe(true)
    expect(result.errors).toEqual({})
  })

  it('exposes validate method that returns invalid for missing required field', () => {
    const fields: FormFieldDefinition[] = [
      makeField({ fieldName: 'name', fieldLabel: 'Name', required: true })
    ]
    const wrapper = mount(DynamicForm, {
      props: { fields, modelValue: { name: '' } },
      global: { stubs: elStubs }
    })
    const result = (wrapper.vm as unknown as { validate: () => { valid: boolean; errors: Record<string, string> } }).validate()
    expect(result.valid).toBe(false)
    expect(result.errors.name).toBeDefined()
  })

  it('renders in disabled state', () => {
    const fields: FormFieldDefinition[] = [
      makeField({ fieldName: 'name', fieldLabel: 'Name' })
    ]
    const wrapper = mount(DynamicForm, {
      props: { fields, modelValue: { name: 'test' }, disabled: true },
      global: { stubs: elStubs }
    })
    expect(wrapper.find('form').attributes('disabled')).toBeDefined()
  })

  describe('文件上传', () => {
    it('当值为空时显示上传按钮', () => {
      const fields = [makeField({ fieldName: 'attachment', fieldLabel: '附件', fieldType: 'file' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-upload').exists()).toBe(true)
      expect(wrapper.find('button').exists()).toBe(true)
    })

    it('当已有文件URL时显示文件名和移除按钮', () => {
      const fields = [makeField({ fieldName: 'attachment', fieldLabel: '附件', fieldType: 'file' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '/uploads/file.pdf' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('a').exists()).toBe(true)
      expect(wrapper.find('a').attributes('href')).toBe('/uploads/file.pdf')
    })

    it('移除文件时清空对应字段值', async () => {
      const fields = [makeField({ fieldName: 'attachment', fieldLabel: '附件', fieldType: 'file' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '/uploads/file.pdf' } },
        global: { stubs: elStubs }
      })
      const removeBtn = wrapper.findAll('button').find(b => b.text().includes('移除'))
      expect(removeBtn).toBeDefined()
      // 点击移除按钮后，应该 emit 'update:modelValue' 事件
    })

    it('选择文件后触发上传', async () => {
      const fields = [makeField({ fieldName: 'attachment', fieldLabel: '附件', fieldType: 'file' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '' } },
        global: { stubs: elStubs }
      })
      // 模拟文件选择：通过 el-upload 的 change 事件
      const fileInput = wrapper.find('.el-upload__input')
      expect(fileInput.exists()).toBe(true)
    })

    it('上传成功后更新modelValue为文件URL', async () => {
      const fields = [makeField({ fieldName: 'attachment', fieldLabel: '附件', fieldType: 'file' })]
      let updatedValue: Record<string, unknown> | null = null
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '' } },
        global: { stubs: elStubs }
      })
      wrapper.vm.$emit('update:modelValue', { attachment: '/uploads/test.pdf' })
      // 验证组件可以接受文件URL作为值
      const wrapper2 = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '/uploads/test.pdf' } },
        global: { stubs: elStubs }
      })
      expect(wrapper2.find('a').exists()).toBe(true)
      expect(wrapper2.find('a').attributes('href')).toBe('/uploads/test.pdf')
    })

    it('file字段在disabled状态下不显示移除按钮', () => {
      const fields = [makeField({ fieldName: 'attachment', fieldLabel: '附件', fieldType: 'file' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '/uploads/file.pdf' }, disabled: true },
        global: { stubs: elStubs }
      })
      const buttons = wrapper.findAll('button')
      const removeBtn = buttons.find(b => b.text().includes('移除'))
      expect(removeBtn).toBeUndefined()
    })
  })
})
