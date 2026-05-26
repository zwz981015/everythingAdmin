/** All supported form field types */
export type FormFieldType =
  | 'input'
  | 'textarea'
  | 'select'
  | 'radio'
  | 'checkbox'
  | 'date'
  | 'datetime'
  | 'number'
  | 'file'

/** Field definition matching backend SysFormField with frontend conveniences */
export interface FormFieldDefinition {
  id?: number
  tempId?: string
  formId?: number
  fieldName: string
  fieldLabel: string
  fieldType: FormFieldType
  required: boolean
  placeholder: string
  defaultValue: string
  options: string
  sortOrder: number
  validationRules?: string
}

/** Raw API response for form data record (SysFormData entity) */
export interface SysFormDataRecord {
  id: number
  formId: number
  dataJson: string
  submitterId: number | null
  submitTime: string
  createTime: string
}

/** Flattened form data record - dataJson parsed into top-level properties */
export interface FlattenedFormDataRecord extends Omit<SysFormDataRecord, 'dataJson'> {
  [fieldName: string]: unknown
}
