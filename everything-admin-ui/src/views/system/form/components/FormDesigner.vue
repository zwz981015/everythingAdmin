<template>
  <el-dialog
    v-model="visible"
    :title="$t('form.formDesigner')"
    width="960px"
    destroy-on-close
    :close-on-click-modal="false"
    class="form-designer-dialog"
  >
    <div class="designer-container">
      <!-- Left Panel: Field Types -->
      <div class="left-panel">
        <div class="panel-title">{{ $t('form.fieldTypesTitle') }}</div>
        <div class="field-type-list">
          <div
            v-for="type in fieldTypes"
            :key="type.value"
            class="field-type-item"
            @click="addField(type.value)"
          >
            <el-icon class="field-icon"><component :is="type.icon" /></el-icon>
            <span class="field-label">{{ type.label }}</span>
          </div>
        </div>
      </div>

      <!-- Center Panel: Canvas -->
      <div class="center-panel">
        <div class="panel-title" style="display:flex;justify-content:space-between;align-items:center">
          <span>{{ $t('form.formCanvas') }}</span>
          <el-switch v-model="previewMode" size="small" :active-text="$t('form.preview')" :inactive-text="$t('form.designMode')" />
        </div>
        <div class="canvas-area">
          <template v-if="previewMode">
            <DynamicForm v-if="fields.length > 0" :fields="fields" :model-value="previewData" />
            <el-empty v-else :description="$t('form.noFieldsYet')" :image-size="80" />
          </template>
          <template v-else-if="fields.length > 0">
            <div
              v-for="(field, index) in fields"
              :key="field.tempId || field.id"
              class="field-row"
              :class="{ active: selectedField?.tempId === field.tempId || selectedField?.id === field.id, 'drag-over': dragIndex === index }"
              draggable="true"
              @click="selectField(field)"
              @dragstart="handleDragStart(index)"
              @dragover.prevent="handleDragOver(index)"
              @dragend="handleDragEnd"
              @drop="handleDrop(index)"
            >
              <div class="field-info">
                <el-tag size="small" class="field-type-tag">{{ getFieldTypeLabel(field.fieldType) }}</el-tag>
                <span class="field-name">{{ field.fieldLabel }}</span>
                <span v-if="field.required" class="required-mark">*</span>
              </div>
              <div class="field-actions">
                <el-button
                  link
                  type="primary"
                  size="small"
                  :disabled="index === 0"
                  @click.stop="moveField(index, -1)"
                  :title="$t('form.moveUp')"
                >
                  <el-icon><ArrowUp /></el-icon>
                </el-button>
                <el-button
                  link
                  type="primary"
                  size="small"
                  :disabled="index === fields.length - 1"
                  @click.stop="moveField(index, 1)"
                  :title="$t('form.moveDown')"
                >
                  <el-icon><ArrowDown /></el-icon>
                </el-button>
                <el-button
                  link
                  type="primary"
                  size="small"
                  @click.stop="duplicateField(index)"
                  :title="$t('form.duplicateField')"
                >
                  <el-icon><CopyDocument /></el-icon>
                </el-button>
                <el-button
                  link
                  type="danger"
                  size="small"
                  @click.stop="deleteField(index)"
                  :title="$t('common.delete')"
                >
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
          </template>
          <el-empty v-else :description="$t('form.dragHint')" :image-size="80" />
        </div>
      </div>

      <!-- Right Panel: Properties -->
      <div class="right-panel">
        <div class="panel-title">{{ $t('form.fieldProperties') }}</div>
        <div class="properties-form" v-if="selectedField">
          <el-form :model="selectedField" label-width="80px" size="small">
            <el-form-item :label="$t('form.fieldName')">
              <el-input v-model="selectedField.fieldName" :placeholder="$t('form.fieldNamePlaceholder')" />
            </el-form-item>
            <el-form-item :label="$t('form.fieldLabel')">
              <el-input v-model="selectedField.fieldLabel" :placeholder="$t('form.fieldLabelPlaceholder')" />
            </el-form-item>
            <el-form-item :label="$t('form.fieldType')">
              <el-input v-model="selectedField.fieldType" disabled />
            </el-form-item>
            <el-form-item :label="$t('form.required')">
              <el-switch v-model="selectedField.required" />
            </el-form-item>
            <el-form-item :label="$t('form.placeholder')">
              <el-input v-model="selectedField.placeholder" :placeholder="$t('form.placeholderPlaceholder')" />
            </el-form-item>
            <el-form-item :label="$t('form.defaultValue')">
              <el-input v-model="selectedField.defaultValue" :placeholder="$t('form.defaultValuePlaceholder')" />
            </el-form-item>
            <el-form-item
              v-if="['select', 'radio', 'checkbox'].includes(selectedField.fieldType)"
              :label="$t('form.options')"
            >
              <el-input
                v-model="optionsText"
                type="textarea"
                :rows="4"
                :placeholder="$t('form.optionsHint')"
                @input="updateOptions"
              />
            </el-form-item>
            <el-form-item>
              <el-button link type="primary" @click="showValidationRules = !showValidationRules">
                <el-icon><component :is="showValidationRules ? ArrowUp : ArrowDown" /></el-icon>
                {{ showValidationRules ? $t('form.collapse') : $t('form.expand') }}{{ $t('form.validationRules') }}
              </el-button>
            </el-form-item>
            <template v-if="showValidationRules">
              <el-form-item v-if="['input', 'textarea'].includes(selectedField.fieldType)" :label="$t('form.minLength')">
                <el-input-number :model-value="currentValidationRules.minLength" :min="0" size="small" @update:model-value="(v: number | undefined) => setValidationRule('minLength', v)" />
              </el-form-item>
              <el-form-item v-if="['input', 'textarea'].includes(selectedField.fieldType)" :label="$t('form.maxLength')">
                <el-input-number :model-value="currentValidationRules.maxLength" :min="0" size="small" @update:model-value="(v: number | undefined) => setValidationRule('maxLength', v)" />
              </el-form-item>
              <el-form-item v-if="selectedField.fieldType === 'number'" :label="$t('form.minValue')">
                <el-input-number :model-value="currentValidationRules.min" size="small" @update:model-value="(v: number | undefined) => setValidationRule('min', v)" />
              </el-form-item>
              <el-form-item v-if="selectedField.fieldType === 'number'" :label="$t('form.maxValue')">
                <el-input-number :model-value="currentValidationRules.max" size="small" @update:model-value="(v: number | undefined) => setValidationRule('max', v)" />
              </el-form-item>
              <el-form-item :label="$t('form.pattern')">
                <el-input :model-value="currentValidationRules.pattern" :placeholder="$t('form.patternPlaceholder')" size="small" @update:model-value="(v: string) => setValidationRule('pattern', v)" />
              </el-form-item>
            </template>
            <el-form-item :label="$t('form.sortOrder')">
              <el-input-number v-model="selectedField.sortOrder" :min="0" :step="1" />
            </el-form-item>
          </el-form>
        </div>
        <el-empty v-else :description="$t('form.fieldProperties')" :image-size="80" />
      </div>
    </div>

    <!-- Bottom Actions -->
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="visible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">{{ $t('common.save') }}</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import {
  ArrowUp, ArrowDown, Delete, CopyDocument,
  Edit, Document, List, CircleCheck, Finished,
  Calendar, Timer, Sort, PictureFilled,
  Star, Histogram, Menu as MenuIcon
} from '@element-plus/icons-vue'
import type { FormFieldType, FormFieldDefinition, ValidationRules } from '@/types/form'
import { formDefinitionApi, formFieldApi } from '@/api/modules'
import DynamicForm from '@/components/DynamicForm/index.vue'

const { t } = useI18n()

const visible = ref(false)
const formId = ref<number>(0)
const fields = ref<FormFieldDefinition[]>([])
const selectedField = ref<FormFieldDefinition | null>(null)
const saving = ref(false)
const optionsText = ref('')
const previewMode = ref(false)
const dragIndex = ref<number | null>(null)
const showValidationRules = ref(false)

const fieldTypes = [
  { value: 'input', label: t('form.fieldTypes.input'), icon: Edit },
  { value: 'textarea', label: t('form.fieldTypes.textarea'), icon: Document },
  { value: 'select', label: t('form.fieldTypes.select'), icon: List },
  { value: 'radio', label: t('form.fieldTypes.radio'), icon: CircleCheck },
  { value: 'checkbox', label: t('form.fieldTypes.checkbox'), icon: Finished },
  { value: 'date', label: t('form.fieldTypes.date'), icon: Calendar },
  { value: 'datetime', label: t('form.fieldTypes.datetime'), icon: Timer },
  { value: 'number', label: t('form.fieldTypes.number'), icon: Sort },
  { value: 'file', label: t('form.fieldTypes.file'), icon: PictureFilled },
  { value: 'rate', label: t('form.fieldTypes.rate'), icon: Star },
  { value: 'slider', label: t('form.fieldTypes.slider'), icon: Histogram },
  { value: 'cascader', label: t('form.fieldTypes.cascader'), icon: MenuIcon }
] as const

let tempIdCounter = 0

const getFieldTypeLabel = (type: string) => {
  const found = fieldTypes.find((ft) => ft.value === type)
  return found ? found.label : type
}

const generateTempId = () => {
  tempIdCounter += 1
  return `temp_${tempIdCounter}_${Date.now()}`
}

const addField = (type: FormFieldType) => {
  const newField: FormFieldDefinition = {
    tempId: generateTempId(),
    formId: formId.value,
    fieldName: `field_${tempIdCounter}`,
    fieldLabel: `${getFieldTypeLabel(type)}_${tempIdCounter}`,
    fieldType: type,
    required: false,
    placeholder: '',
    defaultValue: '',
    options: '',
    sortOrder: fields.value.length
  }
  fields.value = [...fields.value, newField]
  selectField(newField)
  nextTick(() => {
    ElMessage.success(t('form.fieldAdded'))
  })
}

const selectField = (field: FormFieldDefinition) => {
  selectedField.value = field
  showValidationRules.value = !!field.validationRules
  if (['select', 'radio', 'checkbox'].includes(field.fieldType)) {
    optionsText.value = field.options ? field.options.split(',').join('\n') : ''
  } else {
    optionsText.value = ''
  }
}

const updateOptions = () => {
  if (selectedField.value && ['select', 'radio', 'checkbox'].includes(selectedField.value.fieldType)) {
    selectedField.value.options = optionsText.value
      .split('\n')
      .map((s) => s.trim())
      .filter((s) => s.length > 0)
      .join(',')
  }
}

const previewData = computed(() => {
  const data: Record<string, unknown> = {}
  fields.value.forEach(f => { data[f.fieldName] = f.defaultValue || '' })
  return data
})

const parseValidationRules = (rules?: string): ValidationRules => {
  if (!rules) return {}
  try { return JSON.parse(rules) } catch { return {} }
}

const currentValidationRules = computed<ValidationRules>(() => {
  return parseValidationRules(selectedField.value?.validationRules)
})

const setValidationRule = (key: keyof ValidationRules, value: unknown) => {
  if (!selectedField.value) return
  const rules = { ...parseValidationRules(selectedField.value.validationRules) }
  if (value === undefined || value === null || value === '') {
    delete rules[key]
  } else {
    (rules as Record<string, unknown>)[key] = value
  }
  selectedField.value.validationRules = Object.keys(rules).length > 0 ? JSON.stringify(rules) : ''
}

const handleDragStart = (index: number) => {
  dragIndex.value = index
}

const handleDragOver = (index: number) => {
  dragIndex.value = index
}

const handleDrop = (index: number) => {
  if (dragIndex.value === null || dragIndex.value === index) return
  const newFields = [...fields.value]
  const [moved] = newFields.splice(dragIndex.value, 1)
  newFields.splice(index, 0, moved)
  newFields.forEach((f, i) => { f.sortOrder = i })
  fields.value = newFields
  dragIndex.value = null
}

const handleDragEnd = () => {
  dragIndex.value = null
}

const moveField = (index: number, direction: number) => {
  const newIndex = index + direction
  if (newIndex < 0 || newIndex >= fields.value.length) return
  const newFields = [...fields.value]
  const temp = newFields[index]
  newFields[index] = newFields[newIndex]
  newFields[newIndex] = temp
  newFields.forEach((f, i) => {
    f.sortOrder = i
  })
  fields.value = newFields
}

const deleteField = (index: number) => {
  const deletedField = fields.value[index]
  fields.value = fields.value.filter((_, i) => i !== index)
  if (selectedField.value && (selectedField.value.tempId === deletedField.tempId || selectedField.value.id === deletedField.id)) {
    selectedField.value = null
    optionsText.value = ''
  }
  fields.value.forEach((f, i) => {
    f.sortOrder = i
  })
  ElMessage.success(t('form.fieldDeleted'))
}

const duplicateField = (index: number) => {
  const source = fields.value[index]
  const newField: FormFieldDefinition = {
    tempId: generateTempId(),
    formId: formId.value,
    fieldName: `${source.fieldName}_copy`,
    fieldLabel: `${source.fieldLabel}_副本`,
    fieldType: source.fieldType,
    required: source.required,
    placeholder: source.placeholder,
    defaultValue: source.defaultValue,
    options: source.options,
    sortOrder: fields.value.length
  }
  const newFields = [...fields.value]
  newFields.splice(index + 1, 0, newField)
  newFields.forEach((f, i) => { f.sortOrder = i })
  fields.value = newFields
  selectField(newField)
  ElMessage.success(t('form.copySuccess'))
}

const open = async (id: number) => {
  formId.value = id
  fields.value = []
  selectedField.value = null
  optionsText.value = ''
  tempIdCounter = 0
  visible.value = true

  try {
    const res = await formDefinitionApi.getDetail(id)
    if (res.data) {
      const existingFields = res.data.fields || []
      fields.value = existingFields.map((f: any, index: number) => ({
        id: f.id,
        formId: f.formId,
        fieldName: f.fieldName || '',
        fieldLabel: f.fieldLabel || '',
        fieldType: f.fieldType || 'input',
        required: f.required === 1,
        placeholder: f.placeholder || '',
        defaultValue: f.defaultValue || '',
        options: f.options || '',
        sortOrder: f.sortOrder !== undefined ? f.sortOrder : index
      }))
      if (fields.value.length > 0) {
        selectField(fields.value[0])
      }
    }
  } catch (error) {
    ElMessage.error(t('form.loadDetailFail'))
  }
}

const handleSave = async () => {
  if (fields.value.length === 0) {
    ElMessage.warning(t('form.atLeastOneField'))
    return
  }

  for (const field of fields.value) {
    if (!field.fieldName.trim()) {
      ElMessage.warning(t('form.fieldNameRequired'))
      selectField(field)
      return
    }
    if (!field.fieldLabel.trim()) {
      ElMessage.warning(t('form.fieldLabelRequired'))
      selectField(field)
      return
    }
  }

  const nameSet = new Set<string>()
  for (const field of fields.value) {
    const name = field.fieldName.trim().toLowerCase()
    if (nameSet.has(name)) {
      ElMessage.warning(t('form.fieldNameDuplicate'))
      selectField(field)
      return
    }
    nameSet.add(name)
  }

  saving.value = true
  try {
    const batchFields = fields.value.map((field) => ({
      id: field.id,
      formId: formId.value,
      fieldName: field.fieldName.trim(),
      fieldLabel: field.fieldLabel.trim(),
      fieldType: field.fieldType,
      required: field.required ? 1 : 0,
      placeholder: field.placeholder,
      defaultValue: field.defaultValue,
      options: field.options,
      sortOrder: field.sortOrder,
      validationRules: field.validationRules || ''
    }))

    await formFieldApi.createBatch(batchFields)
    ElMessage.success(t('common.saveSuccess'))
    visible.value = false
  } catch (error) {
    ElMessage.error(t('form.saveFail'))
  } finally {
    saving.value = false
  }
}

defineExpose({
  open
})
</script>

<style scoped>
.designer-container {
  display: flex;
  height: 560px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.left-panel {
  width: 200px;
  border-right: 1px solid #e4e7ed;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.panel-title {
  padding: 12px 16px;
  font-weight: 600;
  font-size: 14px;
  color: #303133;
  border-bottom: 1px solid #e4e7ed;
  background-color: #fff;
}

.field-type-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.field-type-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  margin-bottom: 6px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  background-color: #fff;
  border: 1px solid transparent;
}

.field-type-item:hover {
  background-color: #ecf5ff;
  border-color: #a0cfff;
  color: #409eff;
}

.field-icon {
  font-size: 16px;
}

.field-label {
  font-size: 13px;
}

.center-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  background-color: #fff;
}

.canvas-area {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.field-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  margin-bottom: 8px;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
  cursor: pointer;
  transition: all 0.2s;
  background-color: #fafafa;
}

.field-row:hover {
  border-color: #c6e2ff;
  background-color: #f0f9ff;
}

.field-row.active {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.field-row.drag-over {
  border-color: #409eff;
  border-style: dashed;
  background-color: #ecf5ff;
}

.field-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
  min-width: 0;
}

.field-type-tag {
  flex-shrink: 0;
}

.field-name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.required-mark {
  color: #f56c6c;
  font-size: 14px;
}

.field-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.right-panel {
  width: 280px;
  border-left: 1px solid #e4e7ed;
  background-color: #f5f7fa;
  display: flex;
  flex-direction: column;
}

.properties-form {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
