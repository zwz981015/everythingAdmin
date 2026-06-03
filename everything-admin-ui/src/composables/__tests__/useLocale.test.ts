import { describe, it, expect } from 'vitest'
import { SUPPORTED_LOCALES, DEFAULT_LOCALE, LOCALE_KEY } from '../useLocale'

describe('useLocale constants', () => {
  describe('SUPPORTED_LOCALES', () => {
    it('包含 zh 和 en', () => {
      expect(SUPPORTED_LOCALES).toEqual(['zh', 'en'])
    })
  })

  describe('LOCALE_KEY', () => {
    it('为 "locale"', () => {
      expect(LOCALE_KEY).toBe('locale')
    })
  })

  describe('DEFAULT_LOCALE', () => {
    it('为 "zh"', () => {
      expect(DEFAULT_LOCALE).toBe('zh')
    })
  })
})
