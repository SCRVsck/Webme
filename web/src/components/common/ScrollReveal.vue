<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import gsap from 'gsap'

const props = withDefaults(defineProps<{
  direction?: 'up' | 'down' | 'left' | 'right'
  distance?: number
  duration?: number
  delay?: number
}>(), {
  direction: 'up',
  distance: 30,
  duration: 0.5,
  delay: 0
})

const wrapper = ref<HTMLElement | null>(null)
let observer: IntersectionObserver | null = null

onMounted(() => {
  if (!wrapper.value) return
  const offsetMap: Record<string, { x: number; y: number }> = {
    up: { x: 0, y: props.distance },
    down: { x: 0, y: -props.distance },
    left: { x: props.distance, y: 0 },
    right: { x: -props.distance, y: 0 }
  }
  const offset = offsetMap[props.direction]
  gsap.set(wrapper.value, { x: offset.x, y: offset.y, opacity: 0 })

  observer = new IntersectionObserver((entries) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        gsap.to(wrapper.value!, { x: 0, y: 0, opacity: 1, duration: props.duration, delay: props.delay, ease: 'power2.out' })
        observer?.disconnect()
      }
    })
  }, { threshold: 0.1 })
  observer.observe(wrapper.value)
})

onUnmounted(() => { observer?.disconnect() })
</script>

<template>
  <div ref="wrapper" class="scroll-reveal">
    <slot />
  </div>
</template>

<style scoped>
.scroll-reveal { will-change:transform,opacity; }
</style>
