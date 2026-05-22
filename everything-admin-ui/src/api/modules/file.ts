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

export interface UploadResult {
  filename: string
  url: string
  originalFilename: string
  size: string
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
    return request.post<any, Result<UploadResult>>('/system/file/upload', formData)
  },

  uploadWithProgress(file: File, onProgress?: (percent: number) => void): Promise<UploadResult> {
    return new Promise((resolve, reject) => {
      const xhr = new XMLHttpRequest()
      const formData = new FormData()
      formData.append('file', file)

      if (xhr.upload) {
        xhr.upload.onprogress = (e: ProgressEvent) => {
          if (e.lengthComputable && onProgress) {
            onProgress(Math.round((e.loaded / e.total) * 100))
          }
        }
      }

      xhr.open('POST', '/api/system/file/upload')
      const token = localStorage.getItem('token')
      if (token) {
        xhr.setRequestHeader('Authorization', `Bearer ${token}`)
      }

      xhr.onload = () => {
        if (xhr.status === 200) {
          try {
            const res = JSON.parse(xhr.responseText)
            if (res.code !== 200) {
              reject(new Error(res.message || 'Upload failed'))
              return
            }
            resolve(res.data)
          } catch {
            reject(new Error('Upload failed'))
          }
        } else {
          reject(new Error('Upload failed'))
        }
      }

      xhr.onerror = () => reject(new Error('Upload failed'))
      xhr.send(formData)
    })
  },

  delete(fileId: number) {
    return request.delete(`/system/file/${fileId}`)
  },

  download(fileId: number) {
    return request.get(`/system/file/${fileId}`, { responseType: 'blob' })
  }
}
