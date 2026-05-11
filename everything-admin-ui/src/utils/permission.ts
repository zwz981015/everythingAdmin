import { useUserStore } from '@/stores/user'

/**
 * 检查用户是否有指定权限
 * @param permission 权限码，如 'user:delete'
 */
export function hasPermission(permission: string): boolean {
  const userStore = useUserStore()
  return userStore.buttonPermissions.includes(permission)
}
