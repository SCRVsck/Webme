<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useAi } from '../../composables/useAi'
import type { AiTone } from '../../types'

const props = defineProps<{
  selectedMessage?: string
  conversationMessages?: string[]
}>()

const emit = defineEmits<{
  insert: [text: string]
  summarize: [summary: string]
  grammarCheck: [result: { corrected: string; original: string }]
  toneAdjust: [result: { adjusted: string; tone: AiTone }]
}>()

const showMenu = ref(false)
const activeAction = ref<string | null>(null)
const { loading, smartReply, summarize, translate, grammarCheck, toneAdjust } = useAi()

const tones: AiTone[] = ['formal', 'casual', 'friendly']

async function handleTranslate() {
  if (!props.selectedMessage) return
  activeAction.value = 'translate'
  const result = await translate(props.selectedMessage)
  if (result) emit('insert', result)
  closeMenu()
}

async function handleSummarize() {
  if (!props.conversationMessages?.length) return
  activeAction.value = 'summarize'
  const result = await summarize(props.conversationMessages)
  if (result) emit('summarize', result)
  closeMenu()
}

async function handleGrammarCheck() {
  if (!props.selectedMessage) return
  activeAction.value = 'grammar'
  const result = await grammarCheck(props.selectedMessage)
  if (result.hasErrors) emit('grammarCheck', { corrected: result.corrected, original: props.selectedMessage })
  closeMenu()
}

async function handleToneAdjust(tone: AiTone) {
  if (!props.selectedMessage) return
  activeAction.value = `tone-${tone}`
  const result = await toneAdjust(props.selectedMessage, tone)
  if (result.adjusted !== result.original) emit('toneAdjust', { adjusted: result.adjusted, tone })
  closeMenu()
}

function closeMenu() {
  showMenu.value = false
  activeAction.value = null
}

function handleClickOutside(e: MouseEvent) {
  const target = e.target as HTMLElement
  if (!target.closest('.ai-toolbar')) closeMenu()
}

function handleShortcut(e: KeyboardEvent) {
  if (e.ctrlKey && e.shiftKey && e.key === 'A') {
    e.preventDefault()
    showMenu.value = !showMenu.value
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  document.addEventListener('keydown', handleShortcut)
})
onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
  document.removeEventListener('keydown', handleShortcut)
})
</script>

<template>
  <div class="ai-toolbar">
    <button class="ai-btn" @click.stop="showMenu = !showMenu" title="AI Tools (Ctrl+Shift+A)">
      <span class="ai-icon">AI</span>
    </button>
    <Transition name="dropdown">
      <div v-if="showMenu" class="ai-menu glass-panel">
        <div class="ai-menu-header">
          <span class="ai-badge">AI</span>
          <span>AI 工具</span>
          <span class="shortcut-hint">Ctrl+Shift+A</span>
        </div>
        <div class="ai-menu-divider" />
        <button class="ai-item" @click="handleTranslate" :disabled="loading || !selectedMessage">
          <span class="ai-item-icon">&#127758;</span>
          <span>{{ loading && activeAction === 'translate' ? '翻译中...' : '翻译消息' }}</span>
        </button>
        <button class="ai-item" @click="handleSummarize" :disabled="loading || !conversationMessages?.length">
          <span class="ai-item-icon">&#128209;</span>
          <span>{{ loading && activeAction === 'summarize' ? '总结中...' : '总结对话' }}</span>
        </button>
        <button class="ai-item" @click="handleGrammarCheck" :disabled="loading || !selectedMessage">
          <span class="ai-item-icon">&#9989;</span>
          <span>{{ loading && activeAction === 'grammar' ? '检查中...' : '语法检查' }}</span>
        </button>
        <div class="ai-menu-divider" />
        <div class="ai-submenu">
          <span class="ai-submenu-label">语气调整</span>
          <div class="tone-options">
            <button
              v-for="t in tones" :key="t"
              class="tone-chip"
              :class="{ active: loading && activeAction === `tone-${t}` }"
              @click="handleToneAdjust(t)"
              :disabled="loading || !selectedMessage"
            >
              {{ t === 'formal' ? '正式' : t === 'casual' ? '随意' : '友好' }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.ai-toolbar { position: relative; }
.ai-btn { background: linear-gradient(135deg, rgba(0,240,255,0.15), rgba(0,100,200,0.15)); border: 1px solid rgba(0,240,255,0.3); border-radius: 6px; padding: 6px 10px; cursor: pointer; transition: all 0.2s; }
.ai-btn:hover { border-color: var(--accent-cyan); box-shadow: var(--shadow-glow, 0 0 12px rgba(0,240,255,0.3)); }
.ai-icon { font-size: 12px; font-weight: 800; color: var(--accent-cyan, #00f0ff); letter-spacing: 1px; }
.ai-menu { position: absolute; bottom: calc(100% + 8px); left: 0; min-width: 220px; padding: 8px; border-radius: 10px; z-index: 100; background: var(--bg-secondary, #0d1117); border: 1px solid var(--border-color, rgba(0,240,255,0.15)); box-shadow: 0 8px 32px rgba(0,0,0,0.5); }
.ai-menu-header { display: flex; align-items: center; gap: 6px; padding: 4px 8px; font-size: 12px; color: var(--text-muted, #495670); }
.ai-badge { background: linear-gradient(135deg, #00f0ff, #0066cc); color: white; padding: 1px 6px; border-radius: 3px; font-size: 10px; font-weight: 700; }
.shortcut-hint { margin-left: auto; font-size: 10px; opacity: 0.5; font-family: monospace; }
.ai-menu-divider { height: 1px; background: var(--border-color, rgba(255,255,255,0.06)); margin: 4px 0; }
.ai-item { display: flex; align-items: center; gap: 8px; width: 100%; padding: 10px 12px; border: none; background: transparent; color: var(--text-primary, #e0e0e0); border-radius: 6px; cursor: pointer; font-size: 13px; font-family: var(--font-family); transition: background 0.15s; }
.ai-item:hover:not(:disabled) { background: var(--surface-hover, rgba(255,255,255,0.04)); }
.ai-item:disabled { opacity: 0.4; cursor: not-allowed; }
.ai-item-icon { font-size: 14px; }
.ai-submenu { padding: 6px 8px; }
.ai-submenu-label { font-size: 11px; color: var(--text-muted, #495670); display: block; margin-bottom: 6px; }
.tone-options { display: flex; gap: 6px; }
.tone-chip { padding: 5px 12px; border-radius: 14px; border: 1px solid var(--border-color, rgba(0,240,255,0.15)); background: transparent; color: var(--text-primary, #e0e0e0); font-size: 12px; cursor: pointer; transition: all 0.15s; font-family: var(--font-family); }
.tone-chip:hover:not(:disabled) { border-color: var(--accent-cyan, #00f0ff); background: rgba(0,240,255,0.05); }
.tone-chip.active { border-color: var(--accent-cyan, #00f0ff); background: rgba(0,240,255,0.1); }
.tone-chip:disabled { opacity: 0.4; cursor: not-allowed; }
.dropdown-enter-active { transition: all 0.2s ease-out; }
.dropdown-leave-active { transition: all 0.15s ease-in; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(8px); }
</style>
