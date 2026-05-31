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
const isPrependingOlder = ref(false)
let lastFirstMsgId: string | number | undefined = undefined
let observer: IntersectionObserver | null = null
const animatedMsgIds = new Set<string | number>()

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

const msgKey = (m: Message) => m.id || m.clientMsgId

const visibleMsgIds = computed(() => props.messages.map(m => msgKey(m)).filter(id => id != null))

function scrollToBottom(smooth = true) {
  if (!scrollContainer.value) return
  scrollContainer.value.scrollTo({
    top: scrollContainer.value.scrollHeight,
    behavior: smooth ? 'smooth' : 'instant'
  })
}

watch(isPrependingOlder, (val) => {
  if (!val || !scrollContainer.value) return
  const el = scrollContainer.value
  const prevHeight = el.scrollHeight
  nextTick(() => {
    const heightDiff = el.scrollHeight - prevHeight
    el.scrollTop += heightDiff
    isPrependingOlder.value = false
  })
})

function onScroll() {
  if (!scrollContainer.value) return
  const el = scrollContainer.value
  isUserScrolledUp.value = el.scrollHeight - el.scrollTop - el.clientHeight > 100
}

function isMsgNew(m: Message): boolean {
  const key = msgKey(m)
  return key != null && !animatedMsgIds.has(key)
}

watch(() => props.messages.length, (newLen, oldLen) => {
  if (oldLen === 0 && newLen > 0) {
    // Initial load of a conversation: scroll to bottom and mark all as animated
    nextTick(() => scrollToBottom(false))
    for (const m of props.messages) {
      const key = msgKey(m)
      if (key != null) animatedMsgIds.add(key)
    }
    lastFirstMsgId = props.messages.length > 0 ? msgKey(props.messages[0]) : undefined
    return
  }

  // Detect if older messages were prepended (first message changed)
  const curFirstId = props.messages.length > 0 ? msgKey(props.messages[0]) : undefined
  if (curFirstId !== lastFirstMsgId && newLen > oldLen && oldLen > 0) {
    isPrependingOlder.value = true
    // Mark prepended messages as already animated (they are history, not new)
    for (const m of props.messages) {
      const key = msgKey(m)
      if (key != null) animatedMsgIds.add(key)
    }
  }
  lastFirstMsgId = curFirstId

  // New messages appended at the end: scroll to bottom if user is at bottom
  if (!isUserScrolledUp.value && !isPrependingOlder.value) {
    nextTick(() => scrollToBottom())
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
        :is-new="isMsgNew(msg)"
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
