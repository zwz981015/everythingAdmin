<template>
  <el-container class="layout-container">
    <!-- Overlay for mobile/tablet sidebar -->
    <Transition name="overlay-fade">
      <div
        v-if="showOverlay"
        class="sidebar-overlay"
        @click="closeMobileSidebar"
      ></div>
    </Transition>

    <!-- 侧边栏 -->
    <el-aside
      :width="sidebarWidth"
      class="sidebar"
      :class="{
        'sidebar-fixed': isMobile || isTablet,
        'sidebar-fixed-open': (isMobile || isTablet) && sidebarOpen
      }"
    >
      <div class="logo-container">
        <h1 class="logo" :class="{ 'logo-collapsed': sidebarCollapsed && !isMobile && !isTablet }">
          <el-icon v-if="sidebarCollapsed && !isMobile && !isTablet" :size="24"><Monitor /></el-icon>
          <span v-else>Everything Admin</span>
        </h1>
        <button class="collapse-btn" aria-label="折叠展开侧边栏" @click="toggleSidebar">
          <el-icon :size="20">
            <Fold v-if="!sidebarCollapsed && !isMobile && !isTablet" />
            <Expand v-else />
          </el-icon>
        </button>
      </div>

      <el-menu
        aria-label="主导航"
        :default-active="activeMenu"
        :router="true"
        :collapse="sidebarCollapsed && !isMobile && !isTablet"
        :collapse-transition="false"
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
              @click="onMenuItemClick"
            >
              <el-icon v-if="child.icon"><component :is="getMenuIcon(child.icon)" /></el-icon>
              <span>{{ getMenuName(child.path, child.name) }}</span>
            </el-menu-item>
          </el-sub-menu>
          <el-menu-item
            v-else-if="menu.path"
            :index="menu.path"
            @click="onMenuItemClick"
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
          <el-button
            v-if="isMobile || isTablet"
            class="mobile-menu-btn"
            link
            @click="toggleMobileSidebar"
            :aria-label="sidebarOpen ? '关闭侧边栏' : '打开侧边栏'"
          >
            <el-icon :size="20"><Operation /></el-icon>
          </el-button>
          <Breadcrumb />
        </div>
        <div class="header-right">
          <el-tooltip :content="isDark ? '切换亮色模式' : '切换暗色模式'" placement="bottom">
            <el-button class="theme-toggle" link :aria-label="isDark ? '切换亮色模式' : '切换暗色模式'" @click="toggleTheme">
              <el-icon :size="18">
                <Sunny v-if="isDark" />
                <Moon v-else />
              </el-icon>
            </el-button>
          </el-tooltip>
          <NotificationBell />
          <UserDropdown />
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main id="main-content" class="main-content" tabindex="-1">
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
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useI18n } from 'vue-i18n'
import { Fold, Expand, Monitor, Sunny, Moon, Operation } from '@element-plus/icons-vue'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import Breadcrumb from './components/Breadcrumb.vue'
import UserDropdown from './components/UserDropdown.vue'
import NotificationBell from '@/components/NotificationBell.vue'
import { useTheme } from '@/composables/useTheme'
import { useResponsive } from '@/composables/useResponsive'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const { t } = useI18n()
const { isDark, toggleTheme } = useTheme()
const { isMobile, isTablet } = useResponsive()

const sidebarCollapsed = ref(false)
const sidebarOpen = ref(false)

const showOverlay = computed(() => (isMobile.value || isTablet.value) && sidebarOpen.value)

const sidebarWidth = computed(() => {
  if (isMobile.value || isTablet.value) return sidebarOpen.value ? '220px' : '0px'
  return sidebarCollapsed.value ? '64px' : '220px'
})

const activeMenu = computed(() => route.path)
const menus = computed(() => userStore.menus || [])

const getMenuName = (path?: string, fallbackName?: string) => {
  if (!path) return fallbackName || ''
  const key = path.startsWith('/') ? path.slice(1) : path
  const translated = t(`route.${key}`)
  return translated === `route.${key}` ? (fallbackName || '') : translated
}

const getMenuIcon = (icon?: string) => {
  if (!icon) return ElementPlusIconsVue.Setting
  if ((ElementPlusIconsVue as any)[icon]) return (ElementPlusIconsVue as any)[icon]
  const key = icon.charAt(0).toUpperCase() + icon.slice(1).toLowerCase()
  if ((ElementPlusIconsVue as any)[key]) return (ElementPlusIconsVue as any)[key]
  return ElementPlusIconsVue.Setting
}

const toggleSidebar = () => {
  if (isMobile.value || isTablet.value) {
    sidebarOpen.value = !sidebarOpen.value
  } else {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }
}

const toggleMobileSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value
}

const closeMobileSidebar = () => {
  sidebarOpen.value = false
}

const onMenuItemClick = () => {
  if (isMobile.value || isTablet.value) {
    sidebarOpen.value = false
  }
}

onMounted(async () => {
  if (isTablet.value) {
    sidebarCollapsed.value = true
  }
  if (userStore.token && !userStore.userInfo) {
    try {
      await userStore.getUserInfo()
    } catch {
      userStore.token = ''
      localStorage.removeItem('token')
      router.push('/login')
      return
    }
  }
  if (!menus.value.length) {
    try {
      await userStore.fetchMenus()
    } catch { /* silent */ }
  }
})
</script>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100%;
}

.sidebar {
  background-color: var(--sidebar-bg);
  transition: width 0.3s ease;
  overflow: hidden;
}

.sidebar-fixed {
  position: fixed;
  top: 0;
  left: 0;
  bottom: 0;
  z-index: var(--z-index-modal);
  width: 0;
  transition: width 0.3s ease;
}

.sidebar-fixed.sidebar-fixed-open {
  width: 220px;
}

.sidebar-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: var(--z-index-modal-backdrop);
}

.overlay-fade-enter-active,
.overlay-fade-leave-active {
  transition: opacity 0.3s ease;
}

.overlay-fade-enter-from,
.overlay-fade-leave-to {
  opacity: 0;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 16px;
  background-color: rgba(0, 0, 0, 0.15);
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
  margin: 0;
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
  color: var(--sidebar-text);
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.collapse-btn:hover {
  background-color: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.sidebar-menu {
  border-right: none;
  background-color: var(--sidebar-bg);
  height: calc(100% - 60px);
  overflow-y: auto;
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
  background-color: var(--sidebar-bg) !important;
  color: var(--sidebar-text) !important;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: var(--sidebar-hover-bg) !important;
}

:deep(.el-menu-item.is-active) {
  background-color: var(--sidebar-active-bg) !important;
  border-right: 3px solid var(--color-primary);
  color: #409EFF !important;
}

:deep(.el-sub-menu .el-menu-item) {
  padding-left: 48px !important;
  height: 46px;
  line-height: 46px;
}

:deep(.el-sub-menu .el-menu) {
  background-color: var(--sidebar-bg) !important;
}

.header {
  background-color: var(--header-bg);
  box-shadow: var(--header-shadow);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: var(--header-height);
  transition: background-color 0.3s;
}

.header-left {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.mobile-menu-btn {
  padding: 4px;
  color: var(--text-regular);
  min-width: 44px;
  min-height: 44px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.theme-toggle {
  padding: 4px;
  color: var(--text-regular);
}

.theme-toggle:hover {
  color: var(--color-primary);
}

.main-container {
  flex-direction: column;
}

.main-content {
  background-color: var(--content-bg);
  padding: 20px;
  min-height: calc(100vh - var(--header-height));
  overflow-y: auto;
  transition: background-color 0.3s;
}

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

@media (max-width: 767px) {
  .header {
    padding: 0 12px;
  }

  .header-right {
    gap: 4px;
  }

  .main-content {
    padding: 12px;
  }
}

@media (min-width: 768px) and (max-width: 1023px) {
  .header {
    padding: 0 16px;
  }

  .main-content {
    padding: 16px;
  }
}
</style>
