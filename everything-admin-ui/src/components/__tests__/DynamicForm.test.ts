import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import DynamicForm from '@/components/DynamicForm/index.vue'
import type { FormFieldDefinition } from '@/types/form'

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
  'el-upload': { template: '<div><slot /></div>', props: ['autoUpload', 'limit'] },
  'el-button': { template: '<button><slot /></button>', props: ['type'] }
}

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
})
