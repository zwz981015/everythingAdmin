import request from '../request'
import type { Result } from '../types'

export interface LogOperation {
  id: number
  userId: number
  username: string
  operation: string
  method: string
  requestUrl: string
  requestMethod: string
  requestParams: string
  responseData: string
  ip: string
  location: string
  status: number
  errorMsg: string
  operationTime: string
}

export interface LogOperationPageResult {
  records: LogOperation[]
  total: number
  pageNum: number
  pageSize: number
}

export const logOperationApi = {
  page(params: {
    pageNum: number
    pageSize: number
    username?: string
    operation?: string
    status?: number
  }) {
    return request.get<any, Result<LogOperationPageResult>>('/system/log-operation/page', { params })
  }
}
