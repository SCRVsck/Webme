<script setup lang="ts">
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'

const props = withDefaults(defineProps<{
  modelValue?: boolean
  position?: 'bottom-left' | 'bottom-right' | 'top-left' | 'top-right'
}>(), {
  modelValue: false,
  position: 'bottom-left'
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const dropdownRef = ref<HTMLElement | null>(null)

const toggle = () => emit('update:modelValue', !props.modelValue)
const close = () => emit('update:modelValue', false)

const onClickOutside = (e: MouseEvent) => {
  if (dropdownRef.value && !dropdownRef.value.contains(e.target as Node)) {
    close()
  }
}

onMounted(() => document.addEventListener('mousedown', onClickOutside))
onBeforeUnmount(() => document.removeEventListener('mousedown', onClickOutside))
</script>

<template>
  <div ref="dropdownRef" class="ak-dropdown">
    <div class="ak-dropdown__trigger" @click="toggle">
      <slot />
    </div>
    <Transition name="ak-dropdown">
      <div
        v-if="modelValue"
        class="ak-dropdown__content"
        :class="`ak-dropdown__content--${position}`"
      >
        <slot name="content" />
      </div>
    </Transition>
  </div>
</template>

<style scoped>
.ak-dropdown {
  position: relative;
  display: inline-flex;
}

.ak-dropdown__trigger {
  cursor: pointer;
}

.ak-dropdown__content {
  position: absolute;
  z-index: 1000;
  min-width: 180px;
  background: var(--bg-panel, rgba(22,33,62,0.95));
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-radius: 8px;
  box-shadow: var(--shadow-lg, 0 8px 30px rgba(0,0,0,0.5)), 0 0 20px rgba(0,240,255,0.05);
  padding: 6px;
  overflow: hidden;
}

.ak-dropdown__content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--accent-cyan, #00f0ff), transparent);
  opacity: 0.4;
}

.ak-dropdown__content--bottom-left {
  top: calc(100% + 6px);
  left: 0;
}
.ak-dropdown__content--bottom-right {
  top: calc(100% + 6px);
  right: 0;
}
.ak-dropdown__content--top-left {
  bottom: calc(100% + 6px);
  left: 0;
}
.ak-dropdown__content--top-right {
  bottom: calc(100% + 6px);
  right: 0;
}

/* Transition */
.ak-dropdown-enter-active {
  transition: all 0.2s ease-out;
}
.ak-dropdown-leave-active {
  transition: all 0.15s ease-in;
}
.ak-dropdown-enter-from,
.ak-dropdown-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}
.ak-dropdown__content--top-left.ak-dropdown-enter-from,
.ak-dropdown__content--top-right.ak-dropdown-enter-from,
.ak-dropdown__content--top-left.ak-dropdown-leave-to,
.ak-dropdown__content--top-right.ak-dropdown-leave-to {
  transform: translateY(4px);
}
</style>
