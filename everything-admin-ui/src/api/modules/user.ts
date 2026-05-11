import request from '../request'
import type { User, UserQuery, PageResult, Result, ExcelResultVO } from '../types'

export const userApi = {
  page(query: UserQuery & { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<User>>>('/system/user/page', { params: query })
  },

  getById(id: number) {
    return request.get<any, Result<User>>(`/system/user/${id}`)
  },

  create(data: User) {
    return request.post('/system/user', data)
  },

  update(data: User) {
    return request.put('/system/user', data)
  },

  delete(id: number) {
    return request.delete(`/system/user/${id}`)
  },

  assignRoles(id: number, roleIds: number[]) {
    return request.put(`/system/user/${id}/roles`, roleIds)
  },

  getRoleIds(id: number) {
    return request.get<any, Result<number[]>>(`/system/user/${id}/roles`)
  },

  resetPassword(id: number) {
    return request.put<any, Result<string>>(`/system/user/${id}/password`)
  },

  toggleStatus(id: number, status: { status: number }) {
    return request.put(`/system/user/${id}/status`, status)
  },

  batchDelete(ids: number[]) {
    return request.delete('/system/user/batch', { data: ids })
  },

  exportUsers() {
    return request.get<any, any>('/system/user/export', { responseType: 'blob' })
  },

  importUsers(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post<any, Result<ExcelResultVO>>('/system/user/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
