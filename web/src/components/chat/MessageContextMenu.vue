<script setup lang="ts">
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'
import { gsap } from 'gsap'

const props = defineProps<{
  visible: boolean
  x: number
  y: number
  isOwn: boolean
}>()

const emit = defineEmits<{
  (e: "reply"): void
  (e: "copy"): void
  (e: "forward"): void
  (e: "edit"): void
  (e: "delete"): void
  (e: "pin"): void
  (e: "react", emoji: string): void
  (e: "close"): void
}>()

const menuRef = ref<HTMLElement | null>(null)

function onClickOutside(e: MouseEvent) {
  if (menuRef.value && !menuRef.value.contains(e.target as Node)) {
    emit('close')
  }
}

watch(() => props.visible, (val) => {
  if (val) {
    document.addEventListener('click', onClickOutside)
    if (menuRef.value) {
      gsap.from(menuRef.value, { opacity: 0, y: -8, duration: 0.2, ease: 'power2.out' })
    }
  } else {
    document.removeEventListener('click', onClickOutside)
  }
})

onBeforeUnmount(() => document.removeEventListener('click', onClickOutside))

const quickEmojis = ['👍', '❤️', '😂', '😮', '😢']
const showEmojis = ref(false)

function handleAction(action: string) {
  if (action === 'react') {
    showEmojis.value = !showEmojis.value
    return
  }
  emit(action as any)
  emit('close')
}

function pickEmoji(emoji: string) {
  emit('react', emoji)
  emit('close')
}
</script>

<template>
  <Teleport to="body">
    <div
      v-if="visible"
      ref="menuRef"
      class="context-menu glass-panel"
      :style="{ left: x + 'px', top: y + 'px' }"
    >
      <button class="ctx-item" @click="handleAction('reply')">Reply</button>
      <button class="ctx-item" @click="handleAction('copy')">Copy</button>
      <button class="ctx-item" @click="handleAction('forward')">Forward</button>
      <button v-if="isOwn" class="ctx-item" @click="handleAction('edit')">Edit</button>
      <button v-if="isOwn" class="ctx-item ctx-item--danger" @click="handleAction('delete')">Delete</button>
      <div class="ctx-divider"></div>
      <button class="ctx-item" @click="handleAction('pin')">Pin</button>
      <button class="ctx-item" @click="handleAction('react')">React</button>
      <div v-if="showEmojis" class="ctx-emoji-row">
        <button v-for="emoji in quickEmojis" :key="emoji" class="ctx-emoji-btn" @click="pickEmoji(emoji)">{{ emoji }}</button>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.context-menu {
  position: fixed;
  z-index: 10000;
  min-width: 160px;
  padding: 6px;
  border-radius: 10px;
  background: var(--glass-bg);
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  border: var(--glass-border);
  box-shadow: var(--shadow-lg);
}
.ctx-item {
  display: block;
  width: 100%;
  padding: 8px 12px;
  background: transparent;
  border: none;
  border-radius: 6px;
  color: var(--text-primary);
  font-size: 13px;
  font-family: var(--font-family);
  text-align: left;
  cursor: pointer;
  transition: background 0.15s;
}
.ctx-item:hover {
  background: var(--surface-hover);
}
.ctx-item--danger {
  color: var(--color-error);
}
.ctx-item--danger:hover {
  background: rgba(255, 61, 61, 0.1);
}
.ctx-divider {
  height: 1px;
  background: var(--border-color);
  margin: 4px 0;
}
.ctx-emoji-row {
  display: flex;
  gap: 2px;
  padding: 6px 8px 4px;
}
.ctx-emoji-btn {
  width: 28px;
  height: 28px;
  border: none;
  background: transparent;
  border-radius: 6px;
  cursor: pointer;
  font-size: 16px;
  transition: background 0.15s, transform 0.1s;
}
.ctx-emoji-btn:hover {
  background: rgba(0, 240, 255, 0.12);
  transform: scale(1.2);
}
</style>
