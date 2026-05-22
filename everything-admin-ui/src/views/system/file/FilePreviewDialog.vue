<template>
  <el-dialog
    :model-value="modelValue"
    :title="file.originalName"
    :width="dialogWidth"
    @update:model-value="$emit('update:modelValue', $event)"
    destroy-on-close
  >
    <div class="preview-body">
      <img v-if="category === 'image'" :src="fileUrl" :alt="file.originalName" class="preview-image" />

      <video v-else-if="category === 'video'" :src="fileUrl" controls class="preview-video" />

      <audio v-else-if="category === 'audio'" :src="fileUrl" controls class="preview-audio" />

      <iframe v-else-if="isPdf" :src="fileUrl" class="preview-pdf" />

      <div v-else-if="category === 'code' || category === 'document'" class="preview-text-area">
        <div v-if="loadingText" class="preview-loading">
          <el-icon class="is-loading" :size="32"><Loading /></el-icon>
        </div>
        <div v-else-if="textError" class="preview-error">
          <p>{{ $t('file.previewFail') }}</p>
        </div>
        <pre v-else class="preview-text">{{ textContent }}</pre>
      </div>

      <div v-else class="preview-unsupported">
        <p>{{ $t('file.previewUnsupported') }}</p>
      </div>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, computed, onBeforeUnmount } from 'vue'
import type { SysFile } from '@/api/modules/file'
import { getFileTypeCategory } from '@/utils/file'
import type { FileTypeCategory } from '@/utils/file'
import { Loading } from '@element-plus/icons-vue'

const props = defineProps<{
  modelValue: boolean
  file: SysFile
  fileUrl: string
}>()

defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const category = computed<FileTypeCategory>(() => getFileTypeCategory(props.file.fileType))
const isPdf = computed(() => props.file.fileType?.toLowerCase() === 'pdf')

const dialogWidth = computed(() => {
  switch (category.value) {
    case 'video': return '900px'
    case 'audio': return '500px'
    default: return '800px'
  }
})

const loadingText = ref(false)
const textError = ref(false)
const textContent = ref('')
let abortController: AbortController | null = null

const fetchTextContent = async () => {
  abortController?.abort()
  abortController = new AbortController()
  loadingText.value = true
  textError.value = false
  textContent.value = ''

  try {
    const res = await fetch(props.fileUrl, { signal: abortController.signal })
    if (!res.ok) throw new Error('Fetch failed')
    textContent.value = await res.text()
  } catch (err: unknown) {
    if (err instanceof DOMException && err.name === 'AbortError') return
    textError.value = true
  } finally {
    loadingText.value = false
  }
}

watch(() => props.modelValue, (visible) => {
  if (visible && (category.value === 'code' || category.value === 'document') && !isPdf.value) {
    fetchTextContent()
  }
}, { immediate: true })

onBeforeUnmount(() => {
  abortController?.abort()
})
</script>

<style scoped>
.preview-body {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100px;
}
.preview-image {
  max-width: 100%;
  max-height: 600px;
  object-fit: contain;
}
.preview-video {
  width: 100%;
  max-height: 500px;
  border-radius: 6px;
  outline: none;
}
.preview-audio {
  width: 100%;
  margin: 20px 0;
}
.preview-pdf {
  width: 100%;
  height: 600px;
  border: none;
}
.preview-text-area {
  width: 100%;
  max-height: 500px;
  overflow: auto;
}
.preview-text {
  margin: 0;
  padding: 14px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  color: var(--el-text-color-primary);
}
.preview-loading, .preview-error, .preview-unsupported {
  padding: 48px 0;
  text-align: center;
  color: var(--el-text-color-secondary);
}
</style>
