import { describe, it, expect, vi, beforeEach } from 'vitest'
import { exportApi, exportOptions } from '../modules/export'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Export API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('exportUsers', () => {
    it('should POST export users as blob', async () => {
      const mockBlob = new Blob(['user'], { type: 'application/vnd.ms-excel' })
      vi.mocked(request.post).mockResolvedValue({ data: mockBlob })

      const result = await exportApi.exportUsers()

      expect(request.post).toHaveBeenCalledWith('/export/users', {}, { responseType: 'blob' })
      expect(result).toEqual({ data: mockBlob })
    })
  })

  describe('exportRoles', () => {
    it('should POST export roles as blob', async () => {
      const mockBlob = new Blob(['roles'], { type: 'application/vnd.ms-excel' })
      vi.mocked(request.post).mockResolvedValue({ data: mockBlob })

      const result = await exportApi.exportRoles()

      expect(request.post).toHaveBeenCalledWith('/export/roles', {}, { responseType: 'blob' })
      expect(result).toEqual({ data: mockBlob })
    })
  })

  describe('exportDepts', () => {
    it('should POST export depts as blob', async () => {
      const mockBlob = new Blob(['depts'], { type: 'application/vnd.ms-excel' })
      vi.mocked(request.post).mockResolvedValue({ data: mockBlob })

      const result = await exportApi.exportDepts()

      expect(request.post).toHaveBeenCalledWith('/export/depts', {}, { responseType: 'blob' })
      expect(result).toEqual({ data: mockBlob })
    })
  })

  describe('exportConfigs', () => {
    it('should POST export configs as blob', async () => {
      const mockBlob = new Blob(['configs'], { type: 'application/vnd.ms-excel' })
      vi.mocked(request.post).mockResolvedValue({ data: mockBlob })

      const result = await exportApi.exportConfigs()

      expect(request.post).toHaveBeenCalledWith('/export/configs', {}, { responseType: 'blob' })
      expect(result).toEqual({ data: mockBlob })
    })
  })

  describe('exportOptions', () => {
    it('should have 4 export options', () => {
      expect(exportOptions).toHaveLength(4)
    })

    it('should contain user export option', () => {
      const userOption = exportOptions.find(o => o.label === '用户数据')
      expect(userOption).toBeDefined()
      expect(userOption?.apiUrl).toBe('/export/users')
      expect(userOption?.icon).toBe('User')
    })

    it('should contain role export option', () => {
      const roleOption = exportOptions.find(o => o.label === '角色数据')
      expect(roleOption).toBeDefined()
      expect(roleOption?.apiUrl).toBe('/export/roles')
    })

    it('should contain dept export option', () => {
      const deptOption = exportOptions.find(o => o.label === '部门数据')
      expect(deptOption).toBeDefined()
      expect(deptOption?.apiUrl).toBe('/export/depts')
    })

    it('should contain config export option', () => {
      const configOption = exportOptions.find(o => o.label === '系统配置')
      expect(configOption).toBeDefined()
      expect(configOption?.apiUrl).toBe('/export/configs')
    })
  })
})
