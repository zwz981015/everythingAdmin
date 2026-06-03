<template>
  <el-dialog
    v-model="visible"
    :title="$t('form.publishMenu')"
    width="500px"
    @close="handleClose"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item :label="$t('form.menuName')" prop="formName">
        <el-input v-model="form.formName" disabled />
      </el-form-item>
      <el-form-item :label="$t('menu.parentMenu')" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="menuTree"
          :props="{ label: 'name', value: 'id', children: 'children' }"
          check-strictly
          clearable
          :placeholder="$t('form.selectParentMenu')"
        />
      </el-form-item>
      <el-form-item :label="$t('menu.icon')" prop="icon">
        <el-popover placement="bottom-start" :width="360" trigger="click">
          <template #reference>
            <el-input v-model="form.icon" :placeholder="$t('menu.icon')" readonly>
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
      <el-form-item :label="$t('menu.sort')">
        <el-input-number v-model="form.sort" :min="0" :max="9999" />
      </el-form-item>
      <el-form-item :label="$t('form.menuMode')">
        <el-radio-group v-model="form.menuMode">
          <el-radio value="data">{{ $t('form.menuModeData') }}</el-radio>
          <el-radio value="render">{{ $t('form.menuModeRender') }}</el-radio>
        </el-radio-group>
        <div class="mode-desc">{{ form.menuMode === 'render' ? $t('form.menuModeRenderDesc') : $t('form.menuModeDataDesc') }}</div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="handleClose">{{ $t('common.cancel') }}</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">{{ $t('common.confirm') }}</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance } from 'element-plus'
import { useI18n } from 'vue-i18n'
import { menuApi } from '@/api/modules'
import type { MenuTreeNode } from '@/api/types'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const { t } = useI18n()
const emit = defineEmits(['refresh'])

const iconList = Object.keys(ElementPlusIconsVue).filter(k => k !== 'default')

const getIconComponent = (iconName: string) => {
  return (ElementPlusIconsVue as any)[iconName] || ElementPlusIconsVue.Setting
}

const visible = ref(false)
const loading = ref(false)
const formRef = ref<FormInstance>()
const menuTree = ref<MenuTreeNode[]>([])

const form = reactive({
  formKey: '',
  formName: '',
  parentId: 0,
  icon: '',
  sort: 0,
  menuMode: 'data'
})

const rules = {
  parentId: [{ required: true, message: () => t('form.selectParentMenu'), trigger: 'change' }]
}

const loadMenuTree = async () => {
  try {
    const res = await menuApi.tree()
    menuTree.value = [{ id: 0, parentId: 0, name: '顶级菜单', type: 'M', children: res.data }]
  } catch {
    // silent
  }
}

const open = async (formKey: string, formName: string) => {
  await loadMenuTree()
  form.formKey = formKey
  form.formName = formName
  form.parentId = 0
  form.icon = ''
  form.sort = 0
  form.menuMode = 'data'
  visible.value = true
}

const handleClose = () => {
  formRef.value?.resetFields()
  visible.value = false
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await menuApi.publishForm({
          parentId: form.parentId,
          formKey: form.formKey,
          formName: form.formName,
          icon: form.icon || undefined,
          sort: form.sort,
          menuMode: form.menuMode
        })
        ElMessage.success(t('form.publishMenuSuccess'))
        emit('refresh')
        handleClose()
      } catch {
        // error handled by interceptor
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

.mode-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
</style>
