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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadInstance } from 'element-plus'
import { authApi } from '@/api/modules/auth'
import { useUserStore } from '@/stores/user'
import request from '@/api/request'

const { t } = useI18n()
const userStore = useUserStore()
const profileFormRef = ref<FormInstance>()
const passwordFormRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()
const profileLoading = ref(false)
const passwordLoading = ref(false)
const uploading = ref(false)

const profileForm = reactive({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  avatar: ''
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

const loadUserInfo = () => {
  const info = userStore.userInfo
  if (info) {
    profileForm.username = info.username || ''
    profileForm.nickname = info.nickname || ''
    profileForm.email = info.email || ''
    profileForm.phone = info.phone || ''
    profileForm.avatar = info.avatar || ''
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
    console.error(t('profile.avatarUploadFail'), error)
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
          avatar: profileForm.avatar
        })
        ElMessage.success(t('profile.updateSuccess'))
        userStore.getUserInfo()
      } catch (error) {
        console.error(t('profile.updateFail'), error)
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
      } catch (error) {
        console.error(t('profile.passwordChangeFail'), error)
      } finally {
        passwordLoading.value = false
      }
    }
  })
}

onMounted(async () => {
  // 如果store中没有用户信息，先获取
  if (!userStore.userInfo) {
    await userStore.getUserInfo()
  }
  loadUserInfo()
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
