<template>
  <nav aria-label="面包屑导航">
    <el-breadcrumb separator="/">
    <el-breadcrumb-item :to="{ path: '/' }">{{ $t('route.dashboard') }}</el-breadcrumb-item>
    <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path">
      {{ getTitle(item) }}
    </el-breadcrumb-item>
  </el-breadcrumb>
  </nav>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'

const route = useRoute()
const { t } = useI18n()

const breadcrumbs = computed(() => {
  return route.matched.filter(item => item.meta?.title || item.name).slice(1)
})

const getTitle = (item: any) => {
  const title = item.meta?.title
  if (!title) return item.name
  // 如果是 i18n key，尝试翻译
  if (title.includes('/') || title.startsWith('route.')) {
    return t(title)
  }
  return title
}
</script>

<style scoped>
.el-breadcrumb {
  font-size: 14px;
}

.el-breadcrumb__inner {
  color: var(--text-secondary);
  transition: color 0.15s;
}

.el-breadcrumb__inner.is-link:hover {
  color: var(--color-primary);
}

.el-breadcrumb__separator {
  color: var(--text-placeholder);
}
</style>
