<script setup lang="ts">
import { watch, onMounted, onBeforeUnmount } from 'vue'
import AkIcon from './AkIcon.vue'

const props = withDefaults(defineProps<{
  modelValue?: boolean
  title?: string
  width?: string
}>(), {
  modelValue: false,
  title: '',
  width: '480px'
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const close = () => emit('update:modelValue', false)

const onKeydown = (e: KeyboardEvent) => {
  if (e.key === 'Escape' && props.modelValue) close()
}

const onBackdropClick = (e: MouseEvent) => {
  if ((e.target as HTMLElement).classList.contains('ak-dialog__overlay')) close()
}

onMounted(() => document.addEventListener('keydown', onKeydown))
onBeforeUnmount(() => document.removeEventListener('keydown', onKeydown))

watch(() => props.modelValue, (val) => {
  document.body.style.overflow = val ? 'hidden' : ''
})
</script>

<template>
  <Teleport to="body">
    <Transition name="ak-dialog">
      <div
        v-if="modelValue"
        class="ak-dialog__overlay"
        @click="onBackdropClick"
      >
        <div class="ak-dialog__panel" :style="{ maxWidth: width }">
          <div class="ak-dialog__header">
            <h3 class="ak-dialog__title">{{ title }}</h3>
            <button class="ak-dialog__close" @click="close" aria-label="Close dialog">
              <AkIcon name="close" :size="18" />
            </button>
          </div>
          <div class="ak-dialog__body">
            <slot />
          </div>
          <div v-if="$slots.footer" class="ak-dialog__footer">
            <slot name="footer" />
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.ak-dialog__overlay {
  position: fixed;
  inset: 0;
  z-index: 9999;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(4px);
  -webkit-backdrop-filter: blur(4px);
  padding: 24px;
}

.ak-dialog__panel {
  width: 100%;
  background: var(--bg-panel, rgba(22,33,62,0.95));
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-radius: 10px;
  box-shadow: var(--shadow-lg, 0 20px 60px rgba(0,0,0,0.5)), 0 0 30px rgba(0,240,255,0.05);
  overflow: hidden;
}

.ak-dialog__panel::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--accent-cyan, #00f0ff), transparent 70%, var(--accent-cyan, #00f0ff));
  opacity: 0.7;
}

.ak-dialog__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color, rgba(0,240,255,0.1));
}

.ak-dialog__title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary, #e0e0e0);
  font-family: var(--font-family);
  letter-spacing: 0.04em;
}

.ak-dialog__close {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: transparent;
  border: 1px solid transparent;
  border-radius: 6px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s ease;
}
.ak-dialog__close:hover {
  color: var(--accent-cyan);
  border-color: var(--border-color);
  background: rgba(0,240,255,0.05);
}

.ak-dialog__body {
  padding: 20px;
  color: var(--text-primary);
  font-family: var(--font-family);
  font-size: 14px;
  line-height: 1.6;
}

.ak-dialog__footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 10px;
  padding: 12px 20px;
  border-top: 1px solid var(--border-color, rgba(0,240,255,0.1));
}

/* Transitions */
.ak-dialog-enter-active,
.ak-dialog-leave-active {
  transition: opacity 0.25s ease;
}
.ak-dialog-enter-active .ak-dialog__panel,
.ak-dialog-leave-active .ak-dialog__panel {
  transition: transform 0.25s ease, opacity 0.25s ease;
}
.ak-dialog-enter-from,
.ak-dialog-leave-to {
  opacity: 0;
}
.ak-dialog-enter-from .ak-dialog__panel {
  transform: scale(0.95) translateY(10px);
  opacity: 0;
}
.ak-dialog-leave-to .ak-dialog__panel {
  transform: scale(0.95) translateY(10px);
  opacity: 0;
}
</style>
