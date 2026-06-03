import { describe, it, expect, vi, beforeEach } from 'vitest'
import { permissionApi } from '../modules/permission'
import request from '../request'

vi.mock('../request', () => ({
  default: { get: vi.fn() }
}))

describe('Permission API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getButtons', () => {
    it('should fetch button permissions', async () => {
      const mockResponse = {
        code: 200,
        data: ['system:user:add', 'system:user:edit', 'system:user:delete']
      }
      vi.mocked(request.get).mockResolvedValue(mockResponse)

      const result = await permissionApi.getButtons()

      expect(request.get).toHaveBeenCalledWith('/system/permission/buttons')
      expect(result).toEqual(mockResponse)
    })
  })
})
