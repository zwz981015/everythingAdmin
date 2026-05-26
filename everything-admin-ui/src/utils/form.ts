import type { FormFieldDefinition, SysFormDataRecord, FlattenedFormDataRecord } from '@/types/form'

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
    } else if (field.fieldType === 'checkbox') {
      initial[field.fieldName] = field.defaultValue
        ? field.defaultValue.split(',').filter(Boolean)
        : []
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
