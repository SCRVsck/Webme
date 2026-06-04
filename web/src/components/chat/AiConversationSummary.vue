<script setup lang="ts">
import { ref, watch } from 'vue'
import { useAi } from '../../composables/useAi'

const props = defineProps<{ visible: boolean; messages: string[] }>()
const emit = defineEmits<{ close: [] }>()

const summary = ref('')
const { loading, error, summarize } = useAi()
const copied = ref(false)

async function fetchSummary() {
  if (!props.visible || !props.messages.length) return
  summary.value = ''
  const result = await summarize(props.messages)
  summary.value = result
}

async function copyToClipboard() {
  if (!summary.value) return
  try {
    await navigator.clipboard.writeText(summary.value)
    copied.value = true
    setTimeout(() => { copied.value = false }, 2000)
  } catch { /* fallback */ }
}

watch(() => props.visible, (v) => { if (v) fetchSummary() })
</script>

<template>
  <Transition name="slide-up">
    <div v-if="visible" class="summary-panel glass-panel">
      <div class="summary-header">
        <span class="ai-badge">AI</span>
        <span>对话总结</span>
        <button class="close-btn" @click="emit('close')">&times;</button>
      </div>
      <div v-if="loading" class="summary-body">
        <div class="skeleton-line w100" />
        <div class="skeleton-line w80" />
        <div class="skeleton-line w60" />
      </div>
      <div v-else-if="summary" class="summary-body">
        <p class="summary-text">{{ summary }}</p>
        <div class="summary-footer">
          <span class="msg-count">{{ messages.length }} 条消息</span>
          <button class="copy-btn" @click="copyToClipboard">{{ copied ? '已复制' : '复制' }}</button>
        </div>
      </div>
      <div v-else-if="error" class="summary-body">
        <p class="error-text">{{ error }}</p>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.summary-panel { position: fixed; bottom: 80px; right: 20px; width: 360px; max-height: 400px; padding: 16px; border-radius: 12px; z-index: 200; background: var(--bg-secondary, #0d1117); border: 1px solid var(--border-color, rgba(0,240,255,0.15)); box-shadow: 0 12px 48px rgba(0,0,0,0.6); backdrop-filter: blur(20px); }
.summary-header { display: flex; align-items: center; gap: 6px; margin-bottom: 12px; font-size: 13px; color: var(--text-muted, #495670); }
.ai-badge { background: linear-gradient(135deg, #00f0ff, #0066cc); color: white; padding: 1px 6px; border-radius: 3px; font-size: 10px; font-weight: 700; }
.close-btn { margin-left: auto; background: none; border: none; color: var(--text-muted, #495670); cursor: pointer; font-size: 18px; }
.summary-body { font-size: 14px; line-height: 1.6; color: var(--text-primary, #e0e0e0); }
.summary-text { margin: 0 0 12px; white-space: pre-wrap; }
.summary-footer { display: flex; align-items: center; justify-content: space-between; padding-top: 8px; border-top: 1px solid var(--border-color, rgba(255,255,255,0.06)); }
.msg-count { font-size: 11px; color: var(--text-muted, #495670); }
.copy-btn { padding: 4px 12px; border-radius: 6px; border: 1px solid var(--border-color, rgba(0,240,255,0.15)); background: transparent; color: var(--accent-cyan, #00f0ff); font-size: 12px; cursor: pointer; font-family: var(--font-family); transition: all 0.15s; }
.copy-btn:hover { background: rgba(0,240,255,0.05); }
.skeleton-line { height: 14px; border-radius: 4px; margin-bottom: 8px; background: rgba(255,255,255,0.04); position: relative; overflow: hidden; }
.skeleton-line::after { content: ''; position: absolute; inset: 0; background: linear-gradient(90deg, transparent, rgba(255,255,255,0.06), transparent); animation: shimmer 1.5s infinite; }
.w100 { width: 100%; } .w80 { width: 80%; } .w60 { width: 60%; }
@keyframes shimmer { 0% { transform: translateX(-100%); } 100% { transform: translateX(100%); } }
.error-text { color: #ff6b6b; font-size: 13px; }
.slide-up-enter-active { transition: all 0.3s ease-out; }
.slide-up-leave-active { transition: all 0.2s ease-in; }
.slide-up-enter-from, .slide-up-leave-to { opacity: 0; transform: translateY(20px); }
</style>
