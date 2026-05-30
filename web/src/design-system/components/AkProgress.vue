<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  value?: number
  indeterminate?: boolean
}>(), {
  value: 0,
  indeterminate: false
})

const clampedValue = computed(() => Math.max(0, Math.min(100, props.value)))
</script>

<template>
  <div class="ak-progress">
    <div
      v-if="!indeterminate"
      class="ak-progress__bar"
      :style="{ width: clampedValue + '%' }"
    >
      <div class="ak-progress__shimmer" />
    </div>
    <div v-else class="ak-progress__bar ak-progress__bar--indeterminate" />
  </div>
</template>

<style scoped>
.ak-progress {
  width: 100%;
  height: 4px;
  background: rgba(0,240,255,0.08);
  border-radius: 2px;
  overflow: hidden;
  position: relative;
}

.ak-progress__bar {
  height: 100%;
  background: linear-gradient(90deg, var(--accent-cyan, #00f0ff), rgba(0,240,255,0.6));
  border-radius: 2px;
  transition: width 0.3s ease;
  position: relative;
  overflow: hidden;
  box-shadow: 0 0 8px rgba(0,240,255,0.3);
}

.ak-progress__shimmer {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255,255,255,0.15) 50%,
    transparent 100%
  );
  animation: ak-shimmer 2s ease-in-out infinite;
}

.ak-progress__bar--indeterminate {
  width: 40% !important;
  position: absolute;
  top: 0;
  left: -40%;
  animation: ak-indeterminate 1.5s ease-in-out infinite;
}

@keyframes ak-shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

@keyframes ak-indeterminate {
  0% { left: -40%; }
  100% { left: 100%; }
}
</style>
