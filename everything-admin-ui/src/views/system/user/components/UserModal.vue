<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑用户' : '新增用户'"
    width="600px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit" />
      </el-form-item>
      <el-form-item label="昵称" prop="nickname">
        <el-input v-model="form.nickname" placeholder="请输入昵称" />
      </el-form-item>
      <el-form-item label="头像">
        <div class="avatar-upload">
          <el-avatar v-if="form.avatar" :src="form.avatar" :size="60" />
          <el-avatar v-else :size="60">{{ form.nickname?.charAt(0) || 'U' }}</el-avatar>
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
            <el-button size="small" type="primary" :loading="uploading">上传头像</el-button>
          </el-upload>
        </div>
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="性别">
        <el-select v-model="form.gender" placeholder="请选择性别">
          <el-option v-for="item in genderOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :label="1">正常</el-radio>
          <el-radio :label="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="!isEdit" label="密码" prop="password">
        <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, UploadInstance } from 'element-plus'
import { userApi } from '@/api/modules'
import request from '@/api/request'
import type { User } from '@/api/types'

const emit = defineEmits(['refresh'])

const visible = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const uploadRef = ref<UploadInstance>()
const isEdit = computed(() => !!form.id)
const currentId = ref<number>()
const genderOptions = ref<{ label: string; value: string }[]>([])

const uploading = ref(false)

const form = reactive<User & { avatar?: string }>({
  username: '',
  nickname: '',
  email: '',
  phone: '',
  gender: '',
  status: 1,
  password: '',
  avatar: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ]
}

const loadGenderOptions = async () => {
  try {
    const res = await request.get('/system/dict/items/sys_gender')
    genderOptions.value = (res.data || []).map((item: any) => ({
      label: item.label,
      value: item.value
    }))
  } catch (error) {
    console.error('获取性别选项失败:', error)
  }
}

const open = async (id?: number) => {
  await loadGenderOptions()
  if (id) {
    currentId.value = id
    try {
      const res = await userApi.getById(id)
      Object.assign(form, res.data)
      form.password = ''
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
  visible.value = true
}

const handleAvatarUpload = (file: File) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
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
    form.avatar = res.data.url
    ElMessage.success('头像上传成功')
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败')
  } finally {
    uploading.value = false
  }
}

const handleClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    username: '',
    nickname: '',
    email: '',
    phone: '',
    gender: '',
    status: 1,
    password: '',
    avatar: ''
  })
  visible.value = false
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value) {
          await userApi.update(form)
          ElMessage.success('更新成功')
        } else {
          await userApi.create(form)
          ElMessage.success('创建成功')
        }
        emit('refresh')
        handleClose()
      } catch (error) {
        console.error('保存失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

defineExpose({ open })
</script>

<style scoped>
.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}
</style>
