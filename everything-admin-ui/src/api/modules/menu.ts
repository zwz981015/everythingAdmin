import request from '../request'
import type { Menu, MenuTreeNode, Result } from '../types'

export const menuApi = {
  tree() {
    return request.get<any, Result<MenuTreeNode[]>>('/system/menu/tree')
  },

  userMenus() {
    return request.get<any, Result<MenuTreeNode[]>>('/system/menu/user')
  },

  getById(id: number) {
    return request.get<any, Result<Menu>>(`/system/menu/${id}`)
  },

  create(data: Menu) {
    return request.post('/system/menu', data)
  },

  update(data: Menu) {
    return request.put('/system/menu', data)
  },

  delete(id: number) {
    return request.delete(`/system/menu/${id}`)
  },

  getMenuIdsByRoleId(roleId: number) {
    return request.get<any, Result<number[]>>(`/system/menu/role/${roleId}`)
  },

  publishForm(data: { parentId: number; formKey: string; formName: string; icon?: string; sort?: number; menuMode?: string }) {
    return request.post('/system/menu/publish-form', data)
  }
}
