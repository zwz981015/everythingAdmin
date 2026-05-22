import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import FilePreviewDialog from '../FilePreviewDialog.vue'
import type { SysFile } from '@/api/modules/file'

const makeFile = (overrides: Partial<SysFile> = {}): SysFile => ({
  fileId: 1,
  fileName: 'abc123.jpg',
  originalName: 'test.jpg',
  filePath: '/files/abc123.jpg',
  fileSize: 1024,
  fileType: 'jpg',
  mimeType: 'image/jpeg',
  storageType: 'local',
  createBy: 'admin',
  createTime: '2024-06-01T10:00:00',
  ...overrides
})

const elDialogStub = {
  template: '<div v-if="modelValue" class="el-dialog"><slot /><slot name="footer" /></div>',
  props: ['modelValue', 'title', 'width'],
  emits: ['update:modelValue']
}

describe('FilePreviewDialog Component', () => {
  beforeEach(() => {
    vi.restoreAllMocks()
  })

  const mountDialog = (props: { modelValue: boolean; file: SysFile; fileUrl: string }) =>
    mount(FilePreviewDialog, {
      props,
      global: {
        stubs: {
          'el-dialog': elDialogStub,
          'el-icon': { template: '<span class="el-icon"><slot /></span>' },
          Loading: { template: '<span class="icon-loading" />' },
          Close: { template: '<span class="icon-close" />' }
        }
      }
    })

  it('renders image for image file type', () => {
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'png', originalName: 'photo.png' }),
      fileUrl: '/api/system/file/stream/photo.png'
    })
    expect(wrapper.find('img').exists()).toBe(true)
  })

  it('renders video player for video file type', () => {
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'mp4', mimeType: 'video/mp4', originalName: 'video.mp4' }),
      fileUrl: '/api/system/file/stream/video.mp4'
    })
    expect(wrapper.find('video').exists()).toBe(true)
  })

  it('renders audio player for audio file type', () => {
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'mp3', mimeType: 'audio/mpeg', originalName: 'song.mp3' }),
      fileUrl: '/api/system/file/stream/song.mp3'
    })
    expect(wrapper.find('audio').exists()).toBe(true)
  })

  it('renders iframe for PDF files', () => {
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'pdf', mimeType: 'application/pdf', originalName: 'doc.pdf' }),
      fileUrl: '/api/system/file/stream/doc.pdf'
    })
    expect(wrapper.find('iframe').exists()).toBe(true)
  })

  it('shows loading state while fetching text content', async () => {
    vi.spyOn(globalThis, 'fetch').mockImplementation(() =>
      new Promise(() => {}) // never resolves
    )
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'txt', mimeType: 'text/plain', originalName: 'readme.txt' }),
      fileUrl: '/api/system/file/stream/readme.txt'
    })
    await wrapper.vm.$nextTick()
    expect(wrapper.find('.preview-loading').exists()).toBe(true)
  })

  it('renders text content after fetch completes', async () => {
    vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      text: () => Promise.resolve('Hello World')
    } as Response)
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'txt', mimeType: 'text/plain', originalName: 'readme.txt' }),
      fileUrl: '/api/system/file/stream/readme.txt'
    })
    await wrapper.vm.$nextTick()
    await new Promise(r => setTimeout(r, 10))
    await wrapper.vm.$nextTick()
    expect(wrapper.find('pre').text()).toBe('Hello World')
  })

  it('shows error state when text fetch fails', async () => {
    vi.spyOn(globalThis, 'fetch').mockRejectedValue(new Error('Network error'))
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'log', mimeType: 'text/plain', originalName: 'app.log' }),
      fileUrl: '/api/system/file/stream/app.log'
    })
    await wrapper.vm.$nextTick()
    await new Promise(r => setTimeout(r, 10))
    await wrapper.vm.$nextTick()
    expect(wrapper.find('.preview-error').exists()).toBe(true)
  })

  it('uses wider dialog for video content', () => {
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'mp4', mimeType: 'video/mp4' }),
      fileUrl: '/api/system/file/stream/v.mp4'
    })
    const dialog = wrapper.findComponent(elDialogStub)
    expect(dialog.props('width')).toBe('900px')
  })

  it('uses compact dialog for audio content', () => {
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile({ fileType: 'mp3', mimeType: 'audio/mpeg' }),
      fileUrl: '/api/system/file/stream/s.mp3'
    })
    const dialog = wrapper.findComponent(elDialogStub)
    expect(dialog.props('width')).toBe('500px')
  })

  it('emits update:modelValue on close event', async () => {
    const wrapper = mountDialog({
      modelValue: true,
      file: makeFile(),
      fileUrl: '/api/system/file/stream/test.jpg'
    })
    const dialog = wrapper.findComponent(elDialogStub)
    await dialog.vm.$emit('update:modelValue', false)
    expect(wrapper.emitted('update:modelValue')).toBeTruthy()
    expect(wrapper.emitted('update:modelValue')?.[0]).toEqual([false])
  })
})
