<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="card" shadow="never">
          <template #header>
            <span class="card-title">{{ $t('profile.title') }}</span>
          </template>
          <div class="avatar-section">
            <el-avatar :size="80" :src="profileForm.avatar" />
            <el-upload
              ref="uploadRef"
              :show-file-list="false"
              :auto-upload="false"
              :before-upload="handleAvatarUpload"
              :http-request="(options: any) => uploadAvatar(options.file)"
              action="#"
              accept="image/*"
              @change="handleFileChange"
            >
              <el-button size="small" type="primary" :loading="uploading">{{ $t('profile.changeAvatar') }}</el-button>
            </el-upload>
          </div>
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="100px">
            <el-form-item :label="$t('user.username')">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
            <el-form-item :label="$t('user.nickname')" prop="nickname">
              <el-input v-model="profileForm.nickname" :placeholder="$t('user.nickname')" />
            </el-form-item>
            <el-form-item :label="$t('user.email')" prop="email">
              <el-input v-model="profileForm.email" :placeholder="$t('user.email')" />
            </el-form-item>
            <el-form-item :label="$t('user.phone')" prop="phone">
              <el-input v-model="profileForm.phone" :placeholder="$t('user.phone')" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="profileForm.gender">
                <el-radio v-for="item in genderOptions" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile">
                {{ $t('profile.saveChanges') }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="card" shadow="never">
          <template #header>
            <span class="card-title">{{ $t('profile.changePassword') }}</span>
          </template>
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
            <el-form-item :label="$t('profile.oldPassword')" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password :placeholder="$t('profile.oldPassword')" />
            </el-form-item>
            <el-form-item :label="$t('profile.newPassword')" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password :placeholder="$t('profile.newPassword')" />
              <PasswordStrength :password="passwordForm.newPassword" />
            </el-form-item>
            <el-form-item :label="$t('profile.confirmPassword')" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password :placeholder="$t('profile.confirmPassword')" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">
                {{ $t('profile.changePassword') }}
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <!-- Login Log -->
    <el-card class="card" shadow="never" style="margin-top: 20px;">
      <template #header>
        <span class="card-title">{{ $t('profile.loginLog') }}</span>
      </template>
      <el-table :data="loginLogs" v-loading="logLoading" stripe>
        <el-table-column prop="ip" label="IP" min-width="140" />
        <el-table-column prop="location" :label="$t('logLogin.loginLocation')" min-width="140">
          <template #default="{ row }">{{ row.location || '-' }}</template>
        </el-table-column>
        <el-table-column prop="device" :label="$t('logLogin.device')" min-width="120">
          <template #default="{ row }">{{ row.device || '-' }}</template>
        </el-table-column>
        <el-table-column prop="status" :label="$t('logLogin.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? $t('logLogin.success') : $t('logLogin.fail') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="loginTime" :label="$t('logLogin.loginTime')" min-width="180">
          <template #default="{ row }">{{ formatDate(row.loginTime) }}</template>
        </el-table-column>
      </el-table>
      <el-pagination
        class="pagination"
        :current-page="logPagination.pageNum"
        :page-size="logPagination.pageSize"
        :total="logPagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="(s: number) => { logPagination.pageSize = s; loadLoginLogs() }"
        @current-change="(p: number) => { logPagination.pageNum = p; loadLoginLogs() }"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadInstance } from 'element-plus'
import { authApi } from '@/api/modules/auth'
import { useUserStore } from '@/stores/user'
import PasswordStrength from '@/components/common/PasswordStrength.vue'
import request from '@/api/request'

const { t } = useI18n()
const userStore = useUserStore()
const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()
const profileLoading = ref(false)
const passwordLoading = ref(false)
const uploading = ref(false)
const logLoading = ref(false)
const loginLogs = ref<any[]>([])
const genderOptions = ref<{ label: string; value: string }[]>([])
const logPagination = reactive({ pageNum: 1, pageSize: 10, total: 0 })

const profileForm = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  avatar: '',
  gender: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入旧密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const loadUserInfo = async () => {
  const info = userStore.userInfo
  if (info) {
    profileForm.username = info.username || ''
    profileForm.nickname = info.nickname || ''
    profileForm.email = info.email || ''
    profileForm.phone = info.phone || ''
    profileForm.avatar = info.avatar || ''
    profileForm.gender = (info as any).gender || '2'
  }
}

const loadGenderOptions = async () => {
  try {
    const res = await request.get('/system/dict/items/sys_gender')
    genderOptions.value = (res.data || []).map((item: any) => ({
      label: item.label,
      value: item.value
    }))
  } catch {
    // 性别选项加载失败不影响主要功能
  }
}

const handleAvatarUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error(t('profile.imageOnly'))
    return false
  }
  if (!isLt5M) {
    ElMessage.error(t('profile.imageSizeLimit'))
    return false
  }
  return true
}

const handleFileChange = (file: any) => {
  if (handleAvatarUpload(file.raw || file)) {
    uploadAvatar(file.raw || file)
  }
}

const uploadAvatar = async (file: File) => {
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', file)
    const res = await request.post('/system/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    profileForm.avatar = res.data.url
    // 更新store中的用户信息
    if (userStore.userInfo) {
      userStore.userInfo.avatar = res.data.url
    }
    ElMessage.success(t('profile.avatarUploadSuccess'))
  } catch (error) {
    ElMessage.error(t('profile.avatarUploadFail'))
  } finally {
    uploading.value = false
  }
}

const handleUpdateProfile = async () => {
  if (!profileFormRef.value) return
  await profileFormRef.value.validate(async (valid) => {
    if (valid) {
      profileLoading.value = true
      try {
        await authApi.updateProfile({
          nickname: profileForm.nickname,
          email: profileForm.email,
          phone: profileForm.phone,
          avatar: profileForm.avatar,
          gender: profileForm.gender
        })
        ElMessage.success(t('profile.updateSuccess'))
        userStore.getUserInfo()
      } catch {
        ElMessage.error(t('profile.updateFail'))
      } finally {
        profileLoading.value = false
      }
    }
  })
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      passwordLoading.value = true
      try {
        await authApi.changePassword({
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        ElMessage.success(t('profile.passwordChangeSuccess'))
        passwordFormRef.value?.resetFields()
      } catch {
        ElMessage.error(t('profile.passwordChangeFail'))
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

const loadLoginLogs = async () => {
  logLoading.value = true
  try {
    const res = await request.get('/auth/login-log', {
      params: { pageNum: logPagination.pageNum, pageSize: logPagination.pageSize }
    })
    loginLogs.value = res.data?.records || []
    logPagination.total = res.data?.total || 0
  } catch {
    ElMessage.error(t('logLogin.loadDataFail'))
  } finally {
    logLoading.value = false
  }
}

const formatDate = (date: string) => {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric', month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit', second: '2-digit'
  })
}

onMounted(async () => {
  loadGenderOptions()
  if (!userStore.userInfo) {
    await userStore.getUserInfo()
  }
  loadUserInfo()
  loadLoginLogs()
})
</script>

<style scoped>
.profile-container {
  animation: fadeIn 0.3s ease-out;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding: 20px 0;
}

.card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
