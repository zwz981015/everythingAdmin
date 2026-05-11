import request from '../request'
import type { Role, RoleQuery, PageResult, Result } from '../types'

export const roleApi = {
  page(query: RoleQuery & { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<Role>>>('/system/role/page', { params: query })
  },

  getById(id: number) {
    return request.get<any, Result<Role>>(`/system/role/${id}`)
  },

  create(data: Role) {
    return request.post('/system/role', data)
  },

  update(data: Role) {
    return request.put('/system/role', data)
  },

  delete(id: number) {
    return request.delete(`/system/role/${id}`)
  },

  getMenuIds(id: number) {
    return request.get<any, Result<number[]>>(`/system/role/${id}/menus`)
  },

  assignMenus(id: number, menuIds: number[]) {
    return request.put(`/system/role/${id}/menus`, menuIds)
  },

  toggleStatus(id: number, status: { status: number }) {
    return request.put(`/system/role/${id}/status`, status)
  },

  batchDelete(ids: number[]) {
    return request.delete('/system/role/batch', { data: ids })
  }
}
