<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useAi } from '../../composables/useAi'

const props = defineProps<{ messageContent: string; visible: boolean }>()
const emit = defineEmits<{ select: [reply: string]; close: [] }>()

const suggestions = ref<string[]>([])
const { loading, error, smartReply } = useAi()
const revealedCount = ref(0)

async function fetchSuggestions() {
  const content = props.messageContent
  if (!content || !props.visible) return
  revealedCount.value = 0
  const result = await smartReply(content)
  suggestions.value = result
  revealSuggestions()
}

function revealSuggestions() {
  revealedCount.value = 0
  const interval = setInterval(() => {
    revealedCount.value++
    if (revealedCount.value >= suggestions.value.length) clearInterval(interval)
  }, 120)
}

async function handleRefresh() { await fetchSuggestions() }

watch(() => props.messageContent, fetchSuggestions)
watch(() => props.visible, (v) => { if (v) fetchSuggestions() })
onMounted(() => { if (props.visible) fetchSuggestions() })
</script>

<template>
  <Transition name="slide-up">
    <div v-if="props.visible" class="smart-reply">
      <div class="reply-header">
        <span class="ai-badge">AI</span>
        <span>智能回复</span>
        <button class="refresh-btn" @click="handleRefresh" :disabled="loading" title="刷新建议">
          <span :class="{ spinning: loading }">&#8635;</span>
        </button>
        <button class="close-btn" @click="emit('close')">&times;</button>
      </div>
      <div v-if="loading && suggestions.length === 0" class="reply-list">
        <div v-for="i in 3" :key="i" class="skeleton-chip" />
      </div>
      <div v-else-if="suggestions.length > 0" class="reply-list">
        <button
          v-for="(s, idx) in suggestions" :key="s + idx"
          class="reply-chip" :class="{ revealed: idx < revealedCount }"
          @click="emit('select', s)"
        >{{ s }}</button>
      </div>
      <div v-else-if="error" class="reply-error">
        <span>{{ error }}</span>
        <button class="retry-btn" @click="handleRefresh">重试</button>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.smart-reply { padding: 8px 12px; border-top: 1px solid var(--border-color, rgba(0,240,255,0.15)); background: var(--bg-secondary, #0d1117); }
.reply-header { display: flex; align-items: center; gap: 6px; margin-bottom: 8px; font-size: 12px; color: var(--text-muted, #495670); }
.ai-badge { background: linear-gradient(135deg, #00f0ff, #0066cc); color: white; padding: 1px 6px; border-radius: 3px; font-size: 10px; font-weight: 700; }
.refresh-btn, .close-btn { background: none; border: none; color: var(--text-muted, #495670); cursor: pointer; font-size: 16px; padding: 0 2px; transition: color 0.15s; }
.refresh-btn:hover, .close-btn:hover { color: var(--text-primary, #e0e0e0); }
.refresh-btn:disabled { opacity: 0.4; cursor: not-allowed; }
.close-btn { margin-left: 2px; }
.spinning { display: inline-block; animation: spin 0.8s linear infinite; }
@keyframes spin { to { transform: rotate(360deg); } }
.reply-list { display: flex; flex-wrap: wrap; gap: 6px; }
.reply-chip { padding: 6px 14px; border-radius: 16px; border: 1px solid var(--border-color, rgba(0,240,255,0.15)); background: var(--bg-tertiary, #161b22); color: var(--text-primary, #e0e0e0); font-size: 13px; cursor: pointer; transition: all 0.2s; font-family: var(--font-family); opacity: 0; transform: translateY(6px); }
.reply-chip.revealed { opacity: 1; transform: translateY(0); transition: opacity 0.3s ease-out, transform 0.3s ease-out; }
.reply-chip:hover { border-color: var(--accent-cyan, #00f0ff); background: rgba(0,240,255,0.05); }
.skeleton-chip { width: 80px; height: 30px; border-radius: 16px; background: rgba(255,255,255,0.04); position: relative; overflow: hidden; }
.skeleton-chip::after { content: ''; position: absolute; inset: 0; background: linear-gradient(90deg, transparent, rgba(255,255,255,0.06), transparent); animation: shimmer 1.5s infinite; }
@keyframes shimmer { 0% { transform: translateX(-100%); } 100% { transform: translateX(100%); } }
.reply-error { display: flex; align-items: center; gap: 8px; font-size: 12px; color: var(--text-muted, #495670); }
.retry-btn { padding: 3px 10px; border-radius: 10px; border: 1px solid var(--border-color, rgba(0,240,255,0.15)); background: transparent; color: var(--accent-cyan, #00f0ff); font-size: 11px; cursor: pointer; font-family: var(--font-family); }
.retry-btn:hover { background: rgba(0,240,255,0.05); }
.slide-up-enter-active { transition: all 0.3s ease-out; }
.slide-up-leave-active { transition: all 0.2s ease-in; }
.slide-up-enter-from, .slide-up-leave-to { opacity: 0; transform: translateY(10px); }
</style>
