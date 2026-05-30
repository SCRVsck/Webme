<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { gsap } from 'gsap'
import type { Message } from '../../types'
import MessageBubble from './MessageBubble.vue'

const props = defineProps<{
  messages: Message[]
  currentUserId: number
  loading: boolean
}>()

const emit = defineEmits<{
  (e: "loadMore"): void
  (e: "contextMenu", payload: { message: Message; event: MouseEvent }): void
  (e: "reactionToggle", messageId: number, emoji: string): void
}>()

const scrollContainer = ref<HTMLElement | null>(null)
const sentinelRef = ref<HTMLElement | null>(null)
const isUserScrolledUp = ref(false)
let observer: IntersectionObserver | null = null

function formatDate(dateStr: string) {
  const d = new Date(dateStr)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) return 'Today'
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (d.toDateString() === yesterday.toDateString()) return 'Yesterday'
  return d.toLocaleDateString()
}

const groupedMessages = computed(() => {
  const groups: { date: string; messages: Message[] }[] = []
  let currentDate = ''
  for (const msg of props.messages) {
    const date = formatDate(msg.createdAt)
    if (date !== currentDate) {
      currentDate = date
      groups.push({ date, messages: [msg] })
    } else {
      groups[groups.length - 1].messages.push(msg)
    }
  }
  return groups
})

function scrollToBottom(smooth = true) {
  if (!scrollContainer.value) return
  scrollContainer.value.scrollTo({
    top: scrollContainer.value.scrollHeight,
    behavior: smooth ? 'smooth' : 'instant'
  })
}

function onScroll() {
  if (!scrollContainer.value) return
  const el = scrollContainer.value
  isUserScrolledUp.value = el.scrollHeight - el.scrollTop - el.clientHeight > 100
}

watch(() => props.messages.length, (newLen, oldLen) => {
  if (!isUserScrolledUp.value || (oldLen === 0 && newLen > 0)) {
    nextTick(() => scrollToBottom(false))
  }
})

onMounted(() => {
  if (sentinelRef.value) {
    observer = new IntersectionObserver((entries) => {
      if (entries[0].isIntersecting && !props.loading) {
        emit('loadMore')
      }
    }, { root: scrollContainer.value, threshold: 0.1 })
    observer.observe(sentinelRef.value)
  }
})

onBeforeUnmount(() => {
  observer?.disconnect()
})

function onBubbleContextMenu(message: Message, payload: { messageId: number; x: number; y: number }) {
  emit('contextMenu', { message, event: { clientX: payload.x, clientY: payload.y } as MouseEvent })
}
</script>

<template>
  <div ref="scrollContainer" class="message-list" @scroll="onScroll">
    <div ref="sentinelRef" class="load-sentinel">
      <div v-if="loading" class="loading-indicator">Loading messages...</div>
    </div>
    <div v-for="group in groupedMessages" :key="group.date" class="message-group">
      <div class="date-separator">
        <span class="date-label">{{ group.date }}</span>
      </div>
      <MessageBubble
        v-for="msg in group.messages"
        :key="msg.id || msg.clientMsgId"
        :message="msg"
        :is-own="msg.fromUserId === currentUserId"
        :current-user-id="currentUserId"
        @context-menu="(p) => onBubbleContextMenu(msg, p)"
        @reaction-toggle="(id, emoji) => emit('reactionToggle', id, emoji)"
      />
    </div>
    <div v-if="messages.length === 0 && !loading" class="empty-messages">
      <p>No messages yet</p>
      <p class="sub">Send a message to start the conversation</p>
    </div>
  </div>
</template>

<style scoped>
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.load-sentinel {
  height: 1px;
  width: 100%;
}
.loading-indicator {
  text-align: center;
  padding: 12px;
  font-size: 12px;
  color: var(--text-muted);
}
.message-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.date-separator {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12px 0;
}
.date-label {
  font-size: 11px;
  color: var(--text-muted);
  background: var(--bg-secondary);
  padding: 4px 12px;
  border-radius: 10px;
  border: 1px solid var(--border-color);
}
.empty-messages {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
}
.empty-messages .sub {
  font-size: 13px;
  color: var(--text-muted);
  margin-top: 4px;
}
</style>
