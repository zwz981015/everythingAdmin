import request from '@/api/request'
import type { CreateFormDefinitionParams, UpdateFormDefinitionParams } from '@/types/form'

export const formDefinitionApi = {
  page(params?: { formName?: string; formKey?: string; status?: number } & { pageNum?: number; pageSize?: number }) {
    return request.get('/system/form/definition/page', { params })
  },

  getById(id: number) {
    return request.get(`/system/form/definition/${id}`)
  },

  getDetail(id: number) {
    return request.get(`/system/form/definition/${id}/detail`)
  },

  create(data: CreateFormDefinitionParams) {
    return request.post('/system/form/definition', data)
  },

  update(data: UpdateFormDefinitionParams) {
    return request.put('/system/form/definition', data)
  },

  delete(id: number) {
    return request.delete(`/system/form/definition/${id}`)
  },

  duplicate(id: number) {
    return request.post(`/system/form/definition/${id}/duplicate`)
  },

  listTemplates() {
    return request.get('/system/form/definition/templates')
  },

  getMenuByFormId(id: number) {
    return request.get(`/system/form/definition/${id}/menu`)
  },

  getDetailByKey(formKey: string) {
    return request.get(`/system/form/definition/key/${formKey}`)
  }
}
