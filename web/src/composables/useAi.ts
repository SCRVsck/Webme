import { ref } from 'vue'
import api from '../services/api'
import type { AiSuggestion, AiSummary, GrammarCheckResult, ToneAdjustResult, AiTone, AiTranslateResult } from '../types'

export function useAi() {
  const loading = ref(false)
  const error = ref<string | null>(null)

  async function smartReply(content: string): Promise<string[]> {
    loading.value = true
    error.value = null
    try {
      const res = await api.post('/api/ai/smart-reply', { content })
      return res.data.replies ?? res.data ?? []
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Smart reply failed'
      return []
    } finally {
      loading.value = false
    }
  }

  async function summarize(messages: string[]): Promise<string> {
    loading.value = true
    error.value = null
    try {
      const res = await api.post('/api/ai/summarize', { messages })
      return res.data.summary ?? ''
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Summarize failed'
      return ''
    } finally {
      loading.value = false
    }
  }

  async function translate(content: string, lang: string = 'zh'): Promise<string> {
    loading.value = true
    error.value = null
    try {
      const res = await api.post('/api/ai/translate', { content, lang })
      return res.data.translation ?? ''
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Translation failed'
      return ''
    } finally {
      loading.value = false
    }
  }

  async function grammarCheck(content: string): Promise<GrammarCheckResult> {
    loading.value = true
    error.value = null
    try {
      const res = await api.post('/api/ai/grammar-check', { content })
      return res.data
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Grammar check failed'
      return { corrected: content, errors: [], hasErrors: false }
    } finally {
      loading.value = false
    }
  }

  async function toneAdjust(content: string, tone: AiTone): Promise<ToneAdjustResult> {
    loading.value = true
    error.value = null
    try {
      const res = await api.post('/api/ai/tone-adjust', { content, tone })
      return res.data
    } catch (e: any) {
      error.value = e.response?.data?.message || 'Tone adjust failed'
      return { original: content, adjusted: content, tone }
    } finally {
      loading.value = false
    }
  }

  return { loading, error, smartReply, summarize, translate, grammarCheck, toneAdjust }
}
