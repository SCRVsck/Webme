<script setup lang="ts">
const props = withDefaults(defineProps<{
  modelValue?: boolean
  label?: string
  disabled?: boolean
}>(), {
  modelValue: false,
  label: '',
  disabled: false
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

const toggle = () => {
  if (!props.disabled) emit('update:modelValue', !props.modelValue)
}
</script>

<template>
  <div
    class="ak-switch"
    :class="{ 'ak-switch--disabled': disabled }"
    @click="toggle"
  >
    <div class="ak-switch__track" :class="{ 'ak-switch__track--active': modelValue }">
      <div class="ak-switch__thumb" :class="{ 'ak-switch__thumb--active': modelValue }" />
    </div>
    <span v-if="label" class="ak-switch__label">{{ label }}</span>
  </div>
</template>

<style scoped>
.ak-switch {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  user-select: none;
}

.ak-switch--disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.ak-switch__track {
  position: relative;
  width: 40px;
  height: 22px;
  background: var(--bg-input, #1a1a2e);
  border: 1px solid var(--border-color, rgba(0,240,255,0.15));
  border-radius: 12px;
  transition: all 0.25s ease;
}

.ak-switch__track--active {
  background: rgba(0,240,255,0.15);
  border-color: var(--accent-cyan, #00f0ff);
}

.ak-switch__thumb {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 16px;
  height: 16px;
  background: var(--text-muted, #495670);
  border-radius: 50%;
  transition: all 0.25s ease;
}

.ak-switch__thumb--active {
  left: 20px;
  background: var(--accent-cyan, #00f0ff);
  box-shadow: 0 0 8px rgba(0,240,255,0.5);
}

.ak-switch__label {
  font-family: var(--font-family);
  font-size: 13px;
  color: var(--text-primary, #e0e0e0);
}
</style>
