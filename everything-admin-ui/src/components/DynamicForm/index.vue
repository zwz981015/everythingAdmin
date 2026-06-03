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
        <div
          v-else-if="field.fieldType === 'file'"
          class="file-field"
        >
          <template v-if="localModel[field.fieldName]">
            <div class="file-preview">
              <template v-if="isImageUrl(String(localModel[field.fieldName]))">
                <el-image
                  :src="String(localModel[field.fieldName])"
                  :preview-src-list="[String(localModel[field.fieldName])]"
                  fit="cover"
                  style="width: 80px; height: 80px; border-radius: 6px; cursor: pointer;"
                  :preview-teleported="true"
                />
              </template>
              <template v-else>
                <el-link :href="String(localModel[field.fieldName])" target="_blank" class="file-name">
                  {{ extractFileName(String(localModel[field.fieldName])) }}
                </el-link>
              </template>
              <el-button v-if="!disabled" link type="danger" size="small" @click="removeFile(field.fieldName)">
                {{ $t('form.removeFile') }}
              </el-button>
            </div>
          </template>
          <template v-else>
            <el-upload
              :auto-upload="false"
              :limit="1"
              :show-file-list="false"
              :disabled="disabled"
              @change="(uploadFile: any) => handleFileSelect(field.fieldName, uploadFile)"
            >
              <el-button type="primary" :disabled="disabled" :loading="uploadState[field.fieldName] === 'uploading'">
                {{ $t('form.selectFile') }}
              </el-button>
              <template #tip>
                <div class="el-upload__tip">{{ field.placeholder }}</div>
              </template>
            </el-upload>
            <p v-if="uploadState[field.fieldName] === 'error'" class="upload-error">
              {{ uploadError[field.fieldName] || $t('form.uploadFail') }}
            </p>
          </template>
        </div>
        <!-- rate -->
        <el-rate
          v-else-if="field.fieldType === 'rate'"
          :model-value="localModel[field.fieldName] as number"
          @update:model-value="(val: number) => onChange(field.fieldName, val)"
        />
        <!-- slider -->
        <el-slider
          v-else-if="field.fieldType === 'slider'"
          :model-value="localModel[field.fieldName] as number"
          :placeholder="field.placeholder"
          style="width:100%"
          @update:model-value="(val: number) => onChange(field.fieldName, val)"
        />
        <!-- cascader -->
        <el-cascader
          v-else-if="field.fieldType === 'cascader'"
          :model-value="localModel[field.fieldName] as string[]"
          :options="getCascaderOptions(field)"
          :placeholder="field.placeholder"
          style="width:100%"
          @update:model-value="(val: string[]) => onChange(field.fieldName, val)"
        />
      </el-form-item>
    </template>
  </el-form>
</template>

<script setup lang="ts">
import { computed, reactive } from 'vue'
import type { FormFieldDefinition } from '@/types/form'
import { parseOptions, validateFormData } from '@/utils/form'
import type { ValidationResult } from '@/utils/form'
import { fileApi } from '@/api/modules'
import { isImageUrl } from '@/utils/file'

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

interface CascaderOption {
  value: string
  label: string
  children?: CascaderOption[]
}

const getCascaderOptions = (field: FormFieldDefinition): CascaderOption[] => {
  if (!field.options) return []
  const trimmed = field.options.trim()
  if (trimmed.startsWith('[')) {
    try {
      return JSON.parse(trimmed)
    } catch { /* fall through */ }
  }
  return parseOptions(field.options).map(opt => ({ value: opt, label: opt }))
}

const onChange = (fieldName: string, value: unknown) => {
  emit('update:modelValue', { ...props.modelValue, [fieldName]: value })
}

const validate = (): ValidationResult => {
  return validateFormData(props.fields, props.modelValue)
}

defineExpose({ validate })

/* 文件上传状态 */
type UploadStatus = 'idle' | 'uploading' | 'done' | 'error'
const uploadState = reactive<Record<string, UploadStatus>>({})
const uploadError = reactive<Record<string, string>>({})

const extractFileName = (urlOrPath: string): string => {
  const parts = urlOrPath.split('/')
  const raw = parts[parts.length - 1] || urlOrPath
  return decodeURIComponent(raw)
}

const handleFileSelect = async (fieldName: string, uploadFile: { raw?: File }) => {
  const file = uploadFile.raw
  if (!file) return

  uploadState[fieldName] = 'uploading'

  try {
    const res = await fileApi.upload(file)
    const url = (res as any).data?.url || (res as any).url || ''
    onChange(fieldName, url)
    uploadState[fieldName] = 'done'
  } catch (err: unknown) {
    uploadState[fieldName] = 'error'
    uploadError[fieldName] = err instanceof Error ? err.message : ''
  }
}

const removeFile = (fieldName: string) => {
  onChange(fieldName, '')
  uploadState[fieldName] = 'idle'
  uploadError[fieldName] = ''
}
</script>

<style scoped>
.file-field {
  width: 100%;
}

.file-preview {
  display: flex;
  align-items: center;
  gap: 8px;
}

.file-name {
  margin-right: 8px;
}

.upload-error {
  margin-top: 4px;
  color: #f56c6c;
  font-size: 12px;
}
</style>
