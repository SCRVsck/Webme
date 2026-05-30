<script setup lang="ts">
const props = defineProps<{
  usernames: string[]
}>()
</script>

<template>
  <div v-if="usernames.length > 0" class="typing-indicator">
    <div class="typing-dots">
      <span class="dot"></span>
      <span class="dot"></span>
      <span class="dot"></span>
    </div>
    <span class="typing-text">
      <template v-if="usernames.length === 1">{{ usernames[0] }} 正在输入...</template>
      <template v-else>{{ usernames.join(', ') }} 正在输入...</template>
    </span>
  </div>
</template>

<style scoped>
.typing-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 20px;
  min-height: 28px;
}
.typing-dots {
  display: flex;
  gap: 3px;
}
.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--accent-cyan);
  animation: typingBounce 1.4s infinite ease-in-out;
}
.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }
.typing-text {
  font-size: 12px;
  color: var(--text-muted);
  font-style: italic;
}
@keyframes typingBounce {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.4; }
  30% { transform: translateY(-4px); opacity: 1; }
}
</style>
