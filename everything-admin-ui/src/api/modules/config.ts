import request from '@/api/request'

export const configApi = {
  list(params?: { name?: string; configKey?: string; type?: string }) {
    return request.get('/system/config/list', { params })
  },

  getById(id: number) {
    return request.get(`/system/config/${id}`)
  },

  getByKey(configKey: string) {
    return request.get(`/system/config/key/${configKey}`)
  },

  getAll() {
    return request.get('/system/config/all')
  },

  create(data: any) {
    return request.post('/system/config', data)
  },

  update(data: any) {
    return request.put('/system/config', data)
  },

  updateValue(configKey: string, configValue: string) {
    return request.put(`/system/config/value/${configKey}`, { configValue })
  },

  delete(id: number) {
    return request.delete(`/system/config/${id}`)
  }
}
