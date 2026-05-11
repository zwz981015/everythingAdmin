import request from '../request'
import type { Result } from '../types'

export interface LogLogin {
  id: number
  userId: number
  username: string
  loginType: string
  ip: string
  location: string
  device: string
  status: number
  errorMsg: string
  loginTime: string
}

export interface LogLoginPageResult {
  records: LogLogin[]
  total: number
  pageNum: number
  pageSize: number
}

export const logLoginApi = {
  page(params: {
    pageNum: number
    pageSize: number
    username?: string
    status?: number
  }) {
    return request.get<any, Result<LogLoginPageResult>>('/system/log-login/page', { params })
  }
}