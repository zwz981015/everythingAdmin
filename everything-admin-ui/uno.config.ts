import { defineConfig, presetUno, presetIcons, presetAttributify } from 'unocss'

export default defineConfig({
  presets: [
    presetUno(),
    presetAttributify(),
    presetIcons({
      scale: 1.2,
      cdn: 'https://esm.sh/'
    })
  ],
  theme: {
    colors: {
      primary: '#409eff',
      success: '#67c23a',
      warning: '#e6a23c',
      danger: '#f56c6c',
      info: '#909399',
      sidebar: '#263445',
      'sidebar-text': '#bfcbd9',
      'sidebar-active': '#1f2d3d',
      content: '#f0f2f5'
    }
  },
  shortcuts: {
    // Flex utilities
    'flex-center': 'flex justify-center items-center',
    'flex-between': 'flex justify-between items-center',
    'flex-col-center': 'flex flex-col justify-center items-center',

    // Card styles
    'card-base': 'bg-white rounded-lg shadow-sm p-6',
    'card-header': 'flex items-center justify-between mb-4 pb-3 border-b border-gray-100',
    'card-title': 'text-lg font-semibold text-gray-800',

    // Button styles
    'btn-primary': 'bg-primary text-white hover:bg-primary-light',
    'btn-danger': 'bg-danger text-white hover:bg-red-400',

    // Page layouts
    'page-container': 'bg-content p-6',
    'page-header': 'flex items-center justify-between mb-6',

    // Form styles
    'form-item': 'mb-4',
    'form-label': 'text-sm font-medium text-gray-600 mb-1 block',

    // Text styles
    'text-primary': 'text-gray-800',
    'text-secondary': 'text-gray-500',
    'text-muted': 'text-gray-400',

    // Status
    'status-dot': 'w-2 h-2 rounded-full inline-block mr-2'
  }
})
