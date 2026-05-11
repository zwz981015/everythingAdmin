<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapsed ? '64px' : '220px'" class="sidebar">
      <div class="logo-container">
        <div class="logo" :class="{ 'logo-collapsed': isCollapsed }">
          <el-icon v-if="isCollapsed" :size="24"><Monitor /></el-icon>
          <span v-else>Everything Admin</span>
        </div>
        <div class="collapse-btn" @click="toggleCollapse">
          <el-icon :size="20">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
        </div>
      </div>

      <el-menu
        :default-active="activeMenu"
        :router="true"
        :collapse="isCollapsed"
        :collapse-transition="false"
        background-color="#263445"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        :unique-opened="true"
        class="sidebar-menu"
      >
        <template v-for="menu in menus" :key="menu.id">
          <el-sub-menu
            v-if="menu.children && menu.children.length > 0"
            :index="menu.path || `system-${menu.id}`"
          >
            <template #title>
              <el-icon><component :is="getMenuIcon(menu.icon)" /></el-icon>
              <span>{{ getMenuName(menu.path, menu.name) }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="child.path || `system-child-${child.id}`"
            >
              <el-icon v-if="child.icon"><component :is="getMenuIcon(child.icon)" /></el-icon>
              <span>{{ getMenuName(child.path, child.name) }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item
            v-else-if="menu.path"
            :index="menu.path"
          >
            <el-icon><component :is="getMenuIcon(menu.icon)" /></el-icon>
            <template #title>{{ getMenuName(menu.path, menu.name) }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <!-- 头部 -->
      <el-header class="header">
        <div class="header-left">
          <Breadcrumb />
        </div>
        <div class="header-right">
          <UserDropdown />
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'
import { Fold, Expand, Monitor } from '@element-plus/icons-vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import Breadcrumb from './components/Breadcrumb.vue'
import UserDropdown from './components/UserDropdown.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { t } = useI18n()

const isCollapsed = ref(false)

const activeMenu = computed(() => route.path)
const menus = computed(() => userStore.menus || [])

// 根据路径获取翻译后的菜单名称
const getMenuName = (path?: string, fallbackName?: string) => {
  if (!path) return fallbackName || ''
  // 去掉开头的 /
  const key = path.startsWith('/') ? path.slice(1) : path
  const translated = t(`route.${key}`)
  // 如果翻译结果和key相同，说明没有翻译，使用原始名称
  return translated === `route.${key}` ? (fallbackName || '') : translated
}

const getMenuIcon = (icon?: string) => {
  if (!icon) return ElementPlusIconsVue.Setting
  // 尝试直接匹配
  if ((ElementPlusIconsVue as any)[icon]) return (ElementPlusIconsVue as any)[icon]
  // 尝试小写匹配
  const key = icon.charAt(0).toUpperCase() + icon.slice(1).toLowerCase()
  if ((ElementPlusIconsVue as any)[key]) return (ElementPlusIconsVue as any)[key]
  return ElementPlusIconsVue.Setting
}

const toggleCollapse = () => {
  isCollapsed.value = !isCollapsed.value
}

onMounted(async () => {
  // 如果有 token 但没有用户信息，则获取用户信息
  if (userStore.token && !userStore.userInfo) {
    try {
      await userStore.getUserInfo()
    } catch {
      // 获取用户信息失败，token 可能无效
      userStore.token = ''
      localStorage.removeItem('token')
      router.push('/login')
      return
    }
  }
  // 如果没有菜单，则获取菜单
  if (!menus.value.length) {
    try {
      await userStore.fetchMenus()
    } catch {
      // 获取菜单失败，但不离线登录
    }
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100%;
}

/* 侧边栏 */
.sidebar {
  background-color: #263445;
  transition: width 0.3s ease;
  overflow: hidden;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 16px;
  background-color: #1a2332;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  white-space: nowrap;
  overflow: hidden;
}

.logo-collapsed {
  justify-content: center;
  font-size: 0;
}

.collapse-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  color: #bfcbd9;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.collapse-btn:hover {
  background-color: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* 菜单 */
.sidebar-menu {
  border-right: none;
  background-color: #263445;
}

.sidebar-menu:not(.el-menu--collapse) {
  width: 220px;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 50px;
  line-height: 50px;
  margin: 0;
  padding-left: 20px !important;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: #304156 !important;
}

:deep(.el-menu-item.is-active) {
  background-color: #1f2d3d !important;
  border-right: 3px solid #409EFF;
}

:deep(.el-sub-menu .el-menu-item) {
  padding-left: 48px !important;
  height: 46px;
  line-height: 46px;
}

/* 头部 */
.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

/* 主内容区 */
.main-container {
  flex-direction: column;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
  min-height: calc(100vh - 60px);
  overflow-y: auto;
}

/* 页面切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
