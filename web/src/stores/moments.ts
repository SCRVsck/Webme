import { defineStore } from "pinia"
import { ref } from "vue"
import type { Moment } from "../types"

export const useMomentsStore = defineStore("moments", () => {
  const feed = ref<Moment[]>([])
  const cursor = ref("")
  const hasMore = ref(true)
  function appendFeed(items: Moment[]) { feed.value = [...feed.value, ...items] }
  function setFeed(items: Moment[]) { feed.value = items }
  function toggleLike(momentId: number) {
    const m = feed.value.find(item => item.id === momentId)
    if (m) { m.isLiked = !m.isLiked; m.likeCount = (m.likeCount || 0) + (m.isLiked ? 1 : -1) }
  }
  return { feed, cursor, hasMore, appendFeed, setFeed, toggleLike }
})
