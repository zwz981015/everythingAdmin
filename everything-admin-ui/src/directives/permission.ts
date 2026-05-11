import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/stores/user'

/**
 * v-permission="'user:delete'"
 * 无权限时隐藏元素
 *
 * 用法：
 * <el-button v-permission="'user:delete'">删除</el-button>
 */
export const permission: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string>) {
    const { value } = binding
    if (!value) return

    const userStore = useUserStore()
    const hasPermission = userStore.buttonPermissions.includes(value)

    if (!hasPermission) {
      el.style.display = 'none'
      // 或者使用注释节点替代: el.replaceWith(document.createComment('removed'))
    }
  }
}

/**
 * v-permission:disabled="'user:delete'"
 * 无权限时禁用元素
 */
export const permissionDisabled: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding<string>) {
    const { value } = binding
    if (!value) return

    const userStore = useUserStore()
    const hasPermission = userStore.buttonPermissions.includes(value)

    if (!hasPermission) {
      (el as HTMLButtonElement).disabled = true
      el.style.cursor = 'not-allowed'
      el.style.opacity = '0.5'
    }
  }
}
