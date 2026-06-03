<template>
  <el-sub-menu
    v-if="menu.children && menu.children.length > 0"
    :index="menu.path ? '/' + menu.path : `menu-${menu.id}`"
  >
    <template #title>
      <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
      <span>{{ menu.name }}</span>
    </template>
    <SidebarMenuItem
      v-for="child in menu.children"
      :key="child.id"
      :menu="child"
      :get-icon="getIcon"
      @item-click="$emit('itemClick')"
    />
  </el-sub-menu>
  <el-menu-item
    v-else-if="menu.path"
    :index="'/' + menu.path"
    @click="$emit('itemClick')"
  >
    <el-icon v-if="menu.icon"><component :is="getIcon(menu.icon)" /></el-icon>
    <span>{{ menu.name }}</span>
    <el-tag
      v-if="menu.menuMode"
      :type="menu.menuMode === 'data' ? 'primary' : 'success'"
      size="small"
      class="menu-mode-tag"
    >
      {{ menu.menuMode === 'data' ? t('form.menuModeData') : t('form.menuModeRender') }}
    </el-tag>
  </el-menu-item>
</template>

<style scoped>
.menu-mode-tag {
  margin-left: 6px;
  font-size: 10px;
  height: 16px;
  line-height: 14px;
  padding: 0 4px;
  border-radius: 3px;
  vertical-align: middle;
}
</style>

<script setup lang="ts">
import type { MenuTreeNode } from '@/api/types'
import { ElSubMenu, ElMenuItem, ElIcon, ElTag } from 'element-plus'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

defineProps<{
  menu: MenuTreeNode
  getIcon: (icon?: string) => any
}>()

defineEmits<{
  itemClick: []
}>()
</script>
