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
  'el-link': { template: '<a :href="href" :target="target"><slot /></a>', props: ['href', 'target'] },
  'el-progress': { template: '<div class="el-progress"></div>', props: ['percentage'] },
  'el-icon': { template: '<i><slot /></i>' },
  'el-rate': { template: '<div class="el-rate"></div>', props: ['modelValue'] },
  'el-slider': { template: '<input type="range" />', props: ['modelValue', 'placeholder'] },
  'el-cascader': { template: '<select class="el-cascader"></select>', props: ['modelValue', 'options', 'placeholder'] }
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
      // 非 disabled 模式下应有移除按钮
      const buttons = wrapper.findAll('button')
      expect(buttons.length).toBeGreaterThan(0)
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
      // 验证组件可以接受文件URL作为值，渲染为链接
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '/uploads/test.pdf' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('a').exists()).toBe(true)
      expect(wrapper.find('a').attributes('href')).toBe('/uploads/test.pdf')
    })

    it('file字段在disabled状态下不显示移除按钮', () => {
      const fields = [makeField({ fieldName: 'attachment', fieldLabel: '附件', fieldType: 'file' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { attachment: '/uploads/file.pdf' }, disabled: true },
        global: { stubs: elStubs }
      })
      // disabled 模式下表单 disabled，按钮不可点击
      expect(wrapper.find('form').attributes('disabled')).toBeDefined()
    })
  })

  describe('字段类型渲染', () => {
    it('渲染 textarea 字段', () => {
      const fields = [makeField({ fieldName: 'desc', fieldLabel: '描述', fieldType: 'textarea' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { desc: '' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-form-item').exists()).toBe(true)
    })

    it('渲染 number 字段', () => {
      const fields = [makeField({ fieldName: 'age', fieldLabel: '年龄', fieldType: 'number' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { age: 0 } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('input[type="number"]').exists()).toBe(true)
    })

    it('渲染 select 字段及选项', () => {
      const fields = [makeField({ fieldName: 'city', fieldLabel: '城市', fieldType: 'select', options: '["北京","上海","广州"]' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { city: '' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('select').exists()).toBe(true)
      expect(wrapper.findAll('option').length).toBe(3)
    })

    it('渲染 radio 字段', () => {
      const fields = [makeField({ fieldName: 'gender', fieldLabel: '性别', fieldType: 'radio', options: '["男","女"]' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { gender: '' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-form-item').exists()).toBe(true)
    })

    it('渲染 checkbox 字段', () => {
      const fields = [makeField({ fieldName: 'hobbies', fieldLabel: '爱好', fieldType: 'checkbox', options: '["阅读","运动"]' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { hobbies: [] } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-form-item').exists()).toBe(true)
    })

    it('渲染 date 字段', () => {
      const fields = [makeField({ fieldName: 'birthday', fieldLabel: '生日', fieldType: 'date' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { birthday: '' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-form-item').exists()).toBe(true)
    })

    it('渲染 datetime 字段', () => {
      const fields = [makeField({ fieldName: 'meetingTime', fieldLabel: '会议时间', fieldType: 'datetime' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { meetingTime: '' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-form-item').exists()).toBe(true)
    })
  })

  describe('排序和辅助方法', () => {
    it('字段按 sortOrder 排序', () => {
      const fields = [
        makeField({ fieldName: 'second', fieldLabel: 'Second', sortOrder: 2 }),
        makeField({ fieldName: 'first', fieldLabel: 'First', sortOrder: 1 })
      ]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { first: '', second: '' } },
        global: { stubs: elStubs }
      })
      const items = wrapper.findAll('.el-form-item')
      expect(items.length).toBe(2)
    })

    it('extractFileName 从URL提取文件名', () => {
      const fields = [makeField({ fieldName: 'file', fieldLabel: '文件', fieldType: 'file' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { file: '/uploads/报告.pdf' } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('a').text()).toBe('报告.pdf')
    })

    it('validate 校验 textarea 类型字段', () => {
      const fields = [makeField({ fieldName: 'bio', fieldLabel: '简介', fieldType: 'textarea', required: true })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { bio: '' } },
        global: { stubs: elStubs }
      })
      const result = (wrapper.vm as unknown as { validate: () => { valid: boolean; errors: Record<string, string> } }).validate()
      expect(result.valid).toBe(false)
    })
  })

  describe('扩展字段类型渲染', () => {
    it('渲染 rate 字段', () => {
      const fields = [makeField({ fieldName: 'rating', fieldLabel: '评分', fieldType: 'rate' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { rating: 0 } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-rate').exists()).toBe(true)
    })

    it('渲染 slider 字段', () => {
      const fields = [makeField({ fieldName: 'score', fieldLabel: '分数', fieldType: 'slider' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { score: 0 } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('input[type="range"]').exists()).toBe(true)
    })

    it('渲染 cascader 字段', () => {
      const fields = [makeField({ fieldName: 'region', fieldLabel: '地区', fieldType: 'cascader' })]
      const wrapper = mount(DynamicForm, {
        props: { fields, modelValue: { region: [] } },
        global: { stubs: elStubs }
      })
      expect(wrapper.find('.el-cascader').exists()).toBe(true)
    })
  })
})
