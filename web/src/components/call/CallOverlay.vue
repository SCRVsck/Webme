<script setup lang="ts">
const props = defineProps<{ visible: boolean; callerName: string; callType: string }>()
const emit = defineEmits<{
  (e: 'accept'): void
  (e: 'reject'): void
}>()
</script>

<template>
  <Transition name="overlay">
    <div v-if="props.visible" class="call-overlay">
      <div class="call-card glass-panel">
        <div class="caller-avatar">
          <div class="avatar-ring"></div>
          <span class="avatar-letter">{{ props.callerName?.charAt(0) || "?" }}</span>
        </div>
        <h3 class="caller-name">{{ props.callerName }}</h3>
        <p class="call-type">Incoming {{ props.callType }} call...</p>
        <div class="call-actions">
          <button class="btn-reject" @click="emit('reject')">✖</button>
          <button class="btn-accept" @click="emit('accept')">✆</button>
        </div>
      </div>
    </div>
  </Transition>
</template>

<style scoped>
.call-overlay { position:fixed;top:0;left:0;right:0;bottom:0;background:rgba(0,0,0,0.7);backdrop-filter:blur(8px);display:flex;align-items:center;justify-content:center;z-index:1000; }
.call-card { padding:48px;text-align:center;border-radius:12px;min-width:320px; }
.caller-avatar { width:80px;height:80px;border-radius:50%;background:var(--bg-tertiary);border:3px solid var(--accent-cyan);display:flex;align-items:center;justify-content:center;margin:0 auto 20px;position:relative;animation:pulse-ring 2s infinite; }
@keyframes pulse-ring { 0%{box-shadow:0 0 0 0 rgba(0,240,255,0.4)} 70%{box-shadow:0 0 0 20px rgba(0,240,255,0)} 100%{box-shadow:0 0 0 0 rgba(0,240,255,0)} }
.avatar-letter { font-size:32px;font-weight:700;color:var(--accent-cyan); }
.caller-name { font-size:20px;font-weight:600;color:var(--text-primary);margin-bottom:8px; }
.call-type { font-size:14px;color:var(--text-secondary);margin-bottom:32px; }
.call-actions { display:flex;gap:32px;justify-content:center; }
.btn-reject,.btn-accept { width:56px;height:56px;border-radius:50%;border:none;cursor:pointer;font-size:24px;transition:transform 0.2s; }
.btn-reject { background:var(--color-error);color:white; }
.btn-accept { background:var(--color-success);color:white; }
.btn-reject:hover,.btn-accept:hover { transform:scale(1.1); }
.overlay-enter-active { transition:all 0.3s ease-out; }
.overlay-leave-active { transition:all 0.2s ease-in; }
.overlay-enter-from,.overlay-leave-to { opacity:0;transform:scale(0.95); }
</style>