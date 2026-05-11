import request from '../request'
import type { ${className}, PageResult, Result } from '../types'

export const ${camelClassName}Api = {
  page(query: { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<${className}>>>('/${moduleName}/${businessName}/page', { params: query })
  },

  getById(id: number) {
    return request.get<any, Result<${className}>>(`/${moduleName}/${businessName}/${r"${id}"}`)
  },

  create(data: ${className}) {
    return request.post('/${moduleName}/${businessName}', data)
  },

  update(data: ${className}) {
    return request.put('/${moduleName}/${businessName}', data)
  },

  delete(id: number) {
    return request.delete(`/${moduleName}/${businessName}/${r"${id}"}`)
  }
}
