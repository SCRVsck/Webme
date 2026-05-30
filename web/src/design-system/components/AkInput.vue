<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  modelValue?: string
  type?: string
  placeholder?: string
  error?: string
  label?: string
  disabled?: boolean
}>(), {
  modelValue: '',
  type: 'text',
  placeholder: '',
  error: '',
  label: '',
  disabled: false
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
  focus: [e: FocusEvent]
  blur: [e: FocusEvent]
}>()

const onInput = (e: Event) => {
  emit('update:modelValue', (e.target as HTMLInputElement).value)
}
</script>

<template>
  <div class="ak-input" :class="{ 'ak-input--error': error, 'ak-input--disabled': disabled }">
    <label v-if="label" class="ak-input__label">{{ label }}</label>
    <div class="ak-input__wrapper">
      <input
        :type="type"
        :value="modelValue"
        :placeholder="placeholder"
        :disabled="disabled"
        class="ak-input__field"
        @input="onInput"
        @focus="(e: FocusEvent) => emit('focus', e)"
        @blur="(e: FocusEvent) => emit('blur', e)"
      />
    </div>
    <p v-if="error" class="ak-input__error">{{ error }}</p>
  </div>
</template>

<style scoped>
.ak-input {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.ak-input__label {
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  color: var(--text-secondary);
  font-family: var(--font-family);
}

.ak-input__wrapper {
  position: relative;
}

.ak-input__field {
  width: 100%;
  height: 40px;
  padding: 0 14px;
  background: var(--bg-input, #0d1117);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-radius: 6px;
  color: var(--text-primary, #e0e0e0);
  font-family: var(--font-family);
  font-size: 14px;
  outline: none;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
  box-sizing: border-box;
}

.ak-input__field::placeholder {
  color: var(--text-muted, #495670);
}

.ak-input__field:focus {
  border-color: var(--accent-cyan, #00f0ff);
  box-shadow: 0 0 0 2px rgba(0,240,255,0.1), 0 0 12px rgba(0,240,255,0.1);
}

.ak-input--error .ak-input__field {
  border-color: #ff4444;
}
.ak-input--error .ak-input__field:focus {
  box-shadow: 0 0 0 2px rgba(255,68,68,0.15), 0 0 12px rgba(255,68,68,0.1);
  border-color: #ff6666;
}

.ak-input--disabled .ak-input__field {
  opacity: 0.5;
  cursor: not-allowed;
}

.ak-input__error {
  font-size: 12px;
  color: #ff6666;
  margin: 0;
  font-family: var(--font-family);
}
</style>