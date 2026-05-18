import { defineConfig, presetUno, presetIcons, presetAttributify } from 'unocss'

export default defineConfig({
  presets: [
    presetUno({ dark: 'class' }),
    presetAttributify(),
    presetIcons({
      scale: 1.2,
      cdn: 'https://esm.sh/'
    })
  ],
  theme: {
    breakpoints: {
      xs: '320px',
      sm: '640px',
      md: '768px',
      lg: '1024px',
      xl: '1280px'
    },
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
    'card-base': 'bg-[var(--card-bg)] rounded-lg shadow-sm p-6',
    'card-header': 'flex items-center justify-between mb-4 pb-3 border-b border-[var(--border-light)]',
    'card-title': 'text-lg font-semibold text-[var(--text-primary)]',

    // Button styles
    'btn-primary': 'bg-primary text-white hover:bg-primary-light',
    'btn-danger': 'bg-danger text-white hover:bg-red-400',

    // Page layouts
    'page-container': 'bg-content p-6',
    'page-header': 'flex items-center justify-between mb-6',

    // Form styles
    'form-item': 'mb-4',
    'form-label': 'text-sm font-medium text-[var(--text-regular)] mb-1 block',

    // Text styles
    'text-primary': 'text-[var(--text-primary)]',
    'text-secondary': 'text-[var(--text-secondary)]',
    'text-muted': 'text-[var(--text-placeholder)]',

    // Status
    'status-dot': 'w-2 h-2 rounded-full inline-block mr-2'
  }
})
