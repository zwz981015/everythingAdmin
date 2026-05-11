import request from '../request'
import type { Result } from '../types'

export const permissionApi = {
  /**
   * 获取当前用户的按钮权限列表
   */
  getButtons() {
    return request.get<any, Result<string[]>>('/system/permission/buttons')
  }
}
