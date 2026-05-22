import { describe, it, expect, vi, beforeEach } from 'vitest'
import { fileApi } from '../modules/file'
import request from '../request'

vi.mock('../request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    delete: vi.fn()
  }
}))

describe('File API Module', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('list', () => {
    it('should fetch file list with params', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { records: [{ fileId: 1 }], total: 1 } })

      await fileApi.list({ pageNum: 1, pageSize: 10, fileType: 'image' })

      expect(request.get).toHaveBeenCalledWith('/system/file/list', {
        params: { pageNum: 1, pageSize: 10, fileType: 'image' }
      })
    })
  })

  describe('getById', () => {
    it('should fetch file by id', async () => {
      vi.mocked(request.get).mockResolvedValue({ code: 200, data: { fileId: 1 } })

      await fileApi.getById(1)

      expect(request.get).toHaveBeenCalledWith('/system/file/1')
    })
  })

  describe('upload', () => {
    it('should POST file upload', async () => {
      const mockResponse = { code: 200, data: { filename: 'abc.txt', url: '/files/abc.txt', originalFilename: 'test.txt', size: '1KB' } }
      vi.mocked(request.post).mockResolvedValue(mockResponse)

      const file = new File(['test'], 'test.txt')
      const result = await fileApi.upload(file)

      expect(request.post).toHaveBeenCalledWith('/system/file/upload', expect.any(FormData))
      expect(result).toEqual(mockResponse)
    })
  })

  describe('delete', () => {
    it('should DELETE file by id', async () => {
      vi.mocked(request.delete).mockResolvedValue({ code: 200 })

      await fileApi.delete(1)

      expect(request.delete).toHaveBeenCalledWith('/system/file/1')
    })
  })

  describe('download', () => {
    it('should GET file as blob', async () => {
      vi.mocked(request.get).mockResolvedValue(new Blob())

      await fileApi.download(1)

      expect(request.get).toHaveBeenCalledWith('/system/file/1', { responseType: 'blob' })
    })
  })

  describe('uploadWithProgress', () => {
    let mockXhr: {
      open: ReturnType<typeof vi.fn>
      send: ReturnType<typeof vi.fn>
      setRequestHeader: ReturnType<typeof vi.fn>
      upload: { onprogress: ((e: ProgressEvent) => void) | null }
      readyState: number
      status: number
      responseText: string
      onload: (() => void) | null
      onerror: (() => void) | null
    }

    function createMockXhr() {
      return {
        open: vi.fn(),
        send: vi.fn(),
        setRequestHeader: vi.fn(),
        upload: { onprogress: null as ((e: ProgressEvent) => void) | null },
        readyState: 4,
        status: 200,
        responseText: '',
        onload: null as (() => void) | null,
        onerror: null as (() => void) | null
      }
    }

    beforeEach(() => {
      mockXhr = createMockXhr()
      vi.stubGlobal('XMLHttpRequest', vi.fn(() => mockXhr))
    })

    afterEach(() => {
      vi.unstubAllGlobals()
    })

    it('opens POST to upload endpoint', () => {
      const file = new File(['test'], 'test.txt')
      const promise = fileApi.uploadWithProgress(file)

      expect(mockXhr.open).toHaveBeenCalledWith('POST', '/api/system/file/upload')
      expect(mockXhr.setRequestHeader).not.toHaveBeenCalledWith('Authorization', expect.any(String))
      mockXhr.onload?.()
      return promise.then(() => {})
    })

    it('sends FormData with file', () => {
      const file = new File(['test'], 'test.txt')
      const promise = fileApi.uploadWithProgress(file)

      const sentData = mockXhr.send.mock.calls[0][0] as FormData
      expect(sentData.get('file')).toBe(file)
      mockXhr.onload?.()
      return promise.then(() => {})
    })

    it('calls onProgress during upload', () => {
      const file = new File(['test'], 'test.txt')
      const onProgress = vi.fn()
      fileApi.uploadWithProgress(file, onProgress)

      const upload = mockXhr.upload
      expect(upload.onprogress).toBeDefined()

      upload.onprogress?.({ loaded: 50, total: 100 } as ProgressEvent)
      expect(onProgress).toHaveBeenCalledWith(50)

      upload.onprogress?.({ loaded: 100, total: 100 } as ProgressEvent)
      expect(onProgress).toHaveBeenCalledWith(100)

      mockXhr.onload?.()
    })

    it('resolves with parsed response on success', async () => {
      const file = new File(['test'], 'test.txt')
      const responseData = { code: 200, data: { filename: 'abc.txt', url: '/files/abc.txt', originalFilename: 'test.txt', size: '1KB' } }
      mockXhr.responseText = JSON.stringify(responseData)

      const promise = fileApi.uploadWithProgress(file)
      mockXhr.onload?.()

      const result = await promise
      expect(result).toEqual(responseData.data)
    })

    it('rejects on network error', async () => {
      const file = new File(['test'], 'test.txt')

      const promise = fileApi.uploadWithProgress(file)
      mockXhr.onerror?.()

      await expect(promise).rejects.toThrow('Upload failed')
    })

    it('rejects on non-200 status', async () => {
      const file = new File(['test'], 'test.txt')
      mockXhr.status = 500

      const promise = fileApi.uploadWithProgress(file)
      mockXhr.onload?.()

      await expect(promise).rejects.toThrow('Upload failed')
    })
  })
})
