<script setup lang="ts">
import { ref } from "vue"
import { AkDialog } from "../../design-system"
import { useChatStore } from "../../stores/chat"

const props = defineProps<{
  visible: boolean
  messageId: number
}>()

const emit = defineEmits<{
  (e: 'forward', ...args: any[]): void
}>()

const chatStore = useChatStore()
const searchQuery = ref("")

const filteredConversations = () => {
  const convs = chatStore.conversations
  if (!searchQuery.value) return convs
  return convs.filter(c => c.name.toLowerCase().includes(searchQuery.value.toLowerCase()))
}

function selectTarget(conv: { peerUserId?: number; groupId?: number; type: string }) {
  const id = conv.type === "GROUP" ? conv.groupId : conv.peerUserId
  if (id) emit("forward", id, conv.type as "PRIVATE" | "GROUP")
}
</script>

<template>
  <AkDialog :model-value="visible" title="转发消息" width="420px" @update:model-value="(v: boolean) => { if (!v) emit('close') }">
    <div class="forward-dialog">
      <input v-model="searchQuery" type="text" placeholder="搜索会话..." class="forward-search" />
      <div class="forward-list">
        <div v-for="conv in filteredConversations()" :key="conv.id" class="forward-item" @click="selectTarget(conv)">
          <div class="fi-avatar">{{ conv.name.charAt(0).toUpperCase() }}</div>
          <div class="fi-info">
            <span class="fi-name">{{ conv.name }}</span>
            <span class="fi-type">{{ conv.type === 'GROUP' ? '群组' : '私聊' }}</span>
          </div>
        </div>
        <div v-if="filteredConversations().length === 0" class="forward-empty">未找到会话</div>
      </div>
    </div>
  </AkDialog>
</template>

<style scoped>
.forward-dialog { display: flex; flex-direction: column; gap: 12px; }
.forward-search {
  width: 100%;
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  border-radius: 6px;
  padding: 10px 12px;
  color: var(--text-primary);
  font-size: 13px;
  font-family: var(--font-family);
}
.forward-search:focus { outline: none; border-color: var(--accent-cyan); }
.forward-list { max-height: 300px; overflow-y: auto; display: flex; flex-direction: column; gap: 2px; }
.forward-item {
  display: flex; align-items: center; gap: 12px;
  padding: 10px 12px; border-radius: 8px; cursor: pointer; transition: background 0.15s;
}
.forward-item:hover { background: var(--surface-hover); }
.fi-avatar {
  width: 36px; height: 36px; border-radius: 50%;
  background: var(--bg-tertiary); border: 1px solid var(--border-color);
  display: flex; align-items: center; justify-content: center;
  font-size: 14px; font-weight: 600; color: var(--text-secondary);
}
.fi-info { display: flex; flex-direction: column; }
.fi-name { font-size: 14px; color: var(--text-primary); }
.fi-type { font-size: 11px; color: var(--text-muted); }
.forward-empty { text-align: center; padding: 24px; color: var(--text-muted); font-size: 13px; }
</style>