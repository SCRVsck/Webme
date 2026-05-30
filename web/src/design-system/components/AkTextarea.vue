<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  modelValue?: string
  placeholder?: string
  rows?: number
  maxLength?: number
  label?: string
  error?: string
}>(), {
  modelValue: '',
  placeholder: '',
  rows: 3,
  maxLength: undefined,
  label: '',
  error: ''
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const charCount = computed(() => props.modelValue.length)
const showCounter = computed(() => props.maxLength !== undefined && props.maxLength > 0)

const onInput = (e: Event) => {
  emit('update:modelValue', (e.target as HTMLTextAreaElement).value)
}
</script>

<template>
  <div class="ak-textarea" :class="{ 'ak-textarea--error': error }">
    <div class="ak-textarea__header">
      <label v-if="label" class="ak-textarea__label">{{ label }}</label>
      <span v-if="showCounter" class="ak-textarea__counter">
        {{ charCount }}/{{ maxLength }}
      </span>
    </div>
    <textarea
      :value="modelValue"
      :placeholder="placeholder"
      :rows="rows"
      :maxlength="maxLength"
      class="ak-textarea__field"
      @input="onInput"
    />
    <p v-if="error" class="ak-textarea__error">{{ error }}</p>
  </div>
</template>

<style scoped>
.ak-textarea {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.ak-textarea__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ak-textarea__label {
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.1em;
  color: var(--text-secondary);
  font-family: var(--font-family);
}

.ak-textarea__counter {
  font-size: 11px;
  color: var(--text-muted);
  font-family: var(--font-family);
}

.ak-textarea__field {
  width: 100%;
  padding: 10px 14px;
  background: var(--bg-input, #0d1117);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-radius: 6px;
  color: var(--text-primary, #e0e0e0);
  font-family: var(--font-family);
  font-size: 14px;
  line-height: 1.5;
  outline: none;
  resize: vertical;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
  box-sizing: border-box;
}

.ak-textarea__field::placeholder {
  color: var(--text-muted, #495670);
}

.ak-textarea__field:focus {
  border-color: var(--accent-cyan, #00f0ff);
  box-shadow: 0 0 0 2px rgba(0,240,255,0.1), 0 0 12px rgba(0,240,255,0.1);
}

.ak-textarea--error .ak-textarea__field {
  border-color: #ff4444;
}
.ak-textarea--error .ak-textarea__field:focus {
  box-shadow: 0 0 0 2px rgba(255,68,68,0.15);
  border-color: #ff6666;
}

.ak-textarea__error {
  font-size: 12px;
  color: #ff6666;
  margin: 0;
  font-family: var(--font-family);
}
</style>