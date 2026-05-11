import request from '../request'
import type { Dept, PageResult, Result, ExcelResultVO } from '../types'

export const deptApi = {
  tree() {
    return request.get<any, Result<Dept[]>>('/system/dept/tree')
  },

  page(query: { pageNum?: number; pageSize?: number; name?: string; status?: number }) {
    return request.get<any, Result<PageResult<Dept>>>('/system/dept/page', { params: query })
  },

  getById(id: number) {
    return request.get<any, Result<Dept>>(`/system/dept/${id}`)
  },

  create(data: Dept) {
    return request.post('/system/dept', data)
  },

  update(data: Dept) {
    return request.put('/system/dept', data)
  },

  delete(id: number) {
    return request.delete(`/system/dept/${id}`)
  },

  exportDepts() {
    return request.get<any, any>('/system/dept/export', { responseType: 'blob' })
  },

  importDepts(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post<any, Result<ExcelResultVO>>('/system/dept/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
