import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import ExportButton from '../ExportButton.vue'

vi.mock('@/api/request', () => ({
  default: {
    post: vi.fn().mockResolvedValue(new Blob(['test'], { type: 'application/vnd.ms-excel' })),
    get: vi.fn()
  }
}))

vi.mock('element-plus', () => ({
  ElMessage: { success: vi.fn(), error: vi.fn() }
}))

describe('ExportButton Component', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  const mountComponent = (props = {}) =>
    mount(ExportButton, {
      props: {
        apiUrl: '/export/users',
        filename: '用户列表',
        ...props
      },
      global: {
        stubs: {
          'el-button': {
            template: '<button class="el-button" @click="$emit(\'click\')"><slot /></button>',
            props: ['type', 'loading']
          },
          'el-icon': { template: '<span class="el-icon"><slot /></span>' }
        }
      }
    })

  it('should render export button', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('button').exists()).toBe(true)
  })

  it('should show default label text', () => {
    const wrapper = mountComponent()
    expect(wrapper.text()).toContain('导出')
  })

  it('should show custom label', () => {
    const wrapper = mountComponent({ label: '导出用户' })
    expect(wrapper.text()).toContain('导出用户')
  })

  it('should render button element', () => {
    const wrapper = mountComponent()
    expect(wrapper.find('button').exists()).toBe(true)
  })

  it('should trigger export request on click', async () => {
    const { default: request } = await import('@/api/request')
    const wrapper = mountComponent()

    await wrapper.find('button').trigger('click')

    expect(vi.mocked(request.post)).toHaveBeenCalledWith(
      '/export/users',
      {},
      { responseType: 'blob' }
    )
  })
})
