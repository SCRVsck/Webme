export interface AiSuggestion {
  replies: string[]
}

export interface AiSummary {
  summary: string
  messageCount: number
}

export interface GrammarError {
  original: string
  corrected: string
  explanation?: string
}

export interface GrammarCheckResult {
  corrected: string
  errors: GrammarError[]
  hasErrors: boolean
}

export type AiTone = 'formal' | 'casual' | 'friendly'

export interface ToneAdjustResult {
  original: string
  adjusted: string
  tone: AiTone
}

export interface AiTranslateResult {
  translation: string
  sourceLang: string
  targetLang: string
}

export interface AiTopicAnalysis {
  topTopics: Array<{ word: string; count: number }>
  totalMessages: number
  sentiment?: string
}

export interface AiSettingsState {
  enabled: boolean
  defaultLang: string
  defaultTone: AiTone
  showBadge: boolean
}
