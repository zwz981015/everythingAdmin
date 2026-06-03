import { describe, it, expect, vi, beforeEach } from 'vitest'
import { formFieldApi } from '../modules/formField'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('formField API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('listByFormId', () => {
    it('should fetch fields by form id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: [] })

      await formFieldApi.listByFormId(1)

      expect(request.get).toHaveBeenCalledWith('/system/form/field/list/1')
    })
  })

  describe('create', () => {
    it('should POST new form field', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { formId: 1, fieldName: 'username', fieldType: 'input' as const, fieldLabel: '用户名', sortOrder: 0 }
      await formFieldApi.create(data)

      expect(request.post).toHaveBeenCalledWith('/system/form/field', data)
    })
  })

  describe('createBatch', () => {
    it('should POST batch form fields', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const fields = [
        { formId: 1, fieldName: 'name', fieldType: 'input' as const, fieldLabel: '姓名', sortOrder: 0 },
        { formId: 1, fieldName: 'age', fieldType: 'number' as const, fieldLabel: '年龄', sortOrder: 1 }
      ]
      await formFieldApi.createBatch(fields)

      expect(request.post).toHaveBeenCalledWith('/system/form/field/batch', fields)
    })
  })

  describe('update', () => {
    it('should PUT form field update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, formId: 1, fieldName: 'updated_field', fieldType: 'input' as const, fieldLabel: '更新字段', sortOrder: 0 }
      await formFieldApi.update(data)

      expect(request.put).toHaveBeenCalledWith('/system/form/field', data)
    })
  })

  describe('delete', () => {
    it('should DELETE form field by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await formFieldApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/form/field/1')
    })
  })
})
