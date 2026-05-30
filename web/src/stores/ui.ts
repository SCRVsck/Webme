import { defineStore } from "pinia"
import { ref } from "vue"

export const useUiStore = defineStore("ui", () => {
  const sidebarCollapsed = ref(false)
  const currentView = ref("chat")
  const showMobileSidebar = ref(false)
  function toggleSidebar() { sidebarCollapsed.value = !sidebarCollapsed.value }
  function setCurrentView(view: string) { currentView.value = view }
  function toggleMobileSidebar() { showMobileSidebar.value = !showMobileSidebar.value }
  return { sidebarCollapsed, currentView, showMobileSidebar, toggleSidebar, setCurrentView, toggleMobileSidebar }
})
