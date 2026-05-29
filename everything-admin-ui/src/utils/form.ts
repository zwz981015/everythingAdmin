import type { FormFieldDefinition, SysFormDataRecord, FlattenedFormDataRecord, ValidationRules } from '@/types/form'

export function parseDataJson(dataJson: string | null | undefined): Record<string, unknown> {
  if (!dataJson) return {}
  try {
    return JSON.parse(dataJson)
  } catch {
    return {}
  }
}

export function flattenFormDataRow(row: SysFormDataRecord): FlattenedFormDataRecord {
  const { dataJson, ...rest } = row
  const parsed = parseDataJson(dataJson)
  return { ...rest, ...parsed }
}

export function flattenFormDataRows(rows: readonly SysFormDataRecord[]): FlattenedFormDataRecord[] {
  return rows.map(flattenFormDataRow)
}

export function initFormData(
  fields: readonly FormFieldDefinition[],
  existingData?: Record<string, unknown>
): Record<string, unknown> {
  const initial: Record<string, unknown> = {}
  for (const field of fields) {
    if (existingData && field.fieldName in existingData) {
      initial[field.fieldName] = existingData[field.fieldName]
    } else if (field.fieldType === 'checkbox' || field.fieldType === 'cascader') {
      initial[field.fieldName] = field.defaultValue
        ? field.defaultValue.split(',').filter(Boolean)
        : []
    } else if (field.fieldType === 'number' || field.fieldType === 'rate' || field.fieldType === 'slider') {
      if (field.defaultValue && field.defaultValue !== '') {
        const num = Number(field.defaultValue)
        initial[field.fieldName] = isNaN(num) ? field.defaultValue : num
      } else {
        initial[field.fieldName] = field.defaultValue || ''
      }
    } else {
      initial[field.fieldName] = field.defaultValue || ''
    }
  }
  return initial
}

export function parseOptions(optionsString: string): string[] {
  if (!optionsString) return []
  const trimmed = optionsString.trim()
  if (!trimmed) return []
  if (trimmed.startsWith('[')) {
    try {
      const parsed = JSON.parse(trimmed)
      if (Array.isArray(parsed) && parsed.every((item): item is string => typeof item === 'string')) {
        return parsed
      }
    } catch { /* fall through to comma/newline split */ }
  }
  return trimmed
    .split(/[,\n]/)
    .map(s => s.trim())
    .filter(Boolean)
}

export interface ValidationResult {
  valid: boolean
  errors: Record<string, string>
}

function parseRules(rulesStr?: string): ValidationRules {
  if (!rulesStr) return {}
  try { return JSON.parse(rulesStr) } catch { return {} }
}

function isEmpty(val: unknown): boolean {
  if (val === null || val === undefined) return true
  if (typeof val === 'string') return val.trim() === ''
  if (Array.isArray(val)) return val.length === 0
  return false
}

export function sortFormDataRows(
  rows: readonly FlattenedFormDataRecord[],
  sortKey: string,
  order: 'asc' | 'desc' = 'asc'
): FlattenedFormDataRecord[] {
  const sorted = [...rows].sort((a, b) => {
    const aVal = a[sortKey]
    const bVal = b[sortKey]
    if (aVal === null || aVal === undefined) return 1
    if (bVal === null || bVal === undefined) return -1
    const aNum = Number(aVal)
    const bNum = Number(bVal)
    if (typeof aVal === 'number' && typeof bVal === 'number') {
      return aVal - bVal
    }
    if (!isNaN(aNum) && !isNaN(bNum) && (typeof aVal === 'number' || typeof bVal === 'number')) {
      return aNum - bNum
    }
    return String(aVal).localeCompare(String(bVal), 'zh-CN')
  })
  return order === 'desc' ? sorted.reverse() : sorted
}

export function filterFormDataRows(
  rows: readonly FlattenedFormDataRecord[],
  keyword: string
): FlattenedFormDataRecord[] {
  if (!keyword.trim()) return [...rows]
  const lowerKeyword = keyword.toLowerCase()
  return rows.filter(row =>
    Object.values(row).some(val => {
      if (val === null || val === undefined) return false
      return String(val).toLowerCase().includes(lowerKeyword)
    })
  )
}

export function escapeCSVField(val: unknown): string {
  if (val === null || val === undefined) return ''
  const str = String(val)
  if (str === '') return ''
  if (str.includes(',') || str.includes('"') || str.includes('\n') || str.includes('\r') || str.includes('\t')) {
    return `"${str.replace(/"/g, '""')}"`
  }
  return str
}

export function validateFormData(
  fields: readonly FormFieldDefinition[],
  data: Record<string, unknown>,
  t?: (key: string, params?: Record<string, unknown>) => string
): ValidationResult {
  const errors: Record<string, string> = {}

  for (const field of fields) {
    const value = data[field.fieldName]
    const rules = parseRules(field.validationRules)

    if (field.required && isEmpty(value)) {
      errors[field.fieldName] = t
        ? `${field.fieldLabel} ${t('form.required')}`
        : `${field.fieldLabel} 不能为空`
      continue
    }

    if (isEmpty(value)) continue

    if (field.fieldType === 'file') continue

    const strVal = String(value)
    const numVal = Number(value)

    if (rules.minLength !== undefined && strVal.length < rules.minLength) {
      errors[field.fieldName] = t
        ? `${field.fieldLabel} ${t('form.tooShort', { min: rules.minLength })}`
        : `${field.fieldLabel} 长度不能少于 ${rules.minLength} 个字符`
    }
    if (rules.maxLength !== undefined && strVal.length > rules.maxLength) {
      errors[field.fieldName] = t
        ? `${field.fieldLabel} ${t('form.tooLong', { max: rules.maxLength })}`
        : `${field.fieldLabel} 长度不能超过 ${rules.maxLength} 个字符`
    }
    if (rules.min !== undefined && !isNaN(numVal) && numVal < rules.min) {
      errors[field.fieldName] = t
        ? `${field.fieldLabel} ${t('form.minValue')}: ${rules.min}`
        : `${field.fieldLabel} 不能小于 ${rules.min}`
    }
    if (rules.max !== undefined && !isNaN(numVal) && numVal > rules.max) {
      errors[field.fieldName] = t
        ? `${field.fieldLabel} ${t('form.maxValue')}: ${rules.max}`
        : `${field.fieldLabel} 不能大于 ${rules.max}`
    }
    if (rules.pattern) {
      try {
        const re = new RegExp(rules.pattern)
        if (!re.test(strVal)) {
          errors[field.fieldName] = t
            ? `${field.fieldLabel} ${t('form.patternMismatch')}`
            : `${field.fieldLabel} 格式不正确`
        }
      } catch { /* invalid regex, skip */ }
    }
  }

  return { valid: Object.keys(errors).length === 0, errors }
}
