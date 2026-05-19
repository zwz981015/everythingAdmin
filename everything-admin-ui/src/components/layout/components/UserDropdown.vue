<template>
  <el-dropdown @command="handleCommand" trigger="click" placement="bottom-end">
    <div class="user-trigger" aria-haspopup="true" aria-expanded="false">
      <el-avatar :size="36" :src="userStore.userInfo?.avatar">
              <el-icon v-if="!userStore.userInfo?.avatar"><UserFilled /></el-icon>
            </el-avatar>
      <span class="username">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
      <el-icon class="arrow-icon"><ArrowDown /></el-icon>
    </div>
    <template #dropdown>
      <el-dropdown-menu>
        <el-dropdown-item command="profile">
          <el-icon><User /></el-icon>
          {{ $t('route.profile') }}
        </el-dropdown-item>
        <el-dropdown-item command="lang">
          <el-icon><component :is="locale === 'zh' ? 'CircleCheck' : 'SuccessFilled'" /></el-icon>
          {{ locale === 'zh' ? 'English' : '中文' }}
        </el-dropdown-item>
        <el-dropdown-item command="settings">
          <el-icon><Setting /></el-icon>
          {{ $t('common.settings') }}
        </el-dropdown-item>
        <el-dropdown-item divided command="logout">
          <el-icon><SwitchButton /></el-icon>
          {{ $t('common.logout') }}
        </el-dropdown-item>
      </el-dropdown-menu>
    </template>
  </el-dropdown>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { UserFilled, ArrowDown, User, Setting, SwitchButton } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { useLocale } from '@/composables/useLocale'

const router = useRouter()
const userStore = useUserStore()
const { t } = useI18n()
const { locale, toggleLocale } = useLocale()

const handleCommand = async (command: string) => {
  switch (command) {
    case 'logout':
      try {
        await userStore.logout()
        ElMessage.success(t('common.logoutSuccess'))
        router.push('/login')
      } catch {
        ElMessage.error(t('common.logoutFail'))
      }
      break
    case 'profile':
      router.push('/profile')
      break
    case 'lang':
      toggleLocale()
      ElMessage.success(locale.value === 'zh' ? t('common.langSwitchToZh') : t('common.langSwitchToEn'))
      break
    case 'settings':
      ElMessage.info(t('common.comingSoon'))
      break
  }
}
</script>

<style scoped>
.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-sm);
  transition: background-color 0.15s;
}

.user-trigger:hover {
  background-color: var(--content-bg);
}

.username {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

@media (max-width: 767px) {
  .username {
    display: none;
  }
}

.arrow-icon {
  font-size: 12px;
  color: var(--text-secondary);
  transition: transform 0.2s;
}

.user-trigger:hover .arrow-icon {
  transform: rotate(180deg);
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

:deep(.el-dropdown-menu__item .el-icon) {
  font-size: 16px;
}
</style>
