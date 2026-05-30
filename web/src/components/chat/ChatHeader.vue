<script setup lang="ts">
const props = defineProps<{ name: string; isOnline?: boolean; isGroup?: boolean; memberCount?: number }>()
const emit = defineEmits<{
  (e: 'call'): void
  (e: 'videoCall'): void
  (e: 'search'): void
  (e: 'pins'): void
}>()
</script>

<template>
  <div class="chat-header glass-panel">
    <div class="header-info">
      <h3 class="header-name">{{ props.name }}</h3>
      <span class="header-status">
        <template v-if="props.isGroup">{{ props.memberCount || 0 }} members</template>
        <template v-else>{{ props.isOnline ? "Online" : "Offline" }}</template>
      </span>
    </div>
    <div class="header-actions">
      <button class="action-btn" title="语音通话" @click="emit('call')">📞</button>
      <button class="action-btn" title="视频通话" @click="emit('videoCall')">📹</button>
      <button class="action-btn" title="搜索" @click="emit('search')">🔍</button>
      <button class="action-btn" title="置顶消息" @click="emit('pins')">📌</button>
    </div>
  </div>
</template>

<style scoped>
.chat-header { display:flex;align-items:center;justify-content:space-between;padding:12px 20px;border-bottom:1px solid var(--border-color);background:var(--bg-secondary);flex-shrink:0; }
.header-info { display:flex;flex-direction:column;gap:2px; }
.header-name { font-size:16px;font-weight:600;color:var(--text-primary); }
.header-status { font-size:12px;color:var(--text-muted); }
.header-actions { display:flex;gap:4px; }
.action-btn { background:none;border:none;padding:8px;border-radius:6px;cursor:pointer;font-size:18px;transition:background 0.15s; }
.action-btn:hover { background:var(--surface-hover); }
</style>