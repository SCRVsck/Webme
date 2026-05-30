<script setup lang="ts">
import { ref, watch } from "vue"
import { gsap } from "gsap"
import type { Message } from "../../types"

const props = defineProps<{
  visible: boolean
  messages: Message[]
}>()

const emit = defineEmits<{
  (e: 'close', ...args: any[]): void
}>()

const panelRef = ref<HTMLElement | null>(null)

watch(() => props.visible, (val) => {
  if (val && panelRef.value) {
    gsap.from(panelRef.value, { x: 300, duration: 0.3, ease: "power2.out" })
  }
})

function formatTime(dateStr: string) {
  const d = new Date(dateStr)
  return d.toLocaleDateString() + " " + d.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })
}
</script>

<template>
  <Transition name="pinned-slide">
    <div v-if="visible" ref="panelRef" class="pinned-panel glass-panel">
      <div class="pinned-header">
        <h3 class="pinned-title">置顶消息</h3>
        <button class="pinned-close" @click="emit('close')">×</button>
      </div>
      <div class="pinned-list">
        <div v-for="msg in messages" :key="msg.id" class="pinned-item" @click="emit('scrollTo', msg.id)">
          <div class="pi-content">{{ msg.content }}</div>
          <div class="pi-meta">
            <span class="pi-author">{{ msg.fromUsername }}</span>
            <span class="pi-time">{{ formatTime(msg.createdAt) }}</span>
          </div>
        </div>
        <div v-if="messages.length === 0" class="pinned-empty">暂无置顶消息</div>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.pinned-panel {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  width: 320px;
  z-index: 50;
  display: flex;
  flex-direction: column;
  border-left: 1px solid var(--border-color);
  background: var(--bg-secondary);
}
.pinned-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-color);
}
.pinned-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}
.pinned-close {
  width: 28px;
  height: 28px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  font-size: 20px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.15s;
}
.pinned-close:hover {
  color: var(--text-primary);
}
.pinned-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}
.pinned-item {
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s;
  border: 1px solid transparent;
  margin-bottom: 4px;
}
.pinned-item:hover {
  background: var(--surface-hover);
  border-color: var(--border-color);
}
.pi-content {
  font-size: 13px;
  color: var(--text-primary);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.pi-meta {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
}
.pi-author {
  font-size: 11px;
  color: var(--accent-cyan);
  font-weight: 500;
}
.pi-time {
  font-size: 11px;
  color: var(--text-muted);
}
.pinned-empty {
  text-align: center;
  padding: 32px;
  color: var(--text-muted);
  font-size: 13px;
}
.pinned-slide-enter-active,
.pinned-slide-leave-active {
  transition: transform 0.3s ease;
}
.pinned-slide-enter-from,
.pinned-slide-leave-to {
  transform: translateX(100%);
}
</style>
