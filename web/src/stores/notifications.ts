import { defineStore } from "pinia"
import { ref, computed } from "vue"

export interface NotificationItem { id: number; type: string; title: string; content: string; referenceType?: string; referenceId?: number; isRead: boolean; createdAt: string }

export const useNotificationsStore = defineStore("notifications", () => {
  const items = ref<NotificationItem[]>([])
  const unreadCount = computed(() => items.value.filter(n => !n.isRead).length)
  function prepend(item: NotificationItem) { items.value.unshift(item) }
  function markRead(id: number) { const n = items.value.find(i => i.id === id); if (n) n.isRead = true }
  function markAllRead() { items.value.forEach(n => { n.isRead = true }) }
  function setItems(list: NotificationItem[]) { items.value = list }
  return { items, unreadCount, prepend, markRead, markAllRead, setItems }
})
