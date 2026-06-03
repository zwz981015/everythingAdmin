import { describe, it, expect, vi, beforeEach } from 'vitest'
import { configApi } from '../modules/config'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Config API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('list', () => {
    it('should fetch config list with params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: [] })

      await configApi.list({ name: '测试', configKey: 'test.key' })

      expect(request.get).toHaveBeenCalledWith('/system/config/list', {
        params: { name: '测试', configKey: 'test.key' }
      })
    })

    it('should work without params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: [] })

      await configApi.list()

      expect(request.get).toHaveBeenCalledWith('/system/config/list', { params: undefined })
    })
  })

  describe('getById', () => {
    it('should fetch config by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { id: 1 } })

      await configApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/config/1')
    })
  })

  describe('getByKey', () => {
    it('should fetch config by key', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { configKey: 'site.name' } })

      await configApi.getByKey('site.name')

      expect(request.get).toHaveBeenCalledWith('/system/config/key/site.name')
    })
  })

  describe('getAll', () => {
    it('should fetch all configs', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: [] })

      await configApi.getAll()

      expect(request.get).toHaveBeenCalledWith('/system/config/all')
    })
  })

  describe('create', () => {
    it('should POST new config', async () => {
      vi.mocked(request.post).mockResolvedValue({ code: 200 })

      const data = { configKey: 'test', configValue: 'value' }
      await configApi.create(data)

      expect(request.post).toHaveBeenCalledWith('/system/config', data)
    })
  })

  describe('update', () => {
    it('should PUT config update', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      const data = { id: 1, configValue: 'new-value' }
      await configApi.update(data)

      expect(request.put).toHaveBeenCalledWith('/system/config', data)
    })
  })

  describe('updateValue', () => {
    it('should PUT config value update by key', async () => {
      vi.mocked(request.put).mockResolvedValue({ code: 200 })

      await configApi.updateValue('site.name', '新站名')

      expect(request.put).toHaveBeenCalledWith('/system/config/value/site.name', {
        configValue: '新站名'
      })
    })
  })

  describe('delete', () => {
    it('should DELETE config by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await configApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/config/1')
    })
  })
})
