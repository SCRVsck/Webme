<script setup lang="ts">
withDefaults(defineProps<{
  padding?: boolean
}>(), {
  padding: true
})
</script>

<template>
  <div class="ak-panel" :class="{ 'ak-panel--no-padding': !padding }">
    <div v-if="$slots.header" class="ak-panel__header">
      <slot name="header" />
    </div>
    <div class="ak-panel__body">
      <slot />
    </div>
    <div v-if="$slots.footer" class="ak-panel__footer">
      <slot name="footer" />
    </div>
  </div>
</template>

<style scoped>
.ak-panel {
  position: relative;
  background: var(--bg-panel, rgba(22,33,62,0.85));
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--border-color, rgba(0,240,255,0.1));
  border-radius: 8px;
  overflow: hidden;
}

/* Top accent line */
.ak-panel::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--accent-cyan, #00f0ff), transparent 70%, var(--accent-cyan, #00f0ff));
  opacity: 0.7;
  z-index: 1;
}

/* Top-left corner triangle */
.ak-panel::after {
  content: '';
  position: absolute;
  top: 6px;
  left: 6px;
  width: 0;
  height: 0;
  border-style: solid;
  border-width: 6px 6px 0 0;
  border-color: var(--accent-cyan, #00f0ff) transparent transparent transparent;
  opacity: 0.4;
  pointer-events: none;
  z-index: 1;
}

.ak-panel__header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color, rgba(0,240,255,0.1));
}

.ak-panel__body {
  padding: 20px;
}

.ak-panel--no-padding .ak-panel__body {
  padding: 0;
}
.ak-panel--no-padding .ak-panel__header {
  padding: 12px 16px;
}

.ak-panel__footer {
  padding: 12px 20px;
  border-top: 1px solid var(--border-color, rgba(0,240,255,0.1));
}

/* Bottom-right corner triangle via wrapper */
.ak-panel {
  /* Using outline trick for bottom-right corner decoration */
}
</style>