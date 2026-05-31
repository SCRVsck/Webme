<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { gsap } from 'gsap'
import DOMPurify from 'dompurify'
import type { Message } from '../../types'
import MessageReply from './MessageReply.vue'
import MessageReactions from './MessageReactions.vue'
import VoiceMessage from './VoiceMessage.vue'

const props = defineProps<{
  message: Message
  isOwn: boolean
  isNew?: boolean
  currentUserId: number
}>()

const emit = defineEmits<{
  (e: "contextMenu", payload: { messageId: number; x: number; y: number }): void
  (e: "reactionToggle", messageId: number, emoji: string): void
}>()

const bubbleRef = ref<HTMLElement | null>(null)

const sanitizedContent = computed(() => {
  if (props.message.deletedAt) return ''
  return DOMPurify.sanitize(props.message.content)
})

const isDeleted = computed(() => !!props.message.deletedAt)
const isEdited = computed(() => !!props.message.editedAt)
const isForwarded = computed(() => !!props.message.forwardedFrom)
const hasReply = computed(() => !!props.message.replyToId)
const isVoice = computed(() => props.message.messageType === 'VOICE')

const readStatus = computed(() => {
  if (!props.isOwn) return ''
  const count = props.message.readBy?.length ?? 0
  if (count === 0) return 'Sent'
  return 'Read'
})

function formatTime(dateStr: string) {
  const d = new Date(dateStr)
  return d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
}

function onContextMenu(e: MouseEvent) {
  e.preventDefault()
  emit('contextMenu', { messageId: props.message.id, x: e.clientX, y: e.clientY })
}

onMounted(() => {
  if (bubbleRef.value && props.isNew) {
    gsap.from(bubbleRef.value, { y: 20, opacity: 0, duration: 0.3, ease: 'power2.out' })
  }
})
</script>

<template>
  <div ref="bubbleRef" class="message-bubble" :class="{ 'message-bubble--own': isOwn }" @contextmenu="onContextMenu">
    <MessageReply v-if="hasReply" :reply-to-id="message.replyToId" :reply-to-content="message.replyToContent" :reply-to-username="message.replyToUsername" />
    <div v-if="isForwarded" class="forwarded-label">Forwarded</div>
    <div class="bubble-content">
      <p v-if="isDeleted" class="deleted-text">This message was deleted</p>
      <VoiceMessage v-else-if="isVoice" :src="message.content" :is-own="isOwn" />
      <p v-else class="message-text" v-html="sanitizedContent" />
    </div>
    <div class="bubble-meta">
      <span class="meta-time">{{ formatTime(message.createdAt) }}</span>
      <span v-if="isEdited" class="meta-edited">(edited)</span>
      <span v-if="isOwn" class="meta-status" :class="{ 'status-read': readStatus === 'Read' }">{{ readStatus }}</span>
    </div>
    <MessageReactions :message-id="message.id" :reactions="message.reactions" :current-user-id="currentUserId" @toggle="(emoji: string) => emit('reactionToggle', message.id, emoji)" />
  </div>
</template>

<style scoped>
.message-bubble {
  display: flex;
  flex-direction: column;
  max-width: 65%;
  padding: 10px 14px;
  border-radius: 12px 12px 12px 4px;
  background: var(--bg-tertiary);
  border: 1px solid var(--border-color);
  position: relative;
  word-break: break-word;
}
.message-bubble--own {
  align-self: flex-end;
  background: rgba(0, 240, 255, 0.08);
  border-color: rgba(0, 240, 255, 0.15);
  border-radius: 12px 12px 4px 12px;
}
.forwarded-label {
  font-size: 11px;
  color: var(--text-muted);
  font-style: italic;
  margin-bottom: 4px;
}
.deleted-text {
  font-style: italic;
  color: var(--text-muted);
  font-size: 13px;
}
.message-text {
  font-size: 14px;
  line-height: 1.5;
  color: var(--text-primary);
  margin: 0;
}
.bubble-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 4px;
  font-size: 11px;
  color: var(--text-muted);
  align-self: flex-end;
}
.meta-edited {
  font-style: italic;
}
.status-read {
  color: var(--accent-cyan);
}
</style>
