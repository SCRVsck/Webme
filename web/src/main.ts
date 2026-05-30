import { createApp } from "vue"
import { createPinia } from "pinia"
import gsap from "gsap"
import { ScrollTrigger } from "gsap/ScrollTrigger"
import router from "./router"
import App from "./App.vue"
import "./styles/global.css"
import "./styles/animations.css"

gsap.registerPlugin(ScrollTrigger)

// Apply saved theme immediately before Vue mounts
const savedTheme = localStorage.getItem("theme") || "dark"
document.documentElement.setAttribute("data-theme", savedTheme)

const app = createApp(App)
const pinia = createPinia()
app.use(pinia)
app.use(router)

router.isReady().then(() => {
  app.mount("#app")
  // Fade out loader
  const loader = document.getElementById("app-loader")
  if (loader) {
    loader.classList.add("fade-out")
    setTimeout(() => loader.remove(), 600)
  }
})
