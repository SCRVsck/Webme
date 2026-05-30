<script setup lang="ts">
import type { Conversation } from "../../types"
const props = defineProps<{ conversation: Conversation; active: boolean }>()
const emit = defineEmits<{
  (e: 'select', ...args: any[]): void
}>()

function formatTime(time?: string) {
  if (!time) return ""
  const d = new Date(time)
  const now = new Date()
  if (d.toDateString() === now.toDateString()) return d.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })
  return d.toLocaleDateString()
}
</script>

<template>
  <div class="conversation-item" :class="{ active: props.active }" @click="emit('select', props.conversation.id)">
    <div class="conv-avatar">
      <div class="avatar-circle" :class="{ online: props.conversation.isOnline }">
        {{ props.conversation.name?.charAt(0)?.toUpperCase() || "?" }}
      </div>
      <span v-if="props.conversation.isOnline" class="online-dot"></span>
    </div>
    <div class="conv-info">
      <div class="conv-header">
        <span class="conv-name">{{ props.conversation.name }}</span>
        <span class="conv-time">{{ formatTime(props.conversation.lastMessageTime) }}</span>
      </div>
      <div class="conv-preview">
        <span class="last-msg">{{ props.conversation.lastMessage || "No messages yet" }}</span>
        <span v-if="props.conversation.unreadCount > 0" class="unread-badge">{{ props.conversation.unreadCount > 99 ? "99+" : props.conversation.unreadCount }}</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
.conversation-item { display: flex; align-items: center; gap: 12px; padding: 12px; border-radius: 8px; cursor: pointer; transition: background 0.15s; position: relative; }
.conversation-item:hover { background: var(--surface-hover); }
.conversation-item.active { background: var(--surface-active); }
.conversation-item.active::before { content: ""; position: absolute; left: 0; top: 50%; transform: translateY(-50%); width: 3px; height: 60%; background: var(--accent-cyan); border-radius: 0 2px 2px 0; }
.conv-avatar { position: relative; flex-shrink: 0; }
.avatar-circle { width: 44px; height: 44px; border-radius: 50%; background: var(--bg-tertiary); border: 2px solid var(--border-color); display: flex; align-items: center; justify-content: center; font-size: 16px; font-weight: 600; color: var(--text-secondary); transition: border-color 0.2s; }
.avatar-circle.online { border-color: var(--accent-cyan); }
.online-dot { position: absolute; bottom: 0; right: 0; width: 10px; height: 10px; background: var(--color-success); border: 2px solid var(--bg-secondary); border-radius: 50%; }
.conv-info { flex: 1; min-width: 0; }
.conv-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.conv-name { font-size: 14px; font-weight: 500; color: var(--text-primary); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.conv-time { font-size: 11px; color: var(--text-muted); flex-shrink: 0; margin-left: 8px; }
.conv-preview { display: flex; align-items: center; justify-content: space-between; gap: 8px; }
.last-msg { font-size: 13px; color: var(--text-muted); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; flex: 1; }
.unread-badge { background: var(--accent-cyan); color: var(--bg-primary); font-size: 11px; font-weight: 600; padding: 2px 6px; border-radius: 10px; flex-shrink: 0; min-width: 18px; text-align: center; }
</style>
