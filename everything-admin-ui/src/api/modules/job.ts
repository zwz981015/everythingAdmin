import request from '../request'
import type { Job, JobQuery, JobLog, JobLogQuery, PageResult, Result } from '../types'

export const jobApi = {
  page(query: JobQuery & { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<Job>>>('/system/job/page', { params: query })
  },

  getById(jobId: number) {
    return request.get<any, Result<Job>>(`/system/job/${jobId}`)
  },

  add(data: Job) {
    return request.post('/system/job', data)
  },

  update(data: Job) {
    return request.put('/system/job', data)
  },

  delete(jobIds: number[]) {
    return request.delete(`/system/job/${jobIds.join(',')}`)
  },

  pause(jobId: number) {
    return request.put(`/system/job/pause/${jobId}`)
  },

  resume(jobId: number) {
    return request.put(`/system/job/resume/${jobId}`)
  },

  run(jobId: number) {
    return request.put(`/system/job/run/${jobId}`)
  },

  logPage(query: JobLogQuery & { pageNum?: number; pageSize?: number }) {
    return request.get<any, Result<PageResult<JobLog>>>('/system/job/log/page', { params: query })
  },

  getLogById(jobLogId: number) {
    return request.get<any, Result<JobLog>>(`/system/job/log/${jobLogId}`)
  },

  deleteLog(jobLogIds: number[]) {
    return request.delete(`/system/job/log/${jobLogIds.join(',')}`)
  },

  cleanLog() {
    return request.delete('/system/job/log/clean')
  }
}
