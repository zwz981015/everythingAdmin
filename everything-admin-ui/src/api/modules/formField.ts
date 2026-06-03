import request from '@/api/request'
import type { CreateFormFieldParams } from '@/types/form'

export const formFieldApi = {
  listByFormId(formId: number) {
    return request.get(`/system/form/field/list/${formId}`)
  },

  create(data: CreateFormFieldParams) {
    return request.post('/system/form/field', data)
  },

  createBatch(data: CreateFormFieldParams[]) {
    return request.post('/system/form/field/batch', data)
  },

  update(data: CreateFormFieldParams & { id: number }) {
    return request.put('/system/form/field', data)
  },

  delete(id: number) {
    return request.delete(`/system/form/field/${id}`)
  }
}
