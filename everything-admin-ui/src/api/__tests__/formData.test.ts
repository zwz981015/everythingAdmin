import { describe, it, expect, vi, beforeEach } from 'vitest'
import { formDataApi } from '../modules/formData'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('formData API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paged form data with params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await formDataApi.page({ formId: 1, pageNum: 1, pageSize: 10 })

      expect(request.get).toHaveBeenCalledWith('/system/form/data/page', {
        params: { formId: 1, pageNum: 1, pageSize: 10 }
      })
    })

    it('should work without params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await formDataApi.page()

      expect(request.get).toHaveBeenCalledWith('/system/form/data/page', { params: undefined })
    })
  })

  describe('getById', () => {
    it('should fetch form data by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { id: 1 } })

      await formDataApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/form/data/1')
    })
  })

  describe('create', () => {
    it('should POST new form data', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { formId: 1, dataJson: '{}' }
      await formDataApi.create(data)

      expect(request.post).toHaveBeenCalledWith('/system/form/data', data)
    })
  })

  describe('update', () => {
    it('should PUT form data update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, formId: 1, dataJson: '{}' }
      await formDataApi.update(data)

      expect(request.put).toHaveBeenCalledWith('/system/form/data', data)
    })
  })

  describe('delete', () => {
    it('should DELETE form data by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await formDataApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/form/data/1')
    })
  })

  describe('batchDelete', () => {
    it('should DELETE multiple form data by ids', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await formDataApi.batchDelete([1, 2, 3])

      expect(request.delete).toHaveBeenCalledWith('/system/form/data/batch', { data: [1, 2, 3] })
    })
  })

  describe('export', () => {
    it('should request xlsx blob for export', async () => {
      const mockBlob = new Blob(['xlsx-data'], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
      vi.mocked(request.get).mockResolvedValue(mockBlob)

      await formDataApi.export(1)

      expect(request.get).toHaveBeenCalledWith('/system/form/data/export', {
        params: { formId: 1 },
        responseType: 'blob'
      })
    })
  })
})
