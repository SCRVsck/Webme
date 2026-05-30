import { onMounted, onUnmounted, ref, type Ref } from "vue"

export function useIntersectionObserver(target: Ref<HTMLElement | null>, callback: (entry: IntersectionObserverEntry) => void, options?: IntersectionObserverInit) {
  const isIntersecting = ref(false)
  let observer: IntersectionObserver | null = null
  onMounted(() => {
    if (!target.value) return
    observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => { isIntersecting.value = entry.isIntersecting; if (entry.isIntersecting) callback(entry) })
    }, options)
    observer.observe(target.value)
  })
  onUnmounted(() => { observer?.disconnect() })
  return { isIntersecting }
}
