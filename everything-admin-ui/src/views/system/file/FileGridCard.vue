<template>
  <div class="file-grid-card" @click="$emit('preview', file)">
    <div class="file-grid-thumbnail" v-if="isImage">
      <img :src="fileUrl" :alt="file.originalName" loading="lazy" />
    </div>
    <div class="file-grid-icon" v-else>
      <el-icon :size="36">
        <component :is="fileIcon" />
      </el-icon>
    </div>
    <div class="file-grid-overlay">
      <el-button
        link
        type="primary"
        size="small"
        @click.stop="$emit('copyUrl', fileUrl)"
      >
        <el-icon><Link /></el-icon>
      </el-button>
    </div>
    <div class="file-grid-info">
      <span class="file-grid-name" :title="file.originalName">{{ file.originalName }}</span>
      <span class="file-grid-size">{{ formatSize(file.fileSize) }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { SysFile } from '@/api/modules/file'
import { formatSize, getFileIcon, isImageFile } from '@/utils/file'

const props = defineProps<{
  file: SysFile
}>()

defineEmits<{
  preview: [file: SysFile]
  copyUrl: [url: string]
}>()

const isImage = computed(() => isImageFile(props.file.fileType))
const fileIcon = computed(() => getFileIcon(props.file.fileType))

const fileUrl = computed(() => {
  if (props.file.storageType === 'local') {
    return `/api/system/file/stream/${props.file.fileName}`
  }
  return props.file.filePath
})
</script>

<style scoped>
.file-grid-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 10px;
  cursor: pointer;
  transition: border-color 0.2s, box-shadow 0.2s, transform 0.15s;
  background: var(--el-fill-color-blank);
  position: relative;
  overflow: hidden;
}
.file-grid-card:hover {
  border-color: var(--el-color-primary-light-3);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transform: translateY(-2px);
}

.file-grid-thumbnail {
  width: 100%;
  aspect-ratio: 4 / 3;
  overflow: hidden;
  border-radius: 6px;
  background: var(--el-fill-color-light);
  display: flex;
  align-items: center;
  justify-content: center;
}
.file-grid-thumbnail img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.file-grid-icon {
  width: 100%;
  aspect-ratio: 4 / 3;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--el-text-color-secondary);
  background: var(--el-fill-color-light);
  border-radius: 6px;
}

.file-grid-overlay {
  position: absolute;
  top: 6px;
  right: 6px;
  opacity: 0;
  transition: opacity 0.2s;
}
.file-grid-card:hover .file-grid-overlay {
  opacity: 1;
}

.file-grid-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: 100%;
  margin-top: 8px;
  gap: 2px;
}
.file-grid-name {
  font-size: 12px;
  max-width: 100%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: var(--el-text-color-primary);
}
.file-grid-size {
  font-size: 11px;
  color: var(--el-text-color-secondary);
}
</style>
