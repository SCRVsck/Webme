<script setup lang="ts">
const props = defineProps<{ isMuted: boolean; isVideoEnabled: boolean; isScreenSharing: boolean }>()
const emit = defineEmits<{
  (e: 'toggleMute'): void
  (e: 'toggleVideo'): void
  (e: 'toggleScreenShare'): void
  (e: 'endCall'): void
}>()
</script>

<template>
  <div class="call-controls">
    <button class="ctrl-btn" :class="{ active: props.isMuted }" @click="emit('toggleMute')" title="Mute">🎙️</button>
    <button class="ctrl-btn" :class="{ active: !props.isVideoEnabled }" @click="emit('toggleVideo')" title="Video">📷</button>
    <button class="ctrl-btn" :class="{ active: props.isScreenSharing }" @click="emit('toggleScreenShare')" title="Screen Share">💻</button>
    <button class="ctrl-btn end-call" @click="emit('endCall')" title="End Call">📞</button>
  </div>
</template>

<style scoped>
.call-controls { display:flex;gap:16px;justify-content:center;padding:20px; }
.ctrl-btn { width:48px;height:48px;border-radius:50%;border:1px solid var(--border-color);background:var(--bg-tertiary);cursor:pointer;font-size:20px;transition:all 0.2s;display:flex;align-items:center;justify-content:center; }
.ctrl-btn:hover { background:var(--surface-hover);border-color:var(--accent-cyan); }
.ctrl-btn.active { background:rgba(255,102,0,0.2);border-color:var(--accent-orange); }
.ctrl-btn.end-call { background:var(--color-error);border-color:var(--color-error);color:white; }
.ctrl-btn.end-call:hover { opacity:0.8; }
</style>