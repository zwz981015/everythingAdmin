<template>
  <el-button :type="type" :loading="loading" @click="handleExport">
    <el-icon><Download /></el-icon>
    {{ label }}
  </el-button>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { Download } from '@element-plus/icons-vue'
import request from '@/api/request'

interface Props {
  apiUrl: string
  filename: string
  label?: string
  type?: 'primary' | 'success' | 'warning' | 'danger' | 'info'
}

const props = withDefaults(defineProps<Props>(), {
  label: '导出',
  type: 'warning'
})

const loading = ref(false)

const handleExport = async () => {
  loading.value = true
  try {
    const res: any = await request.post(props.apiUrl, {}, { responseType: 'blob' })
    const blob = new Blob([res], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${props.filename}_${Date.now()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error: unknown) {
    if (error instanceof Error && error.message !== '请求失败') {
      console.error('导出失败:', error)
      ElMessage.error('导出失败')
    }
  } finally {
    loading.value = false
  }
}
</script>
