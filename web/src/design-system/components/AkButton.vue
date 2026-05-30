<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  variant?: 'primary' | 'secondary' | 'ghost' | 'danger'
  size?: 'sm' | 'md' | 'lg'
  loading?: boolean
  disabled?: boolean
  angular?: boolean
}>(), {
  variant: 'primary',
  size: 'md',
  loading: false,
  disabled: false,
  angular: false
})

defineEmits<{
  click: [e: MouseEvent]
}>()

const classes = computed(() => [
  'ak-btn',
  `ak-btn--${props.variant}`,
  `ak-btn--${props.size}`,
  {
    'ak-btn--angular': props.angular,
    'ak-btn--loading': props.loading,
    'ak-btn--disabled': props.disabled || props.loading
  }
])
</script>

<template>
  <button
    :class="classes"
    :disabled="disabled || loading"
    @click="(e: MouseEvent) => !disabled && !loading && $emit('click', e)"
  >
    <span v-if="loading" class="ak-btn__spinner">
      <svg viewBox="0 0 24 24" class="ak-btn__spinner-svg">
        <circle cx="12" cy="12" r="10" fill="none" stroke="currentColor" stroke-width="3" stroke-dasharray="31.4 31.4" stroke-linecap="round" />
      </svg>
    </span>
    <span class="ak-btn__content">
      <slot />
    </span>
  </button>
</template>

<style scoped>
.ak-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-family: var(--font-family);
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  border: 1px solid transparent;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
  white-space: nowrap;
  user-select: none;
  outline: none;
}

.ak-btn--sm {
  height: 32px;
  padding: 0 12px;
  font-size: 11px;
  border-radius: 4px;
}
.ak-btn--md {
  height: 40px;
  padding: 0 20px;
  font-size: 12px;
  border-radius: 6px;
}
.ak-btn--lg {
  height: 48px;
  padding: 0 28px;
  font-size: 14px;
  border-radius: 8px;
}

.ak-btn--primary {
  background: linear-gradient(135deg, rgba(0,240,255,0.15), rgba(0,240,255,0.05));
  border-color: var(--accent-cyan);
  color: var(--accent-cyan);
}
.ak-btn--primary:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(0,240,255,0.25), rgba(0,240,255,0.1));
  box-shadow: 0 0 15px rgba(0,240,255,0.2), inset 0 0 15px rgba(0,240,255,0.05);
  transform: scale(1.02);
}

.ak-btn--secondary {
  background: transparent;
  border-color: var(--accent-cyan);
  color: var(--accent-cyan);
}
.ak-btn--secondary:hover:not(:disabled) {
  background: rgba(0,240,255,0.08);
  box-shadow: 0 0 12px rgba(0,240,255,0.15);
  transform: scale(1.02);
}

.ak-btn--ghost {
  background: transparent;
  border-color: transparent;
  color: var(--text-secondary);
}
.ak-btn--ghost:hover:not(:disabled) {
  color: var(--text-primary);
  background: var(--surface-hover);
  transform: scale(1.02);
}

.ak-btn--danger {
  background: linear-gradient(135deg, rgba(255,102,0,0.15), rgba(255,60,60,0.1));
  border-color: #ff4444;
  color: #ff6666;
}
.ak-btn--danger:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(255,102,0,0.25), rgba(255,60,60,0.15));
  box-shadow: 0 0 15px rgba(255,60,60,0.2);
  transform: scale(1.02);
}

.ak-btn--angular {
  clip-path: polygon(8px 0, 100% 0, 100% calc(100% - 8px), calc(100% - 8px) 100%, 0 100%, 0 8px);
  border-radius: 0;
}

.ak-btn--loading,
.ak-btn--disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none !important;
}

.ak-btn__spinner {
  display: inline-flex;
  align-items: center;
}
.ak-btn__spinner-svg {
  width: 16px;
  height: 16px;
  animation: ak-spin 0.8s linear infinite;
}

@keyframes ak-spin {
  to { transform: rotate(360deg); }
}
</style>
