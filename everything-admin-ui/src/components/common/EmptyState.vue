<template>
  <div class="empty-state">
    <div class="empty-icon">
      <el-icon :size="64" color="#c0c4cc">
        <component :is="iconComponent" />
      </el-icon>
    </div>
    <div class="empty-text">{{ text }}</div>
    <div v-if="$slots.action" class="empty-action">
      <slot name="action" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { FolderOpened } from '@element-plus/icons-vue'

const props = withDefaults(defineProps<{
  icon?: string
  text?: string
}>(), {
  icon: 'FolderOpened',
  text: '暂无数据'
})

// 动态组件映射
const iconMap: Record<string, any> = {
  FolderOpened
}

const iconComponent = computed(() => iconMap[props.icon] || FolderOpened)
</script>

<style scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  margin-bottom: 16px;
  opacity: 0.6;
}

.empty-text {
  font-size: 14px;
  color: #909399;
  margin-bottom: 16px;
}

.empty-action {
  margin-top: 8px;
}
</style>
