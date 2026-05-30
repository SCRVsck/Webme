import { ref } from "vue"

export interface Toast { id: number; type: "info" | "success" | "warning" | "error"; title: string; message: string; duration: number }
const toasts = ref<Toast[]>([])
let nextId = 0

export function useToast() {
  function show(toast: Omit<Toast, "id">) {
    const id = nextId++
    toasts.value.push({ ...toast, id })
    setTimeout(() => { toasts.value = toasts.value.filter(t => t.id !== id) }, toast.duration || 3000)
  }
  function dismiss(id: number) { toasts.value = toasts.value.filter(t => t.id !== id) }
  return { toasts, show, dismiss }
}
