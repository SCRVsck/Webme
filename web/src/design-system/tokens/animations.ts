export const animations = {
  duration: { micro: 0.15, standard: 0.3, dramatic: 0.5, page: 0.4 },
  ease: { default: "power2.out", bounce: "back.out(1.7)", elastic: "elastic.out(1, 0.3)", smooth: "power3.inOut", sharp: "power4.out" },
  stagger: { fast: 0.05, normal: 0.1, slow: 0.15 },
} as const
