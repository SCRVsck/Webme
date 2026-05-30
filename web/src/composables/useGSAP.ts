import { onMounted, onUnmounted } from "vue"
import gsap from "gsap"
import { ScrollTrigger } from "gsap/ScrollTrigger"

gsap.registerPlugin(ScrollTrigger)

export function useGSAP(scope?: HTMLElement | null) {
  let ctx: gsap.Context | null = null
  onMounted(() => { ctx = gsap.context(() => {}, scope || undefined) })
  onUnmounted(() => { ctx?.revert() })

  function animate(target: gsap.TweenTarget, vars: gsap.TweenVars) { return gsap.to(target, vars) }
  function animateFrom(target: gsap.TweenTarget, vars: gsap.TweenVars) { return gsap.from(target, vars) }
  function timeline(vars?: gsap.TimelineVars) { return gsap.timeline(vars) }

  return { ctx, animate, animateFrom, timeline, gsap, ScrollTrigger }
}
