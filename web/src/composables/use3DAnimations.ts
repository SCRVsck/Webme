import gsap from 'gsap'

export const pageTransitions = {
  // 3D flip transition for page enter
  enter3D(el: Element, done: () => void) {
    gsap.fromTo(el,
      { rotateY: -90, opacity: 0, transformPerspective: 1200, transformOrigin: 'left center' },
      { rotateY: 0, opacity: 1, duration: 0.6, ease: 'power3.out', onComplete: done }
    )
  },
  leave3D(el: Element, done: () => void) {
    gsap.to(el, { rotateY: 90, opacity: 0, transformPerspective: 1200, transformOrigin: 'right center', duration: 0.4, ease: 'power3.in', onComplete: done })
  },
  // Zoom + rotate entrance
  zoomRotate(el: Element, done: () => void) {
    gsap.fromTo(el,
      { scale: 0.8, rotateX: 15, opacity: 0, transformPerspective: 1000 },
      { scale: 1, rotateX: 0, opacity: 1, duration: 0.5, ease: 'back.out(1.4)', onComplete: done }
    )
  }
}

export function animate3DEntrance(elements: string | Element[], options: any = {}) {
  const { rotateX = 20, rotateY = 0, z = -100, stagger = 0.08, duration = 0.6, ease = 'power3.out' } = options
  gsap.from(elements, {
    rotateX, rotateY, z,
    opacity: 0,
    transformPerspective: 800,
    transformOrigin: 'center bottom',
    duration,
    stagger,
    ease
  })
}

export function animate3DCardHover(element: Element) {
  gsap.to(element, {
    rotateX: -5,
    rotateY: 5,
    z: 30,
    transformPerspective: 600,
    boxShadow: '0 25px 50px rgba(0, 240, 255, 0.15)',
    duration: 0.3,
    ease: 'power2.out'
  })
}

export function animate3DCardLeave(element: Element) {
  gsap.to(element, {
    rotateX: 0,
    rotateY: 0,
    z: 0,
    boxShadow: '0 4px 12px rgba(0, 240, 255, 0.08)',
    duration: 0.5,
    ease: 'elastic.out(1, 0.5)'
  })
}

// Parallax depth effect for scroll
export function createParallax(container: string, layers: { selector: string; speed: number }[]) {
  gsap.utils.toArray(layers).forEach((layer: any) => {
    gsap.to(layer.selector, {
      yPercent: -100 * layer.speed,
      ease: 'none',
      scrollTrigger: {
        trigger: container,
        start: 'top bottom',
        end: 'bottom top',
        scrub: true
      }
    })
  })
}

// 3D cube rotation for loading/transition
export function cubeRotate(element: Element) {
  return gsap.to(element, {
    rotateY: 360,
    duration: 2,
    ease: 'none',
    repeat: -1,
    transformPerspective: 400,
    transformOrigin: 'center center'
  })
}
