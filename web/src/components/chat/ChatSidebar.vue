<script setup lang="ts">
import { ref } from "vue"
import ConversationItem from "./ConversationItem.vue"
import type { Conversation } from "../../types"
const props = defineProps<{ conversations: Conversation[]; activeId: string }>()
const emit = defineEmits<{
  (e: 'select', ...args: any[]): void
}>()
const searchQuery = ref("")
const filtered = computed(() => {
  if (!searchQuery.value) return props.conversations
  return props.conversations.filter(c => c.name.toLowerCase().includes(searchQuery.value.toLowerCase()))
})
import { computed } from "vue"
</script>

<template>
  <div class="chat-sidebar glass-panel">
    <div class="sidebar-header">
      <input v-model="searchQuery" type="text" placeholder="搜索会话..." class="search-input" />
    </div>
    <div class="conversation-list">
      <ConversationItem v-for="conv in filtered" :key="conv.id" :conversation="conv" :active="conv.id === props.activeId" @select="emit('select', $event)" />
      <div v-if="filtered.length === 0" class="empty-state">
        <p>暂无会话</p>
        <p class="sub">在通讯录中添加好友开始聊天</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.chat-sidebar { width: 320px; height: 100%; display: flex; flex-direction: column; border-right: 1px solid var(--border-color); background: var(--bg-secondary); flex-shrink: 0; }
.sidebar-header { padding: 16px; border-bottom: 1px solid var(--border-color); }
.search-input { width: 100%; background: var(--bg-input); border: 1px solid var(--border-color); border-radius: 4px; padding: 10px 12px; color: var(--text-primary); font-size: 13px; font-family: var(--font-family); transition: border-color 0.2s; }
.search-input:focus { outline: none; border-color: var(--accent-cyan); box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.08); }
.search-input::placeholder { color: var(--text-muted); }
.conversation-list { flex: 1; overflow-y: auto; padding: 4px; }
.empty-state { text-align: center; padding: 48px 16px; color: var(--text-secondary); }
.empty-state .sub { font-size: 13px; color: var(--text-muted); margin-top: 4px; }
@media (max-width: 768px) { .chat-sidebar { width: 100%; border-right: none; } }
</style>
