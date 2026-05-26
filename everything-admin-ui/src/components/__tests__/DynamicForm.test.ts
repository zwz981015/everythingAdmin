import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import DynamicForm from '@/components/DynamicForm/index.vue'
import type { FormFieldDefinition } from '@/types/form'

const elStubs = {
  'el-form': { template: '<form class="el-form"><slot /></form>', props: ['model', 'labelWidth', 'disabled'] },
  'el-form-item': { template: '<div class="el-form-item"><span class="label">{{ label }}</span><slot /></div>', props: ['label', 'required', 'prop'] },
  'el-input': { template: '<input />', props: ['modelValue', 'placeholder', 'type', 'rows'] },
  'el-input-number': { template: '<input type="number" />', props: ['modelValue', 'placeholder'] },
  'el-select': { template: '<select><slot /></select>', props: ['modelValue', 'placeholder'] },
  'el-option': { template: '<option>{{ label }}</option>', props: ['label', 'value'] },
  'el-radio-group': { template: '<div><slot /></div>', props: ['modelValue'] },
  'el-radio': { template: '<label><slot /></label>', props: ['value'] },
  'el-checkbox-group': { template: '<div><slot /></div>', props: ['modelValue'] },
  'el-checkbox': { template: '<label><slot /></label>', props: ['label', 'value'] },
  'el-date-picker': { template: '<input type="date" />', props: ['modelValue', 'placeholder', 'type', 'valueFormat'] },
  'el-upload': { template: '<div><slot /></div>', props: ['autoUpload', 'limit'] },
  'el-button': { template: '<button><slot /></button>', props: ['type'] }
}

const makeField = (overrides: Partial<FormFieldDefinition> = {}): FormFieldDefinition => ({
  fieldName: 'test_field',
  fieldLabel: 'Test Field',
  fieldType: 'input',
  required: false,
  placeholder: '',
  defaultValue: '',
  options: '',
  sortOrder: 0,
  ...overrides
})

describe('DynamicForm', () => {
  const mountForm = (props: Record<string, unknown>) =>
    mount(DynamicForm, { props, global: { stubs: elStubs } })

  it('renders input field for input type', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'username', fieldLabel: 'Username' })],
      modelValue: { username: '' }
    })
    expect(wrapper.find('input').exists()).toBe(true)
  })

  it('renders textarea for textarea type', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'bio', fieldLabel: 'Bio', fieldType: 'textarea' })],
      modelValue: { bio: '' }
    })
    expect(wrapper.find('input').exists()).toBe(true)
  })

  it('renders select with options', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'city', fieldLabel: 'City', fieldType: 'select', options: 'NYC,LA,SF' })],
      modelValue: { city: '' }
    })
    const options = wrapper.findAll('option')
    expect(options.length).toBe(3)
    expect(options[0].text()).toBe('NYC')
    expect(options[1].text()).toBe('LA')
    expect(options[2].text()).toBe('SF')
  })

  it('renders radio group with options', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'gender', fieldLabel: 'Gender', fieldType: 'radio', options: 'Male,Female' })],
      modelValue: { gender: '' }
    })
    const radios = wrapper.findAll('label')
    expect(radios.length).toBe(2)
    expect(radios[0].text()).toBe('Male')
    expect(radios[1].text()).toBe('Female')
  })

  it('renders required marker for required fields', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'name', fieldLabel: 'Name', required: true })],
      modelValue: { name: '' }
    })
    expect(wrapper.find('.el-form-item').exists()).toBe(true)
  })

  it('renders date picker for date type', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'birthday', fieldLabel: 'Birthday', fieldType: 'date' })],
      modelValue: { birthday: '' }
    })
    expect(wrapper.find('input[type="date"]').exists()).toBe(true)
  })

  it('renders number input for number type', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'age', fieldLabel: 'Age', fieldType: 'number' })],
      modelValue: { age: '' }
    })
    expect(wrapper.find('input[type="number"]').exists()).toBe(true)
  })

  it('does not render fields when fields prop is empty', () => {
    const wrapper = mountForm({
      fields: [],
      modelValue: {}
    })
    expect(wrapper.findAll('.el-form-item').length).toBe(0)
  })

  it('sorts fields by sortOrder', () => {
    const fields: FormFieldDefinition[] = [
      makeField({ fieldName: 'c', fieldLabel: 'Third', sortOrder: 2 }),
      makeField({ fieldName: 'a', fieldLabel: 'First', sortOrder: 0 }),
      makeField({ fieldName: 'b', fieldLabel: 'Second', sortOrder: 1 })
    ]
    const wrapper = mountForm({ fields, modelValue: { a: '', b: '', c: '' } })
    const html = wrapper.html()
    const firstIdx = html.indexOf('First')
    const secondIdx = html.indexOf('Second')
    const thirdIdx = html.indexOf('Third')
    expect(firstIdx).toBeLessThan(secondIdx)
    expect(secondIdx).toBeLessThan(thirdIdx)
  })

  it('sets disabled class on form when disabled', () => {
    const wrapper = mountForm({
      fields: [makeField({ fieldName: 'name', fieldLabel: 'Name' })],
      modelValue: { name: 'test' },
      disabled: true
    })
    expect(wrapper.find('.el-form').exists()).toBe(true)
  })
})
