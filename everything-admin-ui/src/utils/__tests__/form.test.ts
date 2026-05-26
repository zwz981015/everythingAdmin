import { describe, it, expect } from 'vitest'
import {
  parseDataJson,
  flattenFormDataRow,
  flattenFormDataRows,
  initFormData,
  parseOptions,
  validateFormData,
  escapeCSVField,
  filterFormDataRows,
  sortFormDataRows
} from '../form'
import type { FormFieldDefinition, SysFormDataRecord, FlattenedFormDataRecord } from '@/types/form'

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

const makeRecord = (overrides: Partial<SysFormDataRecord> = {}): SysFormDataRecord => ({
  id: 1,
  formId: 1,
  dataJson: '{}',
  submitterId: null,
  submitTime: '2024-01-01T00:00:00',
  createTime: '2024-01-01T00:00:00',
  ...overrides
})

describe('parseDataJson', () => {
  it('parses valid JSON string', () => {
    expect(parseDataJson('{"name":"John","age":30}')).toEqual({ name: 'John', age: 30 })
  })

  it('returns empty object for empty string', () => {
    expect(parseDataJson('')).toEqual({})
  })

  it('returns empty object for null/undefined', () => {
    expect(parseDataJson(null as unknown as string)).toEqual({})
    expect(parseDataJson(undefined as unknown as string)).toEqual({})
  })

  it('returns empty object for invalid JSON', () => {
    expect(parseDataJson('not valid json')).toEqual({})
  })

  it('handles nested JSON objects', () => {
    expect(parseDataJson('{"address":{"city":"NYC","zip":"10001"}}')).toEqual({
      address: { city: 'NYC', zip: '10001' }
    })
  })

  it('handles arrays in JSON', () => {
    expect(parseDataJson('{"tags":["a","b","c"]}')).toEqual({ tags: ['a', 'b', 'c'] })
  })
})

describe('flattenFormDataRow', () => {
  it('parses dataJson and spreads into flat record', () => {
    const row = makeRecord({ id: 1, dataJson: '{"name":"John","age":30}' })
    const result = flattenFormDataRow(row)
    expect(result.id).toBe(1)
    expect(result.formId).toBe(1)
    expect(result.name).toBe('John')
    expect(result.age).toBe(30)
  })

  it('handles empty dataJson', () => {
    const row = makeRecord({ id: 1, dataJson: '' })
    const result = flattenFormDataRow(row)
    expect(result.id).toBe(1)
    expect(result.name).toBeUndefined()
  })

  it('does not include dataJson key in result', () => {
    const row = makeRecord({ dataJson: '{"x":1}' })
    const result = flattenFormDataRow(row)
    expect('dataJson' in result).toBe(false)
  })

  it('preserves original non-dataJson fields', () => {
    const row = makeRecord({
      id: 5,
      formId: 3,
      submitTime: '2024-06-15T10:30:00',
      createTime: '2024-06-15T10:00:00',
      dataJson: '{"field1":"val1"}'
    })
    const result = flattenFormDataRow(row)
    expect(result.id).toBe(5)
    expect(result.formId).toBe(3)
    expect(result.submitTime).toBe('2024-06-15T10:30:00')
    expect(result.createTime).toBe('2024-06-15T10:00:00')
    expect(result.field1).toBe('val1')
  })

  it('handles invalid JSON gracefully', () => {
    const row = makeRecord({ dataJson: '{broken' })
    const result = flattenFormDataRow(row)
    expect(result.id).toBe(1)
  })
})

describe('flattenFormDataRows', () => {
  it('flattens multiple rows', () => {
    const rows = [
      makeRecord({ id: 1, dataJson: '{"x":"a"}' }),
      makeRecord({ id: 2, dataJson: '{"x":"b"}' })
    ]
    const result = flattenFormDataRows(rows)
    expect(result).toHaveLength(2)
    expect(result[0].x).toBe('a')
    expect(result[1].x).toBe('b')
  })

  it('handles empty array', () => {
    expect(flattenFormDataRows([])).toEqual([])
  })
})

describe('initFormData', () => {
  const fields: FormFieldDefinition[] = [
    makeField({ fieldName: 'name', defaultValue: 'default_name' }),
    makeField({ fieldName: 'age', fieldType: 'number', defaultValue: '' }),
    makeField({ fieldName: 'bio', fieldType: 'textarea', defaultValue: '' })
  ]

  it('creates form data with default values', () => {
    const result = initFormData(fields)
    expect(result.name).toBe('default_name')
    expect(result.age).toBe('')
    expect(result.bio).toBe('')
  })

  it('merges existing data over defaults', () => {
    const result = initFormData(fields, { name: 'actual_name', age: 25 })
    expect(result.name).toBe('actual_name')
    expect(result.age).toBe(25)
    expect(result.bio).toBe('')
  })

  it('returns empty object for empty fields', () => {
    expect(initFormData([])).toEqual({})
  })

  it('handles checkbox fields with comma-separated defaults', () => {
    const checkboxFields: FormFieldDefinition[] = [
      makeField({ fieldName: 'hobbies', fieldType: 'checkbox', defaultValue: 'Reading,Sports' })
    ]
    const result = initFormData(checkboxFields)
    expect(result.hobbies).toEqual(['Reading', 'Sports'])
  })

  it('handles checkbox fields without default', () => {
    const checkboxFields: FormFieldDefinition[] = [
      makeField({ fieldName: 'hobbies', fieldType: 'checkbox', defaultValue: '' })
    ]
    const result = initFormData(checkboxFields)
    expect(result.hobbies).toEqual([])
  })

  it('converts number field defaultValue string to number', () => {
    const numberFields: FormFieldDefinition[] = [
      makeField({ fieldName: 'age', fieldType: 'number', defaultValue: '25' })
    ]
    const result = initFormData(numberFields)
    expect(result.age).toBe(25)
    expect(typeof result.age).toBe('number')
  })

  it('converts number field defaultValue "0" to number 0', () => {
    const numberFields: FormFieldDefinition[] = [
      makeField({ fieldName: 'count', fieldType: 'number', defaultValue: '0' })
    ]
    const result = initFormData(numberFields)
    expect(result.count).toBe(0)
    expect(typeof result.count).toBe('number')
  })

  it('keeps empty defaultValue as empty string for number field', () => {
    const numberFields: FormFieldDefinition[] = [
      makeField({ fieldName: 'age', fieldType: 'number', defaultValue: '' })
    ]
    const result = initFormData(numberFields)
    expect(result.age).toBe('')
  })

  it('does not convert non-number field defaultValue', () => {
    const textFields: FormFieldDefinition[] = [
      makeField({ fieldName: 'name', fieldType: 'input', defaultValue: '42' })
    ]
    const result = initFormData(textFields)
    expect(result.name).toBe('42')
    expect(typeof result.name).toBe('string')
  })
})

describe('parseOptions', () => {
  it('splits comma-separated string', () => {
    expect(parseOptions('Option1,Option2,Option3')).toEqual(['Option1', 'Option2', 'Option3'])
  })

  it('trims whitespace from options', () => {
    expect(parseOptions(' A , B , C ')).toEqual(['A', 'B', 'C'])
  })

  it('filters empty entries', () => {
    expect(parseOptions('A,,B,,,C')).toEqual(['A', 'B', 'C'])
  })

  it('returns empty array for empty string', () => {
    expect(parseOptions('')).toEqual([])
  })

  it('returns single option', () => {
    expect(parseOptions('OnlyOne')).toEqual(['OnlyOne'])
  })

  it('handles newline-separated options (from textarea)', () => {
    expect(parseOptions('Option1\nOption2\nOption3')).toEqual(['Option1', 'Option2', 'Option3'])
  })

  it('parses JSON array format', () => {
    expect(parseOptions('["Option1","Option2","Option3"]')).toEqual(['Option1', 'Option2', 'Option3'])
  })

  it('parses JSON array with single element', () => {
    expect(parseOptions('["OnlyOne"]')).toEqual(['OnlyOne'])
  })

  it('parses JSON empty array', () => {
    expect(parseOptions('[]')).toEqual([])
  })

  it('falls back to comma split for non-JSON strings', () => {
    expect(parseOptions('A,B,C')).toEqual(['A', 'B', 'C'])
  })
})

describe('validateFormData', () => {
  it('returns valid true for valid data', () => {
    const fields = [
      makeField({ fieldName: 'name', required: true }),
      makeField({ fieldName: 'age', fieldType: 'number' })
    ]
    const data = { name: 'John', age: 25 }
    expect(validateFormData(fields, data)).toEqual({ valid: true, errors: {} })
  })

  it('returns error for empty required field', () => {
    const fields = [makeField({ fieldName: 'name', fieldLabel: 'Name', required: true })]
    const data = { name: '' }
    const result = validateFormData(fields, data)
    expect(result.valid).toBe(false)
    expect(result.errors.name).toBeDefined()
  })

  it('returns error for whitespace-only required field', () => {
    const fields = [makeField({ fieldName: 'name', fieldLabel: 'Name', required: true })]
    const data = { name: '   ' }
    expect(validateFormData(fields, data).valid).toBe(false)
  })

  it('passes for falsy non-required field', () => {
    const fields = [makeField({ fieldName: 'bio', required: false })]
    const data: Record<string, unknown> = {}
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('validates minLength for input fields', () => {
    const fields = [makeField({
      fieldName: 'name',
      fieldLabel: 'Name',
      required: true,
      validationRules: '{"minLength":3}'
    })]
    const data = { name: 'ab' }
    const result = validateFormData(fields, data)
    expect(result.valid).toBe(false)
    expect(result.errors.name).toBeDefined()
  })

  it('passes minLength when met', () => {
    const fields = [makeField({
      fieldName: 'name',
      fieldLabel: 'Name',
      required: true,
      validationRules: '{"minLength":3}'
    })]
    const data = { name: 'abc' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('validates maxLength', () => {
    const fields = [makeField({
      fieldName: 'name',
      fieldLabel: 'Name',
      required: true,
      validationRules: '{"maxLength":5}'
    })]
    const data = { name: 'too long name' }
    const result = validateFormData(fields, data)
    expect(result.valid).toBe(false)
    expect(result.errors.name).toBeDefined()
  })

  it('validates min for number fields', () => {
    const fields = [makeField({
      fieldName: 'age',
      fieldLabel: 'Age',
      fieldType: 'number',
      required: true,
      validationRules: '{"min":18}'
    })]
    const data = { age: 15 }
    const result = validateFormData(fields, data)
    expect(result.valid).toBe(false)
    expect(result.errors.age).toBeDefined()
  })

  it('validates max for number fields', () => {
    const fields = [makeField({
      fieldName: 'age',
      fieldLabel: 'Age',
      fieldType: 'number',
      required: true,
      validationRules: '{"max":120}'
    })]
    const data = { age: 150 }
    const result = validateFormData(fields, data)
    expect(result.valid).toBe(false)
    expect(result.errors.age).toBeDefined()
  })

  it('validates regex pattern', () => {
    const fields = [makeField({
      fieldName: 'email',
      fieldLabel: 'Email',
      required: true,
      validationRules: '{"pattern":"^\\\\S+@\\\\S+\\\\.\\\\S+$"}'
    })]
    const data = { email: 'not-an-email' }
    const result = validateFormData(fields, data)
    expect(result.valid).toBe(false)
    expect(result.errors.email).toBeDefined()
  })

  it('passes pattern when matched', () => {
    const fields = [makeField({
      fieldName: 'email',
      fieldLabel: 'Email',
      required: true,
      validationRules: '{"pattern":"^\\\\S+@\\\\S+\\\\.\\\\S+$"}'
    })]
    const data = { email: 'test@example.com' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('skips validationRules for empty optional field', () => {
    const fields = [makeField({
      fieldName: 'name',
      fieldLabel: 'Name',
      required: false,
      validationRules: '{"minLength":3}'
    })]
    const data: Record<string, unknown> = { name: '' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('handles checkbox empty array as invalid for required', () => {
    const fields = [makeField({
      fieldName: 'hobbies',
      fieldLabel: 'Hobbies',
      fieldType: 'checkbox',
      required: true
    })]
    const data = { hobbies: [] }
    expect(validateFormData(fields, data).valid).toBe(false)
  })

  it('handles invalid validationRules JSON gracefully', () => {
    const fields = [makeField({
      fieldName: 'name',
      fieldLabel: 'Name',
      required: true,
      validationRules: '{broken'
    })]
    const data = { name: 'John' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('validates required for file field', () => {
    const fields = [makeField({
      fieldName: 'attachment',
      fieldLabel: 'Attachment',
      fieldType: 'file',
      required: true
    })]
    const data = { attachment: '' }
    const result = validateFormData(fields, data)
    expect(result.valid).toBe(false)
    expect(result.errors.attachment).toBeDefined()
  })

  it('skips minLength validation for file field', () => {
    const fields = [makeField({
      fieldName: 'attachment',
      fieldLabel: 'Attachment',
      fieldType: 'file',
      required: true,
      validationRules: '{"minLength":10}'
    })]
    const data = { attachment: 'file.pdf' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('skips maxLength validation for file field', () => {
    const fields = [makeField({
      fieldName: 'attachment',
      fieldLabel: 'Attachment',
      fieldType: 'file',
      required: true,
      validationRules: '{"maxLength":3}'
    })]
    const data = { attachment: 'verylongfilename.pdf' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('skips pattern validation for file field', () => {
    const fields = [makeField({
      fieldName: 'attachment',
      fieldLabel: 'Attachment',
      fieldType: 'file',
      required: true,
      validationRules: '{"pattern":"^\\\\d+$"}'
    })]
    const data = { attachment: 'file.pdf' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })

  it('passes non-required file field with empty value', () => {
    const fields = [makeField({
      fieldName: 'attachment',
      fieldLabel: 'Attachment',
      fieldType: 'file',
      required: false
    })]
    const data: Record<string, unknown> = { attachment: '' }
    expect(validateFormData(fields, data).valid).toBe(true)
  })
})

describe('escapeCSVField', () => {
  it('returns plain value without escaping for simple strings', () => {
    expect(escapeCSVField('hello')).toBe('hello')
    expect(escapeCSVField('test123')).toBe('test123')
  })

  it('wraps value in quotes when it contains comma', () => {
    expect(escapeCSVField('San Francisco, CA')).toBe('"San Francisco, CA"')
  })

  it('wraps and escapes internal double quotes', () => {
    expect(escapeCSVField('He said "hello"')).toBe('"He said ""hello"""')
  })

  it('wraps value in quotes when it contains newline', () => {
    expect(escapeCSVField('line1\nline2')).toBe('"line1\nline2"')
  })

  it('wraps value in quotes when it contains carriage return', () => {
    expect(escapeCSVField('text\rwithCR')).toBe('"text\rwithCR"')
  })

  it('handles empty string', () => {
    expect(escapeCSVField('')).toBe('')
  })

  it('handles number values as strings', () => {
    expect(escapeCSVField(42)).toBe('42')
    expect(escapeCSVField(0)).toBe('0')
  })

  it('handles null and undefined', () => {
    expect(escapeCSVField(null as unknown as string)).toBe('')
    expect(escapeCSVField(undefined as unknown as string)).toBe('')
  })

  it('handles value with both comma and double quotes', () => {
    expect(escapeCSVField('a,"b",c')).toBe('"a,""b"",c"')
  })

  it('handles Chinese characters without unnecessary escaping', () => {
    expect(escapeCSVField('中文测试')).toBe('中文测试')
  })

  it('handles Chinese characters with commas', () => {
    expect(escapeCSVField('北京,上海,广州')).toBe('"北京,上海,广州"')
  })

  it('handles special characters like tabs', () => {
    expect(escapeCSVField('col1\tcol2')).toBe('"col1\tcol2"')
  })
})

const makeFlatRow = (overrides: Partial<FlattenedFormDataRecord> = {}): FlattenedFormDataRecord => ({
  id: 1,
  formId: 1,
  dataJson: '{}',
  submitterId: null,
  submitTime: '2024-01-01T00:00:00',
  createTime: '2024-01-01T00:00:00',
  ...overrides
})

describe('filterFormDataRows', () => {
  const rows: FlattenedFormDataRecord[] = [
    makeFlatRow({ id: 1, name: '张三', age: 25, city: '北京' }),
    makeFlatRow({ id: 2, name: '李四', age: 30, city: '上海' }),
    makeFlatRow({ id: 3, name: '王五', age: 28, city: '广州' })
  ]

  it('returns all rows when keyword is empty', () => {
    expect(filterFormDataRows(rows, '')).toEqual(rows)
  })

  it('filters rows matching keyword case-insensitively', () => {
    expect(filterFormDataRows(rows, '张')).toEqual([rows[0]])
  })

  it('returns empty array when no rows match', () => {
    expect(filterFormDataRows(rows, 'xyz')).toEqual([])
  })

  it('searches across all field values', () => {
    expect(filterFormDataRows(rows, '上海')).toEqual([rows[1]])
    expect(filterFormDataRows(rows, '25')).toEqual([rows[0]])
  })

  it('handles numbers by converting to string for matching', () => {
    expect(filterFormDataRows(rows, '30')).toEqual([rows[1]])
  })

  it('handles null and undefined field values', () => {
    const rowsWithNulls = [
      makeFlatRow({ id: 1, name: null, city: '北京' }),
      makeFlatRow({ id: 2, name: '测试', city: undefined })
    ]
    expect(filterFormDataRows(rowsWithNulls, '北京')).toEqual([rowsWithNulls[0]])
  })

  it('is case-insensitive for English text', () => {
    const engRows = [
      makeFlatRow({ id: 1, name: 'Alice', city: 'NYC' }),
      makeFlatRow({ id: 2, name: 'Bob', city: 'LA' })
    ]
    expect(filterFormDataRows(engRows, 'alice')).toEqual([engRows[0]])
    expect(filterFormDataRows(engRows, 'nyc')).toEqual([engRows[0]])
  })
})

describe('sortFormDataRows', () => {
  const rows: FlattenedFormDataRecord[] = [
    makeFlatRow({ id: 1, name: 'Charlie', age: 25 }),
    makeFlatRow({ id: 2, name: 'Alice', age: 30 }),
    makeFlatRow({ id: 3, name: 'Bob', age: 20 })
  ]

  it('sorts rows by string field ascending', () => {
    const result = sortFormDataRows(rows, 'name', 'asc')
    expect(result[0].name).toBe('Alice')
    expect(result[1].name).toBe('Bob')
    expect(result[2].name).toBe('Charlie')
  })

  it('sorts rows by string field descending', () => {
    const result = sortFormDataRows(rows, 'name', 'desc')
    expect(result[0].name).toBe('Charlie')
    expect(result[1].name).toBe('Bob')
    expect(result[2].name).toBe('Alice')
  })

  it('sorts rows by number field ascending', () => {
    const result = sortFormDataRows(rows, 'age', 'asc')
    expect(result[0].age).toBe(20)
    expect(result[1].age).toBe(25)
    expect(result[2].age).toBe(30)
  })

  it('sorts rows by number field descending', () => {
    const result = sortFormDataRows(rows, 'age', 'desc')
    expect(result[0].age).toBe(30)
    expect(result[1].age).toBe(25)
    expect(result[2].age).toBe(20)
  })

  it('returns new array without mutating original', () => {
    const original = [...rows]
    sortFormDataRows(rows, 'name', 'asc')
    expect(rows).toEqual(original)
  })

  it('handles null/undefined values by sorting them last', () => {
    const rowsWithNulls = [
      makeFlatRow({ id: 1, name: 'Bob', age: 25 }),
      makeFlatRow({ id: 2, name: null, age: 30 }),
      makeFlatRow({ id: 3, name: 'Alice', age: 20 })
    ]
    const result = sortFormDataRows(rowsWithNulls, 'name', 'asc')
    expect(result[0].name).toBe('Alice')
    expect(result[1].name).toBe('Bob')
    expect(result[2].name).toBeNull()
  })
})
