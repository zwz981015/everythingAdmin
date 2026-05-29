import request from '@/api/request'
import type { CreateFormDataParams, UpdateFormDataParams } from '@/types/form'

export const formDataApi = {
  page(params?: {
    formId?: number
    pageNum?: number
    pageSize?: number
    keyword?: string
    orderBy?: string
    orderDir?: 'asc' | 'desc'
  }) {
    return request.get('/system/form/data/page', { params })
  },

  getById(id: number) {
    return request.get(`/system/form/data/${id}`)
  },

  create(data: CreateFormDataParams) {
    return request.post('/system/form/data', data)
  },

  update(data: UpdateFormDataParams) {
    return request.put('/system/form/data', data)
  },

  delete(id: number) {
    return request.delete(`/system/form/data/${id}`)
  },

  batchDelete(ids: number[]) {
    return request.delete('/system/form/data/batch', { data: ids })
  },

  export(formId: number): Promise<Blob> {
    return request.get('/system/form/data/export', { params: { formId }, responseType: 'blob' })
  }
}
