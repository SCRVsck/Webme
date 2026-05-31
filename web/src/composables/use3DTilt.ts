import { ref, onMounted, onUnmounted, type Ref } from 'vue'
import gsap from 'gsap'

export function use3DTilt(elementRef: Ref<HTMLElement | null>, options = {}) {
  const { maxTilt = 15, scale = 1.02, speed = 0.3, glare = true } = options as any
  let glareEl: HTMLElement | null = null

  function onMouseMove(e: MouseEvent) {
    const el = elementRef.value
    if (!el) return
    const rect = el.getBoundingClientRect()
    const x = e.clientX - rect.left
    const y = e.clientY - rect.top
    const centerX = rect.width / 2
    const centerY = rect.height / 2
    const rotateX = ((y - centerY) / centerY) * -maxTilt
    const rotateY = ((x - centerX) / centerX) * maxTilt

    gsap.to(el, {
      rotateX, rotateY, scale,
      transformPerspective: 800,
      duration: speed,
      ease: 'power2.out'
    })

    if (glareEl) {
      const glareX = (x / rect.width) * 100
      const glareY = (y / rect.height) * 100
      gsap.to(glareEl, {
        background: `radial-gradient(circle at ${glareX}% ${glareY}%, rgba(0,240,255,0.15) 0%, transparent 60%)`,
        duration: 0.2
      })
    }
  }

  function onMouseLeave() {
    const el = elementRef.value
    if (!el) return
    gsap.to(el, { rotateX: 0, rotateY: 0, scale: 1, duration: 0.5, ease: 'elastic.out(1, 0.5)' })
    if (glareEl) {
      gsap.to(glareEl, { background: 'transparent', duration: 0.3 })
    }
  }

  onMounted(() => {
    const el = elementRef.value
    if (!el) return
    el.style.transformStyle = 'preserve-3d'
    el.style.willChange = 'transform'
    if (glare) {
      glareEl = document.createElement('div')
      glareEl.style.cssText = 'position:absolute;inset:0;pointer-events:none;border-radius:inherit;z-index:1;'
      el.style.position = 'relative'
      el.appendChild(glareEl)
    }
    el.addEventListener('mousemove', onMouseMove as any)
    el.addEventListener('mouseleave', onMouseLeave)
  })

  onUnmounted(() => {
    const el = elementRef.value
    if (!el) return
    el.removeEventListener('mousemove', onMouseMove as any)
    el.removeEventListener('mouseleave', onMouseLeave)
  })
}
