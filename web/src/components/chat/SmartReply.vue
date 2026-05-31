<script setup lang="ts">
import { ref, watch } from 'vue'
import api from '../../services/api'

const props = defineProps<{ messageContent: string; visible: boolean }>()
const emit = defineEmits<{ select: [reply: string]; close: [] }>()
const suggestions = ref<string[]>([])
const loading = ref(false)

async function fetchSuggestions() {
  const content = props.messageContent
  if (!content || !props.visible) return
  loading.value = true
  try {
    const res = await api.post('/api/ai/smart-reply', { content })
    suggestions.value = res.data || []
  } catch { suggestions.value = [] }
  finally { loading.value = false }
}

watch(() => props.messageContent, fetchSuggestions)
watch(() => props.visible, fetchSuggestions)
</script>

<template>
  <Transition name="slide-up">
    <div v-if="props.visible && suggestions.length > 0" class="smart-reply">
      <div class="reply-header">
        <span class="ai-badge">AI</span>
        <span>智能回复</span>
        <button class="close-btn" @click="emit('close')">&times;</button>
      </div>
      <div class="reply-list">
        <button v-for="s in suggestions" :key="s" class="reply-chip" @click="emit('select', s)">{{ s }}</button>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.smart-reply { padding: 8px 12px; border-top: 1px solid var(--border-color); background: var(--bg-secondary); }
.reply-header { display: flex; align-items: center; gap: 6px; margin-bottom: 8px; font-size: 12px; color: var(--text-muted); }
.ai-badge { background: linear-gradient(135deg, #00f0ff, #0066cc); color: white; padding: 1px 6px; border-radius: 3px; font-size: 10px; font-weight: 700; }
.close-btn { margin-left: auto; background: none; border: none; color: var(--text-muted); cursor: pointer; font-size: 16px; }
.reply-list { display: flex; flex-wrap: wrap; gap: 6px; }
.reply-chip { padding: 6px 14px; border-radius: 16px; border: 1px solid var(--border-color); background: var(--bg-tertiary); color: var(--text-primary); font-size: 13px; cursor: pointer; transition: all 0.15s; font-family: var(--font-family); }
.reply-chip:hover { border-color: var(--accent-cyan); background: rgba(0,240,255,0.05); }
.slide-up-enter-active { transition: all 0.3s ease-out; }
.slide-up-leave-active { transition: all 0.2s ease-in; }
.slide-up-enter-from, .slide-up-leave-to { opacity: 0; transform: translateY(10px); }
</style>
