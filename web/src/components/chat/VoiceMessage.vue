<script setup lang="ts">
import { ref } from 'vue'
const props = defineProps<{ src: string; duration?: number; isOwn: boolean }>()
const isPlaying = ref(false)
const progress = ref(0)
const audio = ref<HTMLAudioElement | null>(null)
let animTimer: ReturnType<typeof setInterval> | null = null

function togglePlay() {
  if (!audio.value) return
  if (isPlaying.value) {
    audio.value.pause(); isPlaying.value = false
    if (animTimer) clearInterval(animTimer)
  } else {
    audio.value.play(); isPlaying.value = true
    animTimer = setInterval(() => {
      if (audio.value) {
        progress.value = (audio.value.currentTime / audio.value.duration) * 100
        if (audio.value.ended) { isPlaying.value = false; progress.value = 0; clearInterval(animTimer!) }
      }
    }, 100)
  }
}
</script>

<template>
  <div class="voice-message" :class="{ own: props.isOwn }">
    <button class="play-btn" @click="togglePlay">
      <span v-if="!isPlaying">&#9654;</span>
      <span v-else>&#10074;&#10074;</span>
    </button>
    <div class="waveform">
      <div v-for="i in 20" :key="i" class="bar"
        :style="{ height: Math.random() * 24 + 8 + 'px', opacity: (i / 20 * 100) < progress ? 1 : 0.3 }">
      </div>
    </div>
    <span class="duration">{{ props.duration ? Math.floor(props.duration) + 's' : '' }}</span>
    <audio ref="audio" :src="props.src" preload="metadata"></audio>
  </div>
</template>

<style scoped>
.voice-message { display: flex; align-items: center; gap: 8px; padding: 8px 12px; min-width: 200px; }
.play-btn { width: 36px; height: 36px; border-radius: 50%; border: 2px solid var(--accent-cyan); background: transparent; color: var(--accent-cyan); cursor: pointer; font-size: 14px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; transition: all 0.2s; }
.play-btn:hover { background: rgba(0,240,255,0.1); }
.waveform { display: flex; align-items: center; gap: 2px; flex: 1; height: 32px; }
.bar { width: 3px; background: var(--accent-cyan); border-radius: 2px; transition: opacity 0.2s; }
.duration { font-size: 12px; color: var(--text-muted); flex-shrink: 0; min-width: 30px; text-align: right; }
</style>
