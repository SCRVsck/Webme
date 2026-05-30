<script setup lang="ts">
import { ref, watch, nextTick } from 'vue'
import type { Message } from '../../types'

const props = defineProps<{
  replyTo: Message | null
}>()

const emit = defineEmits<{
  (e: "send", content: string, replyToId?: number): void
  (e: "typing"): void
  (e: "cancelReply"): void
  (e: "fileSelect", file: File): void
}>()

const inputRef = ref<HTMLTextAreaElement | null>(null)
const content = ref('')
const fileInputRef = ref<HTMLInputElement | null>(null)
let typingTimeout: ReturnType<typeof setTimeout> | null = null

function autoGrow() {
  const el = inputRef.value
  if (!el) return
  el.style.height = 'auto'
  el.style.height = Math.min(el.scrollHeight, 5 * 24) + 'px'
}

function onInput() {
  autoGrow()
  if (typingTimeout) clearTimeout(typingTimeout)
  typingTimeout = setTimeout(() => {
    typingTimeout = null
  }, 2000)
  emit('typing')
}

function onKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter' && !e.shiftKey) {
    e.preventDefault()
    sendMessage()
  }
}

function sendMessage() {
  const text = content.value.trim()
  if (!text) return
  emit('send', text, props.replyTo?.id)
  content.value = ''
  nextTick(() => {
    if (inputRef.value) inputRef.value.style.height = 'auto'
  })
}

function triggerFileInput() {
  fileInputRef.value?.click()
}

function onFileChange(e: Event) {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) emit('fileSelect', file)
  target.value = ''
}

watch(() => props.replyTo, () => {
  nextTick(() => inputRef.value?.focus())
})
</script>

<template>
  <div class="chat-input-bar">
    <div v-if="replyTo" class="reply-preview">
      <div class="reply-bar"></div>
      <div class="reply-info">
        <span class="reply-author">{{ replyTo.fromUsername || 'Message' }}</span>
        <span class="reply-text">{{ replyTo.content }}</span>
      </div>
      <button class="reply-close" @click="emit('cancelReply')">×</button>
    </div>
    <div class="input-row">
      <button class="attach-btn" @click="triggerFileInput" title="Attach file">📎</button>
      <input ref="fileInputRef" type="file" class="file-input-hidden" @change="onFileChange" />
      <textarea
        ref="inputRef"
        v-model="content"
        class="msg-textarea"
        placeholder="输入消息..."
        rows="1"
        @input="onInput"
        @keydown="onKeydown"
      />
      <button class="send-btn" :disabled="!content.trim()" @click="sendMessage">
        <span class="send-icon">➤</span>
      </button>
    </div>
  </div>
</template>

<style scoped>
.chat-input-bar {
  flex-shrink: 0;
  border-top: 1px solid var(--border-color);
  background: var(--bg-secondary);
  padding: 12px 20px;
}
.reply-preview {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  margin-bottom: 10px;
  background: rgba(0, 240, 255, 0.04);
  border-radius: 8px;
  border: 1px solid rgba(0, 240, 255, 0.1);
}
.reply-bar {
  width: 3px;
  height: 28px;
  background: var(--accent-cyan);
  border-radius: 2px;
  flex-shrink: 0;
}
.reply-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.reply-author {
  font-size: 12px;
  font-weight: 600;
  color: var(--accent-cyan);
}
.reply-text {
  font-size: 12px;
  color: var(--text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.reply-close {
  width: 24px;
  height: 24px;
  border: none;
  background: transparent;
  color: var(--text-muted);
  cursor: pointer;
  font-size: 18px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.15s;
}
.reply-close:hover {
  color: var(--text-primary);
}
.input-row {
  display: flex;
  align-items: flex-end;
  gap: 8px;
}
.attach-btn {
  width: 36px;
  height: 36px;
  border: 1px solid var(--border-color);
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  font-size: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: border-color 0.15s;
  flex-shrink: 0;
}
.attach-btn:hover {
  border-color: var(--accent-cyan);
}
.file-input-hidden {
  display: none;
}
.msg-textarea {
  flex: 1;
  resize: none;
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 8px 12px;
  color: var(--text-primary);
  font-size: 14px;
  font-family: var(--font-family);
  line-height: 24px;
  max-height: 120px;
  transition: border-color 0.2s;
}
.msg-textarea:focus {
  outline: none;
  border-color: var(--accent-cyan);
  box-shadow: 0 0 0 3px rgba(0, 240, 255, 0.08);
}
.msg-textarea::placeholder {
  color: var(--text-muted);
}
.send-btn {
  width: 40px;
  height: 40px;
  border: none;
  background: var(--accent-cyan);
  color: var(--bg-primary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  clip-path: polygon(15% 0%, 100% 0%, 85% 100%, 0% 100%);
  transition: opacity 0.2s;
  flex-shrink: 0;
}
.send-btn:disabled {
  opacity: 0.3;
  cursor: default;
}
.send-btn:not(:disabled):hover {
  opacity: 0.85;
}
.send-icon {
  font-size: 16px;
  margin-left: -2px;
}
</style>
