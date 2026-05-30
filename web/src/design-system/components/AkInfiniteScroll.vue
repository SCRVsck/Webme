<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'

const props = withDefaults(defineProps<{
  loading?: boolean
  hasMore?: boolean
}>(), {
  loading: false,
  hasMore: true
})

const emit = defineEmits<{
  (e: 'loadMore'): void
}>()

const sentinelRef = ref<HTMLElement | null>(null)
let observer: IntersectionObserver | null = null

const setupObserver = () => {
  if (observer) observer.disconnect()
  observer = new IntersectionObserver(
    (entries) => {
      if (entries[0].isIntersecting && props.hasMore && !props.loading) {
        emit('loadMore')
      }
    },
    { rootMargin: '100px' }
  )
  if (sentinelRef.value) observer.observe(sentinelRef.value)
}

onMounted(setupObserver)
onBeforeUnmount(() => { if (observer) observer.disconnect() })

watch(() => props.loading, () => {
  if (!props.loading && props.hasMore) {
    setupObserver()
  }
})
</script>

<template>
  <div class="ak-infinite-scroll">
    <slot />
    <div ref="sentinelRef" class="ak-infinite-scroll__sentinel" />
    <div v-if="loading" class="ak-infinite-scroll__loader">
      <svg viewBox="0 0 24 24" class="ak-infinite-scroll__spinner">
        <circle cx="12" cy="12" r="10" fill="none" stroke="currentColor" stroke-width="2.5" stroke-dasharray="31.4 31.4" stroke-linecap="round" />
      </svg>
      <span class="ak-infinite-scroll__text">Loading more...</span>
    </div>
  </div>
</template>

<style scoped>
.ak-infinite-scroll {
  display: flex;
  flex-direction: column;
}

.ak-infinite-scroll__sentinel {
  height: 1px;
  width: 100%;
}

.ak-infinite-scroll__loader {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 20px;
}

.ak-infinite-scroll__spinner {
  width: 20px;
  height: 20px;
  color: var(--accent-cyan, #00f0ff);
  animation: ak-infinite-spin 0.8s linear infinite;
}

.ak-infinite-scroll__text {
  font-family: var(--font-family);
  font-size: 12px;
  color: var(--text-muted, #495670);
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

@keyframes ak-infinite-spin {
  to { transform: rotate(360deg); }
}
</style>
