<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑部门' : '新增部门'"
    width="500px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
      <el-form-item label="上级部门">
        <el-input v-model="parentName" placeholder="请选择上级部门" disabled />
      </el-form-item>
      <el-form-item label="部门名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入部门名称" />
      </el-form-item>
      <el-form-item label="部门编码" prop="code">
        <el-input v-model="form.code" placeholder="请输入部门编码" />
      </el-form-item>
      <el-form-item label="负责人" prop="leaderName">
        <el-input v-model="form.leaderName" placeholder="请输入负责人" />
      </el-form-item>
      <el-form-item label="联系电话" prop="phone">
        <el-input v-model="form.phone" placeholder="请输入联系电话" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" placeholder="请输入邮箱" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" :max="9999" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :label="1">正常</el-radio>
          <el-radio :label="0">禁用</el-radio>
        </el-radio-group>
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
import type { FormInstance } from 'element-plus'
import type { Dept } from '@/api/types'
import { deptApi } from '@/api/modules'

const emit = defineEmits(['refresh'])

const visible = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const isEdit = computed(() => !!form.id)
const parentName = ref('顶级部门')

const form = reactive<Dept>({
  parentId: 0,
  name: '',
  code: '',
  leaderName: '',
  phone: '',
  email: '',
  sort: 0,
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
  code: [{ required: true, message: '请输入部门编码', trigger: 'blur' }]
}

const open = async (id?: number, parentId?: number) => {
  if (id) {
    const res = await deptApi.getById(id)
    const data = res.data
    Object.assign(form, data)
    parentName.value = data.parentId === 0 ? '顶级部门' : data.leaderName || '已选部门'
  }
  if (parentId !== undefined) {
    form.parentId = parentId
    parentName.value = parentId === 0 ? '顶级部门' : '已选部门'
  }
  visible.value = true
}

const handleClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    parentId: 0,
    name: '',
    code: '',
    leaderName: '',
    phone: '',
    email: '',
    sort: 0,
    status: 1
  })
  parentName.value = '顶级部门'
  visible.value = false
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        if (isEdit.value) {
          await deptApi.update(form)
        } else {
          await deptApi.create(form)
        }
        ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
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
