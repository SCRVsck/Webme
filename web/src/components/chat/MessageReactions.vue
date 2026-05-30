<script setup lang="ts">
import { ref } from 'vue'
import type { Reaction } from '../../types'

const props = defineProps<{
  messageId: number
  reactions: Reaction[]
  currentUserId: number
}>()

const emit = defineEmits<{
  (e: 'toggle', ...args: any[]): void
}>()

const quickEmojis = ['👍', '❤️', '😂', '😮', '😢', '🙏']
const showQuickPicker = ref(false)

function isActive(reaction: Reaction) {
  return reaction.userIds.includes(props.currentUserId)
}

function onToggle(emoji: string) {
  emit('toggle', emoji)
  showQuickPicker.value = false
}
</script>

<template>
  <div class="message-reactions">
    <div v-if="reactions.length > 0" class="reaction-list">
      <button
        v-for="r in reactions"
        :key="r.emoji"
        class="reaction-chip"
        :class="{ active: isActive(r) }"
        @click="onToggle(r.emoji)"
      >
        <span class="chip-emoji">{{ r.emoji }}</span>
        <span class="chip-count">{{ r.count }}</span>
      </button>
    </div>
    <div class="add-reaction">
      <button class="reaction-add-btn" @click="showQuickPicker = !showQuickPicker">+</button>
      <div v-if="showQuickPicker" class="quick-picker">
        <button v-for="emoji in quickEmojis" :key="emoji" class="quick-emoji" @click="onToggle(emoji)">{{ emoji }}</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.message-reactions {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 4px;
  flex-wrap: wrap;
}
.reaction-list {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}
.reaction-chip {
  display: inline-flex;
  align-items: center;
  gap: 3px;
  padding: 2px 8px;
  border-radius: 12px;
  background: rgba(0, 240, 255, 0.06);
  border: 1px solid rgba(0, 240, 255, 0.1);
  cursor: pointer;
  transition: all 0.15s;
  font-size: 12px;
  color: var(--text-secondary);
}
.reaction-chip:hover {
  background: rgba(0, 240, 255, 0.12);
}
.reaction-chip.active {
  border-color: var(--accent-cyan);
  background: rgba(0, 240, 255, 0.15);
}
.chip-emoji {
  font-size: 14px;
}
.chip-count {
  font-size: 11px;
}
.add-reaction {
  position: relative;
}
.reaction-add-btn {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 1px solid var(--border-color);
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  transition: all 0.15s;
}
.reaction-add-btn:hover {
  border-color: var(--accent-cyan);
  color: var(--accent-cyan);
}
.quick-picker {
  position: absolute;
  bottom: 28px;
  left: 0;
  display: flex;
  gap: 2px;
  padding: 6px 8px;
  background: var(--bg-panel);
  backdrop-filter: blur(12px);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  z-index: 20;
}
.quick-emoji {
  width: 30px;
  height: 30px;
  border: none;
  background: transparent;
  border-radius: 6px;
  cursor: pointer;
  font-size: 18px;
  transition: background 0.15s, transform 0.1s;
}
.quick-emoji:hover {
  background: rgba(0, 240, 255, 0.12);
  transform: scale(1.2);
}
</style>
