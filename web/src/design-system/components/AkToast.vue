<script setup lang="ts">
import { ref, onMounted } from 'vue'
import AkIcon from './AkIcon.vue'

const props = withDefaults(defineProps<{
  type?: 'info' | 'success' | 'warning' | 'error'
  title?: string
  message?: string
}>(), {
  type: 'info',
  title: '',
  message: ''
})

const emit = defineEmits<{
  (e: 'dismiss'): void
}>()

const progressWidth = ref(100)
const dismissed = ref(false)

const typeColors: Record<string, string> = {
  info: '#00f0ff',
  success: '#22c55e',
  warning: '#ffcc00',
  error: '#ff4444'
}

const typeIcons: Record<string, string> = {
  info: 'send',
  success: 'check',
  warning: 'close',
  error: 'close'
}

onMounted(() => {
  const duration = 4000
  const interval = 50
  const step = (interval / duration) * 100
  const timer = setInterval(() => {
    progressWidth.value -= step
    if (progressWidth.value <= 0) {
      clearInterval(timer)
      dismissed.value = true
      emit('dismiss')
    }
  }, interval)
})
</script>

<template>
  <Transition name="ak-toast">
    <div
      v-if="!dismissed"
      class="ak-toast"
      :style="{ '--toast-accent': typeColors[type] }"
    >
      <div class="ak-toast__accent" />
      <div class="ak-toast__icon">
        <AkIcon :name="typeIcons[type]" :size="18" :color="typeColors[type]" />
      </div>
      <div class="ak-toast__content">
        <p v-if="title" class="ak-toast__title">{{ title }}</p>
        <p v-if="message" class="ak-toast__message">{{ message }}</p>
      </div>
      <button class="ak-toast__close" @click="dismissed = true; $emit('dismiss')">
        <AkIcon name="close" :size="14" />
      </button>
      <div class="ak-toast__progress" :style="{ width: progressWidth + '%' }" />
    </div>
  </Transition>
</template>

<style scoped>
.ak-toast {
  position: relative;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  min-width: 300px;
  max-width: 420px;
  padding: 14px 16px;
  background: var(--bg-panel, rgba(22,33,62,0.95));
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-left: 3px solid var(--toast-accent);
  border-radius: 8px;
  box-shadow: var(--shadow-lg, 0 8px 30px rgba(0,0,0,0.4));
  overflow: hidden;
  font-family: var(--font-family);
}

.ak-toast__accent {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 1px;
  background: linear-gradient(90deg, var(--toast-accent), transparent);
  opacity: 0.5;
}

.ak-toast__icon {
  flex-shrink: 0;
  margin-top: 2px;
}

.ak-toast__content {
  flex: 1;
  min-width: 0;
}

.ak-toast__title {
  margin: 0 0 4px;
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary, #e0e0e0);
}

.ak-toast__message {
  margin: 0;
  font-size: 12px;
  color: var(--text-secondary, #8892b0);
  line-height: 1.4;
}

.ak-toast__close {
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  background: transparent;
  border: none;
  border-radius: 4px;
  color: var(--text-muted, #495670);
  cursor: pointer;
  transition: color 0.2s;
}
.ak-toast__close:hover {
  color: var(--text-primary);
}

.ak-toast__progress {
  position: absolute;
  bottom: 0;
  left: 0;
  height: 2px;
  background: var(--toast-accent);
  transition: width 50ms linear;
  opacity: 0.6;
}

/* Transition */
.ak-toast-enter-active {
  transition: all 0.35s ease-out;
}
.ak-toast-leave-active {
  transition: all 0.25s ease-in;
}
.ak-toast-enter-from {
  transform: translateX(100%);
  opacity: 0;
}
.ak-toast-leave-to {
  transform: translateX(100%);
  opacity: 0;
}
</style>
