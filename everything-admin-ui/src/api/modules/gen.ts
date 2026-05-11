import request from '../request'
import type { GenTable, GenTableQuery, PageResult, Result } from '../types'

export const genApi = {
  page(query: GenTableQuery & { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<GenTable>>>('/system/gen/page', { params: query })
  },

  getById(tableId: number) {
    return request.get<any, Result<GenTable>>(`/system/gen/${tableId}`)
  },

  listDbTables(query: { tableName?: string; tableComment?: string }) {
    return request.get<any, Result<GenTable[]>>('/system/gen/db/list', { params: query })
  },

  getDbTable(tableName: string) {
    return request.get<any, Result<GenTable>>(`/system/gen/db/${tableName}`)
  },

  importTables(tableList: GenTable[]) {
    return request.post('/system/gen/import', tableList)
  },

  update(data: GenTable) {
    return request.put('/system/gen', data)
  },

  delete(tableIds: number[]) {
    return request.delete(`/system/gen/${tableIds.join(',')}`)
  },

  previewCode(tableId: number) {
    return request.get<any, Result<Record<string, string>>>(`/system/gen/preview/${tableId}`)
  },

  downloadCode(tableNames: string) {
    return request.get<any, Blob>(`/system/gen/download/${tableNames}`, { responseType: 'blob' })
  },

  synchDb(tableName: string) {
    return request.get<any, Result<string>>(`/system/gen/synchDb/${tableName}`)
  }
}
