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
  | 'rate'
  | 'slider'
  | 'cascader'

/** Validation rules stored as JSON in field definition */
export interface ValidationRules {
  minLength?: number
  maxLength?: number
  min?: number
  max?: number
  pattern?: string
}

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

/** Form definition record for list display */
export interface FormDefinitionRecord {
  id: number
  formName: string
  formKey: string
  description: string
  status: number
  createTime: string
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

/** API parameter types */
export interface CreateFormDefinitionParams {
  formName: string
  formKey: string
  description?: string
  status: number
}

export interface UpdateFormDefinitionParams extends Partial<CreateFormDefinitionParams> {
  id: number
}

export interface CreateFormDataParams {
  formId: number
  dataJson: string
}

export interface UpdateFormDataParams {
  id: number
  formId: number
  dataJson: string
}

export interface CreateFormFieldParams {
  formId: number
  fieldName: string
  fieldLabel: string
  fieldType: FormFieldType
  sortOrder: number
  required?: number
  placeholder?: string
  defaultValue?: string
  options?: string
  validationRules?: string
}
