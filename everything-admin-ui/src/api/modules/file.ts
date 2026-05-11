import request from '../request'
import type { PageResult, Result } from '../types'

export interface SysFile {
  fileId: number
  fileName: string
  originalName: string
  filePath: string
  fileSize: number
  fileType: string
  mimeType: string
  storageType: string
  createBy: string
  createTime: string
}

export interface FileQuery {
  originalName?: string
  fileType?: string
}

export const fileApi = {
  list(query: FileQuery & { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<SysFile>>>('/system/file/list', { params: query })
  },

  getById(fileId: number) {
    return request.get<any, Result<SysFile>>(`/system/file/${fileId}`)
  },

  upload(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post<any, Result<{ filename: string; url: string; originalFilename: string; size: string }>>('/system/file/upload', formData)
  },

  delete(fileId: number) {
    return request.delete(`/system/file/${fileId}`)
  },

  download(fileId: number) {
    return request.get(`/system/file/${fileId}`, { responseType: 'blob' })
  }
}
