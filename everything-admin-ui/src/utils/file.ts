import type { SysFile } from '@/api/modules/file'

const IMAGE_TYPES = new Set(['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp', 'svg', 'ico'])
const VIDEO_TYPES = new Set(['mp4', 'webm', 'mov', 'avi', 'mkv', 'flv', 'wmv'])
const AUDIO_TYPES = new Set(['mp3', 'wav', 'ogg', 'flac', 'aac', 'm4a', 'wma'])
const DOCUMENT_TYPES = new Set(['pdf', 'doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx', 'txt', 'csv', 'rtf', 'odt'])
const ARCHIVE_TYPES = new Set(['zip', 'rar', '7z', 'gz', 'tar', 'bz2', 'xz'])
const CODE_TYPES = new Set(['js', 'ts', 'jsx', 'tsx', 'vue', 'py', 'java', 'go', 'rs', 'c', 'cpp', 'h', 'rb', 'php', 'swift', 'kt', 'scala', 'sh', 'bash', 'yaml', 'yml', 'json', 'xml', 'sql', 'html', 'css', 'scss', 'less', 'md', 'log', 'ini', 'cfg', 'toml', 'conf', 'env'])
const BINARY_DOC_TYPES = new Set(['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx'])

const IMAGE_ICON = 'Picture'
const VIDEO_ICON = 'VideoCamera'
const AUDIO_ICON = 'Headset'
const DOCUMENT_ICON = 'Document'
const ARCHIVE_ICON = 'FolderOpened'
const CODE_ICON = 'Tickets'
const PDF_ICON = 'Files'
const DEFAULT_ICON = 'Folder'

export type FileTypeCategory = 'image' | 'video' | 'audio' | 'document' | 'archive' | 'code' | 'other'

export type SortBy = 'name' | 'size' | 'time'
export type SortOrder = 'asc' | 'desc'

export function formatSize(bytes: number | null | undefined): string {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / 1024 / 1024).toFixed(1) + ' MB'
  return (bytes / 1024 / 1024 / 1024).toFixed(1) + ' GB'
}

export function getFileIcon(fileType: string): string {
  const t = fileType.toLowerCase()
  if (IMAGE_TYPES.has(t)) return IMAGE_ICON
  if (VIDEO_TYPES.has(t)) return VIDEO_ICON
  if (AUDIO_TYPES.has(t)) return AUDIO_ICON
  if (t === 'pdf') return PDF_ICON
  if (DOCUMENT_TYPES.has(t)) return DOCUMENT_ICON
  if (ARCHIVE_TYPES.has(t)) return ARCHIVE_ICON
  if (CODE_TYPES.has(t)) return CODE_ICON
  return DEFAULT_ICON
}

export function getFileTypeCategory(fileType: string): FileTypeCategory {
  const t = fileType.toLowerCase()
  if (IMAGE_TYPES.has(t)) return 'image'
  if (VIDEO_TYPES.has(t)) return 'video'
  if (AUDIO_TYPES.has(t)) return 'audio'
  if (DOCUMENT_TYPES.has(t)) return 'document'
  if (ARCHIVE_TYPES.has(t)) return 'archive'
  if (CODE_TYPES.has(t)) return 'code'
  return 'other'
}

export function isImageFile(fileType: string): boolean {
  return IMAGE_TYPES.has(fileType.toLowerCase())
}

export function getFileExtensionFromUrl(url: string): string {
  const pathname = url.split('?')[0].split('#')[0]
  const filename = pathname.split('/').pop() || ''
  const parts = filename.split('.')
  if (parts.length < 2) return ''
  return parts.pop()!.toLowerCase()
}

export function isImageUrl(url: string): boolean {
  return isImageFile(getFileExtensionFromUrl(url))
}

export function isPreviewableFile(fileType: string): boolean {
  const t = fileType.toLowerCase()
  if (BINARY_DOC_TYPES.has(t)) return false
  return IMAGE_TYPES.has(t) || VIDEO_TYPES.has(t) || AUDIO_TYPES.has(t) || DOCUMENT_TYPES.has(t) || CODE_TYPES.has(t)
}

export function sortFiles(files: readonly SysFile[], sortBy: SortBy, order: SortOrder): SysFile[] {
  const sorted = [...files]
  const multiplier = order === 'desc' ? -1 : 1

  const comparators: Record<SortBy, (a: SysFile, b: SysFile) => number> = {
    name: (a, b) => a.originalName.localeCompare(b.originalName, undefined, { numeric: true }) * multiplier,
    size: (a, b) => (a.fileSize - b.fileSize) * multiplier,
    time: (a, b) => (new Date(a.createTime).getTime() - new Date(b.createTime).getTime()) * multiplier
  }

  sorted.sort(comparators[sortBy] ?? comparators.name)
  return sorted
}

export async function copyFileUrl(fileUrl: string): Promise<void> {
  await navigator.clipboard.writeText(fileUrl)
}
