<script setup lang="ts">
import { ref } from 'vue'
import api from '../../services/api'

const props = defineProps<{ selectedMessage?: string }>()
const emit = defineEmits<{ insert: [text: string] }>()
const showMenu = ref(false)
const translating = ref(false)

async function translateMessage() {
  if (!props.selectedMessage) return
  translating.value = true
  try {
    const res = await api.post('/api/ai/translate', { content: props.selectedMessage, lang: 'zh' })
    emit('insert', res.data.translation)
  } catch { /* ignore */ }
  finally { translating.value = false; showMenu.value = false }
}
</script>

<template>
  <div class="ai-toolbar">
    <button class="ai-btn" @click="showMenu = !showMenu" title="AI Tools">
      <span class="ai-icon">AI</span>
    </button>
    <Transition name="dropdown">
      <div v-if="showMenu" class="ai-menu glass-panel">
        <button class="ai-item" @click="translateMessage" :disabled="translating">
          <span>&#127758;</span>
          <span>{{ translating ? '翻译中...' : '翻译消息' }}</span>
        </button>
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.ai-toolbar { position: relative; }
.ai-btn { background: linear-gradient(135deg, rgba(0,240,255,0.15), rgba(0,100,200,0.15)); border: 1px solid rgba(0,240,255,0.3); border-radius: 6px; padding: 6px 10px; cursor: pointer; transition: all 0.2s; }
.ai-btn:hover { border-color: var(--accent-cyan); box-shadow: var(--shadow-glow); }
.ai-icon { font-size: 12px; font-weight: 800; color: var(--accent-cyan); letter-spacing: 1px; }
.ai-menu { position: absolute; bottom: 100%; left: 0; margin-bottom: 8px; min-width: 180px; padding: 6px; border-radius: 8px; z-index: 100; }
.ai-item { display: flex; align-items: center; gap: 8px; width: 100%; padding: 10px 12px; border: none; background: transparent; color: var(--text-primary); border-radius: 6px; cursor: pointer; font-size: 13px; font-family: var(--font-family); transition: background 0.15s; }
.ai-item:hover { background: var(--surface-hover); }
.dropdown-enter-active { transition: all 0.2s ease-out; }
.dropdown-leave-active { transition: all 0.15s ease-in; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(8px); }
</style>
