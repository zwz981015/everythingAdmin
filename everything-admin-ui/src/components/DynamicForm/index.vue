<template>
  <el-form :model="localModel" label-width="120px" :disabled="disabled">
    <template v-for="field in sortedFields" :key="field.tempId || field.id">
      <el-form-item
        :label="field.fieldLabel"
        :required="field.required"
        :prop="field.fieldName"
      >
        <!-- input -->
        <el-input
          v-if="field.fieldType === 'input'"
          :model-value="localModel[field.fieldName]"
          :placeholder="field.placeholder"
          @update:model-value="(val: string) => onChange(field.fieldName, val)"
        />
        <!-- textarea -->
        <el-input
          v-else-if="field.fieldType === 'textarea'"
          type="textarea"
          :rows="3"
          :model-value="localModel[field.fieldName]"
          :placeholder="field.placeholder"
          @update:model-value="(val: string) => onChange(field.fieldName, val)"
        />
        <!-- number -->
        <el-input-number
          v-else-if="field.fieldType === 'number'"
          :model-value="localModel[field.fieldName]"
          :placeholder="field.placeholder"
          @update:model-value="(val: number | undefined) => onChange(field.fieldName, val)"
        />
        <!-- select -->
        <el-select
          v-else-if="field.fieldType === 'select'"
          :model-value="localModel[field.fieldName]"
          :placeholder="field.placeholder"
          style="width:100%"
          @update:model-value="(val: string) => onChange(field.fieldName, val)"
        >
          <el-option
            v-for="opt in getOptions(field)"
            :key="opt"
            :label="opt"
            :value="opt"
          />
        </el-select>
        <!-- radio -->
        <el-radio-group
          v-else-if="field.fieldType === 'radio'"
          :model-value="localModel[field.fieldName]"
          @update:model-value="(val: string) => onChange(field.fieldName, val)"
        >
          <el-radio
            v-for="opt in getOptions(field)"
            :key="opt"
            :value="opt"
          >
            {{ opt }}
          </el-radio>
        </el-radio-group>
        <!-- checkbox -->
        <el-checkbox-group
          v-else-if="field.fieldType === 'checkbox'"
          :model-value="localModel[field.fieldName]"
          @update:model-value="(val: string[]) => onChange(field.fieldName, val)"
        >
          <el-checkbox
            v-for="opt in getOptions(field)"
            :key="opt"
            :label="opt"
            :value="opt"
          >
            {{ opt }}
          </el-checkbox>
        </el-checkbox-group>
        <!-- date -->
        <el-date-picker
          v-else-if="field.fieldType === 'date'"
          type="date"
          :model-value="localModel[field.fieldName]"
          :placeholder="field.placeholder"
          value-format="YYYY-MM-DD"
          style="width:100%"
          @update:model-value="(val: string) => onChange(field.fieldName, val)"
        />
        <!-- datetime -->
        <el-date-picker
          v-else-if="field.fieldType === 'datetime'"
          type="datetime"
          :model-value="localModel[field.fieldName]"
          :placeholder="field.placeholder"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width:100%"
          @update:model-value="(val: string) => onChange(field.fieldName, val)"
        />
        <!-- file upload -->
        <el-upload
          v-else-if="field.fieldType === 'file'"
          :auto-upload="false"
          :limit="1"
        >
          <el-button type="primary">选择文件</el-button>
          <template #tip>
            <div class="el-upload__tip">{{ field.placeholder }}</div>
          </template>
        </el-upload>
      </el-form-item>
    </template>
  </el-form>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { FormFieldDefinition } from '@/types/form'
import { parseOptions, validateFormData } from '@/utils/form'
import type { ValidationResult } from '@/utils/form'

const props = withDefaults(defineProps<{
  fields: readonly FormFieldDefinition[]
  modelValue: Record<string, unknown>
  disabled?: boolean
}>(), {
  disabled: false
})

const emit = defineEmits<{
  'update:modelValue': [value: Record<string, unknown>]
}>()

const sortedFields = computed(() =>
  [...props.fields].sort((a, b) => a.sortOrder - b.sortOrder)
)

const localModel = computed(() => props.modelValue)

const getOptions = (field: FormFieldDefinition): string[] => parseOptions(field.options)

const onChange = (fieldName: string, value: unknown) => {
  emit('update:modelValue', { ...props.modelValue, [fieldName]: value })
}

const validate = (): ValidationResult => {
  return validateFormData(props.fields, props.modelValue)
}

defineExpose({ validate })
</script>
