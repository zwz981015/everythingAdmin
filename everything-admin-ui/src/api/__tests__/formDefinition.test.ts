import { describe, it, expect, vi, beforeEach } from 'vitest'
import { formDefinitionApi } from '../modules/formDefinition'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('formDefinition API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('page', () => {
    it('should fetch paged form definitions with params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await formDefinitionApi.page({ formName: '测试', formKey: 'test', status: 1 })

      expect(request.get).toHaveBeenCalledWith('/system/form/definition/page', {
        params: { formName: '测试', formKey: 'test', status: 1 }
      })
    })

    it('should work without params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [], total: 0 } })

      await formDefinitionApi.page()

      expect(request.get).toHaveBeenCalledWith('/system/form/definition/page', { params: undefined })
    })
  })

  describe('getById', () => {
    it('should fetch form definition by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { id: 1 } })

      await formDefinitionApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/form/definition/1')
    })
  })

  describe('getDetail', () => {
    it('should fetch form definition detail by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { id: 1, fields: [] } })

      await formDefinitionApi.getDetail(1)

      expect(request.get).toHaveBeenCalledWith('/system/form/definition/1/detail')
    })
  })

  describe('create', () => {
    it('should POST new form definition', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { formName: '新表单', formKey: 'new_form', status: 1 }
      await formDefinitionApi.create(data)

      expect(request.post).toHaveBeenCalledWith('/system/form/definition', data)
    })
  })

  describe('update', () => {
    it('should PUT form definition update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, formName: '更新表单' }
      await formDefinitionApi.update(data)

      expect(request.put).toHaveBeenCalledWith('/system/form/definition', data)
    })
  })

  describe('delete', () => {
    it('should DELETE form definition by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await formDefinitionApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/form/definition/1')
    })
  })

  describe('getMenuByFormId', () => {
    it('should GET menu linked to form definition', async () => {
      const mockMenu = { id: 10, name: '订单表单', formKey: 'order_form', type: 'C' }
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: mockMenu })

      const result = await formDefinitionApi.getMenuByFormId(1)

      expect(request.get).toHaveBeenCalledWith('/system/form/definition/1/menu')
      expect(result).toEqual({ code: 200, data: mockMenu })
    })

    it('should return null data when no menu linked', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: null })

      await formDefinitionApi.getMenuByFormId(999)

      expect(request.get).toHaveBeenCalledWith('/system/form/definition/999/menu')
    })
  })
})
