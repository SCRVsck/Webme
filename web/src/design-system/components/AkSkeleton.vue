<script setup lang="ts">
withDefaults(defineProps<{
  width?: string
  height?: string
  borderRadius?: string
  animated?: boolean
}>(), {
  width: '100%',
  height: '16px',
  borderRadius: '4px',
  animated: true
})
</script>

<template>
  <div
    class="ak-skeleton"
    :class="{ 'ak-skeleton--animated': animated }"
    :style="{ width, height, borderRadius }"
  />
</template>

<style scoped>
.ak-skeleton {
  background: rgba(255,255,255,0.06);
  border: 1px solid rgba(255,255,255,0.03);
  position: relative;
  overflow: hidden;
}

.ak-skeleton--animated::after {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255,255,255,0.04) 20%,
    rgba(255,255,255,0.08) 50%,
    rgba(255,255,255,0.04) 80%,
    transparent 100%
  );
  animation: ak-skeleton-shimmer 1.8s ease-in-out infinite;
}

@keyframes ak-skeleton-shimmer {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}
</style>
