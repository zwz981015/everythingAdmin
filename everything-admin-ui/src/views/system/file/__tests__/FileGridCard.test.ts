import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import FileGridCard from '../FileGridCard.vue'
import type { SysFile } from '@/api/modules/file'

const makeFile = (overrides: Partial<SysFile> = {}): SysFile => ({
  fileId: 1,
  fileName: 'abc123.jpg',
  originalName: 'test-photo.jpg',
  filePath: '/files/abc123.jpg',
  fileSize: 204800,
  fileType: 'jpg',
  mimeType: 'image/jpeg',
  storageType: 'local',
  createBy: 'admin',
  createTime: '2024-06-01T10:00:00',
  ...overrides
})

describe('FileGridCard Component', () => {
  const mountCard = (file: SysFile) =>
    mount(FileGridCard, {
      props: { file },
      global: {
        stubs: {
          'el-icon': { template: '<span class="el-icon"><slot /></span>' },
          'el-image': { template: '<img class="el-image" :src="src" />', props: ['src'] },
          Document: { template: '<span class="icon-doc" />' },
          VideoCamera: { template: '<span class="icon-video" />' },
          Headset: { template: '<span class="icon-audio" />' },
          Files: { template: '<span class="icon-pdf" />' },
          FolderOpened: { template: '<span class="icon-archive" />' },
          Tickets: { template: '<span class="icon-code" />' },
          Folder: { template: '<span class="icon-other" />' },
          Picture: { template: '<span class="icon-img" />' }
        }
      }
    })

  it('renders file name', () => {
    const wrapper = mountCard(makeFile())
    expect(wrapper.text()).toContain('test-photo.jpg')
  })

  it('renders formatted file size', () => {
    const wrapper = mountCard(makeFile({ fileSize: 1048576 }))
    expect(wrapper.text()).toContain('1.0 MB')
  })

  it('shows image thumbnail for image files', () => {
    const wrapper = mountCard(makeFile({ fileType: 'png', originalName: 'photo.png' }))
    expect(wrapper.find('.file-grid-thumbnail img').exists()).toBe(true)
  })

  it('shows file type icon for non-image files', () => {
    const wrapper = mountCard(makeFile({ fileType: 'pdf', originalName: 'doc.pdf' }))
    expect(wrapper.find('.file-grid-icon').exists()).toBe(true)
  })

  it('shows image placeholder for image files', () => {
    const wrapper = mountCard(makeFile({ fileType: 'webp', originalName: 'img.webp' }))
    const img = wrapper.find('.file-grid-thumbnail img')
    expect(img.exists()).toBe(true)
  })

  it('truncates long file names', () => {
    const wrapper = mountCard(makeFile({
      originalName: 'very-long-filename-that-exceeds-normal-display-width.docx'
    }))
    expect(wrapper.find('.file-grid-name').attributes('title')).toBe(
      'very-long-filename-that-exceeds-normal-display-width.docx'
    )
  })

  it('emits preview event on click', async () => {
    const file = makeFile()
    const wrapper = mountCard(file)
    await wrapper.trigger('click')
    expect(wrapper.emitted('preview')).toBeTruthy()
    expect(wrapper.emitted('preview')?.[0]).toEqual([file])
  })
})
