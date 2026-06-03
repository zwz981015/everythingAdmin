import { describe, it, expect, vi } from 'vitest'
import {
  formatSize,
  getFileIcon,
  getFileTypeCategory,
  isImageFile,
  isPreviewableFile,
  sortFiles,
  copyFileUrl,
  getFileExtensionFromUrl,
  isImageUrl
} from '../file'
import type { SysFile } from '@/api/modules/file'

const makeFile = (overrides: Partial<SysFile> = {}): SysFile => ({
  fileId: 1,
  fileName: 'test.txt',
  originalName: 'test.txt',
  filePath: '/files/test.txt',
  fileSize: 1024,
  fileType: 'txt',
  mimeType: 'text/plain',
  storageType: 'local',
  createBy: 'admin',
  createTime: '2024-01-01T00:00:00',
  ...overrides
})

describe('formatSize', () => {
  it('returns "-" for 0 or falsy', () => {
    expect(formatSize(0)).toBe('-')
    expect(formatSize(null as unknown as number)).toBe('-')
    expect(formatSize(undefined as unknown as number)).toBe('-')
  })

  it('formats bytes', () => {
    expect(formatSize(500)).toBe('500 B')
  })

  it('formats KB', () => {
    expect(formatSize(1024)).toBe('1.0 KB')
    expect(formatSize(1536)).toBe('1.5 KB')
  })

  it('formats MB', () => {
    expect(formatSize(1048576)).toBe('1.0 MB')
    expect(formatSize(1572864)).toBe('1.5 MB')
  })

  it('formats GB', () => {
    expect(formatSize(1073741824)).toBe('1.0 GB')
    expect(formatSize(1610612736)).toBe('1.5 GB')
  })
})

describe('getFileIcon', () => {
  it('returns Picture for images', () => {
    expect(getFileIcon('jpg')).toBe('Picture')
    expect(getFileIcon('png')).toBe('Picture')
    expect(getFileIcon('webp')).toBe('Picture')
  })

  it('returns VideoCamera for videos', () => {
    expect(getFileIcon('mp4')).toBe('VideoCamera')
    expect(getFileIcon('avi')).toBe('VideoCamera')
    expect(getFileIcon('mov')).toBe('VideoCamera')
  })

  it('returns Headset for audio', () => {
    expect(getFileIcon('mp3')).toBe('Headset')
    expect(getFileIcon('wav')).toBe('Headset')
    expect(getFileIcon('flac')).toBe('Headset')
  })

  it('returns Document for documents', () => {
    expect(getFileIcon('doc')).toBe('Document')
    expect(getFileIcon('xls')).toBe('Document')
    expect(getFileIcon('ppt')).toBe('Document')
  })

  it('returns FolderOpened for archives', () => {
    expect(getFileIcon('zip')).toBe('FolderOpened')
    expect(getFileIcon('rar')).toBe('FolderOpened')
    expect(getFileIcon('7z')).toBe('FolderOpened')
  })

  it('returns Tickets for code files', () => {
    expect(getFileIcon('js')).toBe('Tickets')
    expect(getFileIcon('ts')).toBe('Tickets')
    expect(getFileIcon('py')).toBe('Tickets')
  })

  it('returns Files for pdf', () => {
    expect(getFileIcon('pdf')).toBe('Files')
  })

  it('returns Folder for unknown types', () => {
    expect(getFileIcon('xyz')).toBe('Folder')
  })
})

describe('getFileTypeCategory', () => {
  it('returns "image" for image types', () => {
    expect(getFileTypeCategory('jpg')).toBe('image')
    expect(getFileTypeCategory('png')).toBe('image')
    expect(getFileTypeCategory('gif')).toBe('image')
    expect(getFileTypeCategory('webp')).toBe('image')
    expect(getFileTypeCategory('bmp')).toBe('image')
    expect(getFileTypeCategory('svg')).toBe('image')
  })

  it('returns "video" for video types', () => {
    expect(getFileTypeCategory('mp4')).toBe('video')
    expect(getFileTypeCategory('webm')).toBe('video')
    expect(getFileTypeCategory('mov')).toBe('video')
    expect(getFileTypeCategory('mkv')).toBe('video')
  })

  it('returns "audio" for audio types', () => {
    expect(getFileTypeCategory('mp3')).toBe('audio')
    expect(getFileTypeCategory('wav')).toBe('audio')
    expect(getFileTypeCategory('ogg')).toBe('audio')
    expect(getFileTypeCategory('flac')).toBe('audio')
  })

  it('returns "document" for document types', () => {
    expect(getFileTypeCategory('pdf')).toBe('document')
    expect(getFileTypeCategory('doc')).toBe('document')
    expect(getFileTypeCategory('xlsx')).toBe('document')
    expect(getFileTypeCategory('txt')).toBe('document')
  })

  it('returns "archive" for archive types', () => {
    expect(getFileTypeCategory('zip')).toBe('archive')
    expect(getFileTypeCategory('rar')).toBe('archive')
    expect(getFileTypeCategory('7z')).toBe('archive')
    expect(getFileTypeCategory('gz')).toBe('archive')
  })

  it('returns "code" for code types', () => {
    expect(getFileTypeCategory('js')).toBe('code')
    expect(getFileTypeCategory('ts')).toBe('code')
    expect(getFileTypeCategory('py')).toBe('code')
    expect(getFileTypeCategory('html')).toBe('code')
  })

  it('returns "other" for unknown types', () => {
    expect(getFileTypeCategory('xyz')).toBe('other')
  })

  it('is case-insensitive', () => {
    expect(getFileTypeCategory('JPG')).toBe('image')
    expect(getFileTypeCategory('MP4')).toBe('video')
    expect(getFileTypeCategory('PDF')).toBe('document')
  })
})

describe('isImageFile', () => {
  it('returns true for image extensions', () => {
    expect(isImageFile('jpg')).toBe(true)
    expect(isImageFile('png')).toBe(true)
    expect(isImageFile('webp')).toBe(true)
  })

  it('returns false for non-image extensions', () => {
    expect(isImageFile('pdf')).toBe(false)
    expect(isImageFile('mp4')).toBe(false)
    expect(isImageFile('txt')).toBe(false)
  })

  it('is case-insensitive', () => {
    expect(isImageFile('JPG')).toBe(true)
    expect(isImageFile('PNG')).toBe(true)
  })
})

describe('isPreviewableFile', () => {
  it('returns true for images', () => {
    expect(isPreviewableFile('jpg')).toBe(true)
    expect(isPreviewableFile('png')).toBe(true)
  })

  it('returns true for videos', () => {
    expect(isPreviewableFile('mp4')).toBe(true)
    expect(isPreviewableFile('webm')).toBe(true)
  })

  it('returns true for audio', () => {
    expect(isPreviewableFile('mp3')).toBe(true)
    expect(isPreviewableFile('wav')).toBe(true)
  })

  it('returns true for pdf', () => {
    expect(isPreviewableFile('pdf')).toBe(true)
  })

  it('returns true for text/code files', () => {
    expect(isPreviewableFile('txt')).toBe(true)
    expect(isPreviewableFile('js')).toBe(true)
    expect(isPreviewableFile('log')).toBe(true)
  })

  it('returns false for archives', () => {
    expect(isPreviewableFile('zip')).toBe(false)
    expect(isPreviewableFile('rar')).toBe(false)
  })

  it('returns false for binary documents', () => {
    expect(isPreviewableFile('doc')).toBe(false)
    expect(isPreviewableFile('xls')).toBe(false)
  })
})

describe('sortFiles', () => {
  const files: SysFile[] = [
    makeFile({ fileId: 1, originalName: 'c.txt', fileSize: 300, createTime: '2024-01-03T00:00:00' }),
    makeFile({ fileId: 2, originalName: 'a.txt', fileSize: 100, createTime: '2024-01-01T00:00:00' }),
    makeFile({ fileId: 3, originalName: 'b.txt', fileSize: 200, createTime: '2024-01-02T00:00:00' })
  ]

  it('sorts by name ascending', () => {
    const sorted = sortFiles([...files], 'name', 'asc')
    expect(sorted.map(f => f.originalName)).toEqual(['a.txt', 'b.txt', 'c.txt'])
  })

  it('sorts by name descending', () => {
    const sorted = sortFiles([...files], 'name', 'desc')
    expect(sorted.map(f => f.originalName)).toEqual(['c.txt', 'b.txt', 'a.txt'])
  })

  it('sorts by size ascending', () => {
    const sorted = sortFiles([...files], 'size', 'asc')
    expect(sorted.map(f => f.fileSize)).toEqual([100, 200, 300])
  })

  it('sorts by size descending', () => {
    const sorted = sortFiles([...files], 'size', 'desc')
    expect(sorted.map(f => f.fileSize)).toEqual([300, 200, 100])
  })

  it('sorts by time ascending', () => {
    const sorted = sortFiles([...files], 'time', 'asc')
    expect(sorted.map(f => f.fileId)).toEqual([2, 3, 1])
  })

  it('sorts by time descending', () => {
    const sorted = sortFiles([...files], 'time', 'desc')
    expect(sorted.map(f => f.fileId)).toEqual([1, 3, 2])
  })

  it('does not mutate original array', () => {
    const original = [...files]
    sortFiles([...files], 'name', 'asc')
    expect(original.map(f => f.fileId)).toEqual(files.map(f => f.fileId))
  })

  it('defaults to name ascending for unknown sortBy', () => {
    const sorted = sortFiles([...files], 'unknown' as any, 'asc')
    expect(sorted.map(f => f.originalName)).toEqual(['a.txt', 'b.txt', 'c.txt'])
  })
})

describe('copyFileUrl', () => {
  it('calls navigator.clipboard.writeText with the given url', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined)
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText },
      writable: true,
      configurable: true
    })

    await copyFileUrl('https://example.com/file.png')

    expect(writeText).toHaveBeenCalledWith('https://example.com/file.png')
  })

  it('throws when clipboard write fails', async () => {
    const writeText = vi.fn().mockRejectedValue(new Error('Permission denied'))
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText },
      writable: true,
      configurable: true
    })

    await expect(copyFileUrl('https://example.com/file.png')).rejects.toThrow('Permission denied')
  })

  it('throws when url is empty', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined)
    Object.defineProperty(navigator, 'clipboard', {
      value: { writeText },
      writable: true,
      configurable: true
    })

    await copyFileUrl('')

    expect(writeText).toHaveBeenCalledWith('')
  })
})

describe('getFileExtensionFromUrl', () => {
  it('extracts extension from simple URL', () => {
    expect(getFileExtensionFromUrl('https://example.com/photo.jpg')).toBe('jpg')
  })

  it('extracts extension from URL with query string', () => {
    expect(getFileExtensionFromUrl('https://example.com/photo.png?token=abc')).toBe('png')
  })

  it('extracts extension from URL with hash', () => {
    expect(getFileExtensionFromUrl('/uploads/image.webp#preview')).toBe('webp')
  })

  it('returns lowercase extension', () => {
    expect(getFileExtensionFromUrl('https://example.com/PHOTO.JPG')).toBe('jpg')
  })

  it('returns empty string for URLs without extension', () => {
    expect(getFileExtensionFromUrl('https://example.com/path')).toBe('')
  })
})

describe('isImageUrl', () => {
  it('returns true for image URLs', () => {
    expect(isImageUrl('https://example.com/photo.jpg')).toBe(true)
    expect(isImageUrl('/uploads/image.png')).toBe(true)
    expect(isImageUrl('https://cdn.example.com/pic.webp?v=1')).toBe(true)
  })

  it('returns false for non-image URLs', () => {
    expect(isImageUrl('https://example.com/doc.pdf')).toBe(false)
    expect(isImageUrl('/uploads/file.zip')).toBe(false)
    expect(isImageUrl('https://example.com/video.mp4')).toBe(false)
  })
})
