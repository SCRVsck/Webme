import axios from "axios"
import { useAuthStore } from "../stores/auth"

const baseURL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080"
if (import.meta.env.PROD && !import.meta.env.VITE_API_BASE_URL) {
  console.warn("[api] VITE_API_BASE_URL not set, falling back to localhost:8080")
}

const api = axios.create({
  baseURL,
  timeout: 10000
})

api.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) config.headers.Authorization = "Bearer " + auth.token
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const auth = useAuthStore()
      auth.clearAuth()
      window.location.href = "/login"
    }
    return Promise.reject(error)
  }
)

export default api
