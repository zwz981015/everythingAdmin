import { describe, it, expect, vi, beforeEach } from 'vitest'
import { jobApi } from '../modules/job'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Job API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paginated job list', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [{ jobId: 1 }], total: 1 } })

      await jobApi.page({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/job/page', { params: { pageNum: 1, pageSize: 10 } })
    })
  })

  describe('getById', () => {
    it('should fetch job by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { jobId: 1 } })

      await jobApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/job/1')
    })
  })

  describe('add', () => {
    it('should POST new job', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { jobName: '新任务', invokeTarget: 'testTask' }
      await jobApi.add(data as any)

      expect(request.post).toHaveBeenCalledWith('/system/job', data)
    })
  })

  describe('update', () => {
    it('should PUT job update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { jobId: 1, jobName: '更新' }
      await jobApi.update(data as any)

      expect(request.put).toHaveBeenCalledWith('/system/job', data)
    })
  })

  describe('delete', () => {
    it('should DELETE jobs by ids', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await jobApi.delete([1, 2, 3])

      expect(request.delete).toHaveBeenCalledWith('/system/job/1,2,3')
    })
  })

  describe('pause', () => {
    it('should PUT pause job', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await jobApi.pause(1)

      expect(request.put).toHaveBeenCalledWith('/system/job/pause/1')
    })
  })

  describe('resume', () => {
    it('should PUT resume job', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await jobApi.resume(1)

      expect(request.put).toHaveBeenCalledWith('/system/job/resume/1')
    })
  })

  describe('run', () => {
    it('should PUT run job once', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await jobApi.run(1)

      expect(request.put).toHaveBeenCalledWith('/system/job/run/1')
    })
  })

  describe('logPage', () => {
    it('should fetch paginated job log list', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await jobApi.logPage({ pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/job/log/page', { params: { pageNum: 1, pageSize: 10 } })
    })
  })

  describe('getLogById', () => {
    it('should fetch job log by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { jobLogId: 1 } })

      await jobApi.getLogById(1)

      expect(request.get).toHaveBeenCalledWith('/system/job/log/1')
    })
  })

  describe('deleteLog', () => {
    it('should DELETE job logs', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await jobApi.deleteLog([1, 2])

      expect(request.delete).toHaveBeenCalledWith('/system/job/log/1,2')
    })
  })

  describe('cleanLog', () => {
    it('should DELETE clean all logs', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await jobApi.cleanLog()

      expect(request.delete).toHaveBeenCalledWith('/system/job/log/clean')
    })
  })
})
