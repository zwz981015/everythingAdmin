<template>
  <el-dialog v-model="visible" :title="`分配权限 - ${roleName}`" width="400px" @close="handleClose">
    <el-tree
      ref="treeRef"
      :data="menuTree"
      :props="{ label: 'name', children: 'children' }"
      node-key="id"
      :default-expand-all="true"
      show-checkbox
      check-strictly
    />
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="loading" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { ElTree } from 'element-plus'
import { menuApi, roleApi } from '@/api/modules'
import type { MenuTreeNode } from '@/api/types'

const visible = ref(false)
const loading = ref(false)
const treeRef = ref<InstanceType<typeof ElTree>>()
const currentRoleId = ref<number>()
const roleName = ref('')
const menuTree = ref<MenuTreeNode[]>([])

const open = async (roleId: number, name: string) => {
  currentRoleId.value = roleId
  roleName.value = name
  try {
    const res = await menuApi.tree()
    menuTree.value = res.data
    const menuIds = await roleApi.getMenuIds(roleId)
    treeRef.value?.setCheckedKeys(menuIds.data || [])
  } catch (error) {
    console.error('加载菜单失败:', error)
  }
  visible.value = true
}

const handleClose = () => {
  treeRef.value?.setCheckedKeys([])
  visible.value = false
}

const handleSubmit = async () => {
  loading.value = true
  try {
    const checkedKeys = treeRef.value?.getCheckedKeys() || []
    await roleApi.assignMenus(currentRoleId.value!, checkedKeys as number[])
    ElMessage.success('权限分配成功')
    handleClose()
  } catch (error) {
    console.error('权限分配失败:', error)
  } finally {
    loading.value = false
  }
}

defineExpose({ open })
</script>
