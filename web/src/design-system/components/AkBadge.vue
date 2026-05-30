<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  count?: number
  dot?: boolean
  max?: number
}>(), {
  count: 0,
  dot: false,
  max: 99
})

const displayCount = computed(() => {
  if (props.dot) return ''
  if (props.count <= 0) return ''
  return props.count > props.max ? `${props.max}+` : String(props.count)
})

const visible = computed(() => props.dot || props.count > 0)
</script>

<template>
  <span v-if="visible" class="ak-badge" :class="{ 'ak-badge--dot': dot }">
    <span v-if="!dot" class="ak-badge__count">{{ displayCount }}</span>
  </span>
</template>

<style scoped>
.ak-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  z-index: 10;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 10px;
  background: #ff4444;
  color: #fff;
  font-family: var(--font-family);
  font-size: 10px;
  font-weight: 700;
  line-height: 1;
  border: 2px solid var(--bg-primary, #0a0a0a);
  box-shadow: 0 0 8px rgba(255,68,68,0.3);
  pointer-events: none;
}

.ak-badge--dot {
  min-width: 10px;
  width: 10px;
  height: 10px;
  padding: 0;
  top: -3px;
  right: -3px;
}

.ak-badge__count {
  white-space: nowrap;
}
</style>
