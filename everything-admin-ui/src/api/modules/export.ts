import request from '../request'

export interface ExportOption {
  apiUrl: string
  filename: string
  label: string
  icon: string
}

export const exportApi = {
  exportUsers() {
    return request.post<any, any>('/export/users', {}, { responseType: 'blob' })
  },

  exportRoles() {
    return request.post<any, any>('/export/roles', {}, { responseType: 'blob' })
  },

  exportDepts() {
    return request.post<any, any>('/export/depts', {}, { responseType: 'blob' })
  },

  exportConfigs() {
    return request.post<any, any>('/export/configs', {}, { responseType: 'blob' })
  }
}

export const exportOptions: ExportOption[] = [
  { apiUrl: '/export/users', filename: '用户列表', label: '用户数据', icon: 'User' },
  { apiUrl: '/export/roles', filename: '角色列表', label: '角色数据', icon: 'Key' },
  { apiUrl: '/export/depts', filename: '部门列表', label: '部门数据', icon: 'OfficeBuilding' },
  { apiUrl: '/export/configs', filename: '系统配置', label: '系统配置', icon: 'Setting' }
]
