import { defineStore } from "pinia"
import { ref, computed } from "vue"

export const useAuthStore = defineStore("auth", () => {
  const token = ref(sessionStorage.getItem("token") || "")
  const userId = ref(Number(sessionStorage.getItem("userId")) || 0)
  const username = ref(sessionStorage.getItem("username") || "")
  const role = ref(sessionStorage.getItem("role") || "")

  const isAuthenticated = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === "ADMIN")

  function setAuth(data: { token: string; userId: number; username: string; role: string }) {
    token.value = data.token
    userId.value = data.userId
    username.value = data.username
    role.value = data.role
    sessionStorage.setItem("token", data.token)
    sessionStorage.setItem("userId", String(data.userId))
    sessionStorage.setItem("username", data.username)
    sessionStorage.setItem("role", data.role)
  }

  function clearAuth() {
    token.value = ""
    userId.value = 0
    username.value = ""
    role.value = ""
    sessionStorage.clear()
  }

  return { token, userId, username, role, isAuthenticated, isAdmin, setAuth, clearAuth }
})
