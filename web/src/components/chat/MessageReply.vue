<script setup lang="ts">
const props = defineProps<{
  replyToId?: number
  replyToContent?: string
  replyToUsername?: string
}>()
</script>

<template>
  <div class="message-reply-preview">
    <div class="reply-bar"></div>
    <div class="reply-info">
      <span class="reply-author">{{ replyToUsername || 'Message' }}</span>
      <span class="reply-text">{{ replyToContent || '' }}</span>
    </div>
  </div>
</template>

<style scoped>
.message-reply-preview {
  display: flex;
  align-items: stretch;
  gap: 8px;
  padding: 6px 10px;
  margin-bottom: 6px;
  background: rgba(0, 240, 255, 0.04);
  border-radius: 6px;
  border: 1px solid rgba(0, 240, 255, 0.08);
}
.reply-bar {
  width: 3px;
  background: var(--accent-cyan);
  border-radius: 2px;
  flex-shrink: 0;
}
.reply-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.reply-author {
  font-size: 11px;
  font-weight: 600;
  color: var(--accent-cyan);
}
.reply-text {
  font-size: 12px;
  color: var(--text-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 200px;
}
</style>
