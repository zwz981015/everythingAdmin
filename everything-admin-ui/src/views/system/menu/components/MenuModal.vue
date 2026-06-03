<template>
  <el-dialog
    v-model="visible"
    :title="isEdit ? '编辑菜单' : '新增菜单'"
    width="600px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="上级菜单">
        <el-tree-select
          v-model="form.parentId"
          :data="menuTree"
          :props="{ label: 'name', value: 'id', children: 'children' }"
          check-strictly
          clearable
          placeholder="请选择上级菜单"
        />
      </el-form-item>
      <el-form-item label="菜单类型" prop="type">
        <el-radio-group v-model="form.type">
          <el-radio label="M">目录</el-radio>
          <el-radio label="C">菜单</el-radio>
          <el-radio label="F">按钮</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="菜单名称" prop="name">
        <el-input v-model="form.name" placeholder="请输入菜单名称" />
      </el-form-item>
      <el-form-item label="权限标识" prop="code">
        <el-input v-model="form.code" placeholder="请输入权限标识" />
      </el-form-item>
      <el-form-item v-if="form.type !== 'F'" label="路由路径" prop="path">
        <el-input v-model="form.path" placeholder="请输入路由路径" />
      </el-form-item>
      <el-form-item v-if="form.type === 'C'" label="组件路径" prop="component">
        <el-input v-model="form.component" placeholder="请输入组件路径" />
      </el-form-item>
      <el-form-item v-if="form.type === 'C'" label="关联表单">
        <el-select
          v-model="selectedFormKey"
          placeholder="请选择关联表单"
          clearable
          filterable
          @change="onFormSelect"
        >
          <el-option
            v-for="item in formOptions"
            :key="item.formKey"
            :label="item.formName"
            :value="item.formKey"
          />
        </el-select>
      </el-form-item>
      <el-form-item v-if="form.type === 'C' && selectedFormKey" label="菜单模式">
        <el-radio-group v-model="form.menuMode" @change="onMenuModeChange">
          <el-radio value="data">数据管理</el-radio>
          <el-radio value="render">表单填写</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="图标" prop="icon">
        <el-popover
          placement="bottom-start"
          :width="360"
          trigger="click"
        >
          <template #reference>
            <el-input v-model="form.icon" placeholder="点击选择图标" readonly>
              <template #prefix>
                <el-icon v-if="form.icon"><component :is="getIconComponent(form.icon)" /></el-icon>
              </template>
            </el-input>
          </template>
          <div class="icon-grid">
            <div
              v-for="icon in iconList"
              :key="icon"
              class="icon-item"
              :class="{ active: form.icon === icon }"
              @click="form.icon = icon"
            >
              <el-icon size="20"><component :is="getIconComponent(icon)" /></el-icon>
            </div>
          </div>
        </el-popover>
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
import { menuApi, formDefinitionApi } from '@/api/modules'
import type { Menu, MenuTreeNode } from '@/api/types'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

interface FormOption {
  formName: string
  formKey: string
}

// 图标列表
const iconList = Object.keys(ElementPlusIconsVue).filter(k => k !== 'default')

const getIconComponent = (iconName: string) => {
  return (ElementPlusIconsVue as any)[iconName] || ElementPlusIconsVue.Setting
}

const emit = defineEmits(['refresh'])

const visible = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const isEdit = computed(() => !!form.id)
const menuTree = ref<MenuTreeNode[]>([])
const formOptions = ref<FormOption[]>([])
const selectedFormKey = ref('')

const form = reactive<Menu>({
  parentId: 0,
  name: '',
  code: '',
  type: 'C',
  path: '',
  icon: '',
  component: '',
  formKey: '',
  menuMode: 'data',
  sort: 0,
  status: 1
})

const rules = {
  type: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }]
}

const loadMenuTree = async () => {
  try {
    const res = await menuApi.tree()
    menuTree.value = [{ id: 0, parentId: 0, name: '顶级菜单', type: 'M', children: res.data }]
  } catch (error) {
    console.error('加载菜单树失败:', error)
  }
}

const loadFormOptions = async () => {
  try {
    const res = await formDefinitionApi.page({ status: 1, pageSize: 999 })
    formOptions.value = res.data?.records ?? []
  } catch (error) {
    console.error('加载表单列表失败:', error)
  }
}

const onFormSelect = (formKey: string) => {
  if (formKey) {
    form.formKey = formKey
    form.menuMode = form.menuMode || 'data'
    applyMenuMode()
  } else {
    form.component = ''
    form.path = ''
    form.formKey = ''
    form.menuMode = 'data'
  }
}

const onMenuModeChange = () => {
  if (form.formKey) applyMenuMode()
}

const applyMenuMode = () => {
  const mode = form.menuMode || 'data'
  if (mode === 'render') {
    form.component = 'system/form/render'
    form.path = 'system/form/render/' + form.formKey
  } else {
    form.component = 'system/form/FormDataByFormKey'
    form.path = 'system/form-data/' + form.formKey
  }
}

const open = async (id?: number, parentId?: number) => {
  await Promise.all([loadMenuTree(), loadFormOptions()])
  if (id) {
    try {
      const res = await menuApi.getById(id)
      Object.assign(form, res.data)
      selectedFormKey.value = form.formKey ?? ''
    } catch (error) {
      console.error('获取菜单信息失败:', error)
    }
  } else if (parentId) {
    form.parentId = parentId
  }
  visible.value = true
}

const handleClose = () => {
  formRef.value?.resetFields()
  selectedFormKey.value = ''
  Object.assign(form, {
    parentId: 0,
    name: '',
    code: '',
    type: 'C',
    path: '',
    icon: '',
    component: '',
    formKey: '',
    menuMode: 'data',
    sort: 0,
    status: 1
  })
  visible.value = false
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      const formData = { ...form }
      try {
        if (isEdit.value) {
          await menuApi.update(formData)
          ElMessage.success('更新成功')
        } else {
          await menuApi.create(formData)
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
.icon-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
  max-height: 240px;
  overflow-y: auto;
}

.icon-item {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
}

.icon-item:hover {
  background-color: #f5f7fa;
}

.icon-item.active {
  background-color: #409eff;
  color: #fff;
}
</style>
