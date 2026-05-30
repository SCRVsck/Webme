<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import gsap from 'gsap'

withDefaults(defineProps<{
  icon?: string
  title?: string
  subtitle?: string
}>(), {
  icon: '📭',
  title: 'Nothing here yet',
  subtitle: ''
})

const iconEl = ref<HTMLElement | null>(null)
let tween: gsap.core.Tween | null = null

onMounted(() => {
  if (iconEl.value) {
    tween = gsap.to(iconEl.value, { y: -8, duration: 1.5, ease: 'sine.inOut', repeat: -1, yoyo: true })
  }
})
onUnmounted(() => { tween?.kill() })
</script>

<template>
  <div class="empty-state">
    <span ref="iconEl" class="empty-icon">{{ icon }}</span>
    <h3 class="empty-title">{{ title }}</h3>
    <p v-if="subtitle" class="empty-subtitle">{{ subtitle }}</p>
  </div>
</template>

<style scoped>
.empty-state { display:flex;flex-direction:column;align-items:center;justify-content:center;padding:48px 24px;text-align:center; }
.empty-icon { font-size:48px;line-height:1;margin-bottom:16px; }
.empty-title { font-size:16px;font-weight:600;color:var(--text-primary);margin:0 0 8px; }
.empty-subtitle { font-size:13px;color:var(--text-muted);margin:0;max-width:280px; }
</style>
