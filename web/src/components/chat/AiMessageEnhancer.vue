<script setup lang="ts">
import { ref, computed } from 'vue'
import type { AiTone } from '../../types'

const props = defineProps<{
  visible: boolean
  mode: 'grammar' | 'tone'
  original: string
  result: string
  tone?: AiTone
}>()

const emit = defineEmits<{ accept: [text: string]; reject: [] }>()
const accepted = ref(false)

function handleAccept() { accepted.value = true; emit('accept', props.result) }
function handleReject() { emit('reject') }

const modeLabel = computed(() => {
  if (props.mode === 'grammar') return '语法检查'
  const toneMap: Record<AiTone, string> = { formal: '正式', casual: '随意', friendly: '友好' }
  return `语气调整 — ${toneMap[props.tone || 'formal']}`
})
</script>

<template>
  <Transition name="slide-up">
    <div v-if="visible" class="enhancer-panel glass-panel">
      <div class="enhancer-header">
        <span class="ai-badge">AI</span>
        <span>{{ modeLabel }}</span>
        <button class="close-btn" @click="handleReject">&times;</button>
      </div>
      <div class="comparison">
        <div class="comparison-col">
          <span class="col-label">原文</span>
          <div class="col-text original">{{ original }}</div>
        </div>
        <div class="comparison-arrow">&#8594;</div>
        <div class="comparison-col">
          <span class="col-label">{{ mode === 'grammar' ? '修正' : '调整后' }}</span>
          <div class="col-text corrected">{{ result }}</div>
        </div>
      </div>
      <div class="enhancer-actions">
        <button class="btn-reject" @click="handleReject">取消</button>
        <button class="btn-accept" @click="handleAccept" :disabled="accepted">{{ accepted ? '已采纳' : '采纳' }}</button>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.enhancer-panel { position: fixed; bottom: 80px; left: 50%; transform: translateX(-50%); width: min(560px, calc(100vw - 40px)); padding: 16px; border-radius: 12px; z-index: 200; background: var(--bg-secondary, #0d1117); border: 1px solid var(--border-color, rgba(0,240,255,0.15)); box-shadow: 0 12px 48px rgba(0,0,0,0.6); backdrop-filter: blur(20px); }
.enhancer-header { display: flex; align-items: center; gap: 6px; margin-bottom: 12px; font-size: 13px; color: var(--text-muted, #495670); }
.ai-badge { background: linear-gradient(135deg, #00f0ff, #0066cc); color: white; padding: 1px 6px; border-radius: 3px; font-size: 10px; font-weight: 700; }
.close-btn { margin-left: auto; background: none; border: none; color: var(--text-muted, #495670); cursor: pointer; font-size: 18px; }
.comparison { display: flex; gap: 12px; align-items: stretch; margin-bottom: 12px; }
.comparison-col { flex: 1; min-width: 0; }
.col-label { display: block; font-size: 11px; color: var(--text-muted, #495670); margin-bottom: 6px; text-transform: uppercase; letter-spacing: 0.5px; }
.col-text { padding: 10px 12px; border-radius: 8px; font-size: 13px; line-height: 1.5; color: var(--text-primary, #e0e0e0); word-break: break-word; }
.original { background: rgba(255,100,100,0.06); border: 1px solid rgba(255,100,100,0.15); }
.corrected { background: rgba(0,240,255,0.06); border: 1px solid rgba(0,240,255,0.15); }
.comparison-arrow { display: flex; align-items: center; font-size: 18px; color: var(--text-muted, #495670); }
.enhancer-actions { display: flex; justify-content: flex-end; gap: 8px; }
.btn-reject, .btn-accept { padding: 7px 20px; border-radius: 6px; font-size: 13px; cursor: pointer; font-family: var(--font-family); transition: all 0.15s; }
.btn-reject { border: 1px solid var(--border-color, rgba(255,255,255,0.1)); background: transparent; color: var(--text-muted, #495670); }
.btn-reject:hover { background: rgba(255,255,255,0.04); }
.btn-accept { border: 1px solid rgba(0,240,255,0.3); background: rgba(0,240,255,0.1); color: var(--accent-cyan, #00f0ff); }
.btn-accept:hover { background: rgba(0,240,255,0.2); }
.btn-accept:disabled { opacity: 0.5; cursor: not-allowed; }
.slide-up-enter-active { transition: all 0.3s ease-out; }
.slide-up-leave-active { transition: all 0.2s ease-in; }
.slide-up-enter-from, .slide-up-leave-to { opacity: 0; transform: translateX(-50%) translateY(20px); }
</style>
