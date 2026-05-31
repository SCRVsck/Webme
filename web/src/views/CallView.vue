<script setup lang="ts">
import { ref, onMounted, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import { useWebRTC } from '../composables/useWebRTC'
import { callService } from '../services/callService'
import CallControls from '../components/call/CallControls.vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const {
  callState, localStream, remoteStream, callType, callDuration,
  isMuted, isVideoEnabled, isScreenSharing,
  call, answer, reject, end, toggleMute, toggleVideo, toggleScreenShare
} = useWebRTC()

const isIncoming = route.query.incoming === 'true'
const calleeId = Number(route.params.id)
const localVideo = ref<HTMLVideoElement | null>(null)
const remoteVideo = ref<HTMLVideoElement | null>(null)
const callView = ref<HTMLElement | null>(null)
const calleeName = ref(route.query.name as string || 'User')

function formatDuration(s: number): string {
  const m = Math.floor(s / 60).toString().padStart(2, '0')
  const sec = (s % 60).toString().padStart(2, '0')
  return m + ':' + sec
}

function handleHangUp() { end(); router.back() }

watch(localStream, async (stream) => {
  if (stream && localVideo.value) {
    await nextTick()
    localVideo.value.srcObject = stream
  }
})

watch(remoteStream, async (stream) => {
  if (stream && remoteVideo.value) {
    await nextTick()
    remoteVideo.value.srcObject = stream
  }
})

// When callState becomes 'connected', video elements are mounted by the template.
// The stream watchers above may have fired before the elements existed, so
// re-assign srcObject now that the elements are in the DOM.
watch(callState, async (state) => {
  if (state !== 'connected') return
  await nextTick()
  if (localStream.value && localVideo.value) {
    localVideo.value.srcObject = localStream.value
  }
  if (remoteStream.value && remoteVideo.value) {
    remoteVideo.value.srcObject = remoteStream.value
  }
})

onMounted(async () => {
  try {
    if (isIncoming) {
      // Callee: accept the pending offer that was stored by callService
      const pending = callService.getPendingCall()
      if (pending) {
        calleeName.value = pending.callerName
        callType.value = pending.callType
      }
      await answer()
    } else {
      // Caller: initiate the call
      const type = (route.query.type as string) === 'video' ? 'video' : 'voice'
      await call(calleeId, type)
    }
  } catch (e) {
    console.error('[CallView] Failed to start call:', e)
    callState.value = 'ended'
  }
})
</script>

<template>
  <div ref="callView" class="call-view">
    <div class="call-bg" />

    <!-- Video call -->
    <template v-if="callType === 'video' && callState === 'connected'">
      <video ref="remoteVideo" class="remote-video" autoplay playsinline />
      <video ref="localVideo" class="local-video" autoplay playsinline muted />
    </template>

    <!-- Voice call -->
    <template v-else-if="callType === 'voice' && callState === 'connected'">
      <div class="voice-call">
        <div class="callee-avatar">{{ calleeName.charAt(0).toUpperCase() }}</div>
        <div class="callee-name">{{ calleeName }}</div>
        <div class="call-timer">{{ formatDuration(callDuration) }}</div>
        <div class="waveform">
          <span v-for="i in 5" :key="i" class="wave-bar" />
        </div>
      </div>
    </template>

    <!-- Ringing / connecting states -->
    <template v-else>
      <div class="call-status">
        <div class="status-avatar">{{ calleeName.charAt(0).toUpperCase() }}</div>
        <div class="status-name">{{ calleeName }}</div>
        <div class="status-text">
          {{ callState === 'idle' ? '正在连接通话...' : callState === 'ringing' ? '呼叫中...' : callState === 'connecting' ? '连接中...' : callState === 'ended' ? '通话结束' : '正在连接通话...' }}
        </div>
        <button v-if="callState === 'ended'" class="back-btn" @click="router.back()">返回</button>
      </div>
    </template>

    <!-- Controls -->
    <div class="controls-bar">
      <CallControls
        :is-muted="isMuted"
        :is-video-enabled="isVideoEnabled"
        :is-screen-sharing="isScreenSharing"
        @toggle-mute="toggleMute"
        @toggle-video="toggleVideo"
        @toggle-screen-share="toggleScreenShare"
        @end-call="handleHangUp"
      />
    </div>
  </div>
</template>

<style scoped>
.call-view { position:relative;width:100%;height:100%;overflow:hidden;background:#000;display:flex;flex-direction:column;align-items:center;justify-content:center; }
.call-bg { position:absolute;inset:0;background:radial-gradient(ellipse at center,rgba(0,240,255,0.05) 0%,#000 70%);pointer-events:none; }
.remote-video { position:absolute;inset:0;width:100%;height:100%;object-fit:cover; }
.local-video { position:absolute;bottom:100px;right:20px;width:160px;height:120px;border-radius:8px;border:2px solid var(--accent-cyan);object-fit:cover;z-index:10;cursor:move; }
.voice-call { display:flex;flex-direction:column;align-items:center;z-index:5; }
.callee-avatar,.status-avatar { width:100px;height:100px;border-radius:50%;background:linear-gradient(135deg,rgba(0,240,255,0.3),rgba(0,240,255,0.1));border:2px solid var(--accent-cyan);display:flex;align-items:center;justify-content:center;font-size:40px;font-weight:700;color:var(--accent-cyan);margin-bottom:16px; }
.callee-name,.status-name { font-size:20px;font-weight:600;color:#fff;margin-bottom:8px; }
.call-timer { font-size:16px;color:var(--text-muted);font-variant-numeric:tabular-nums; }
.waveform { display:flex;gap:4px;margin-top:20px;align-items:end; }
.wave-bar { width:4px;height:20px;background:var(--accent-cyan);border-radius:2px;animation:wave 1.2s ease-in-out infinite; }
.wave-bar:nth-child(2) { animation-delay:0.1s; }
.wave-bar:nth-child(3) { animation-delay:0.2s; }
.wave-bar:nth-child(4) { animation-delay:0.3s; }
.wave-bar:nth-child(5) { animation-delay:0.4s; }
@keyframes wave { 0%,100% { height:8px; } 50% { height:28px; } }
.call-status { display:flex;flex-direction:column;align-items:center;z-index:5; }
.status-text { font-size:14px;color:var(--text-muted); }
.back-btn { margin-top:16px;padding:8px 24px;border-radius:20px;border:1px solid var(--accent-cyan);background:transparent;color:var(--accent-cyan);font-size:14px;cursor:pointer;transition:background 0.2s; }
.back-btn:hover { background:rgba(0,240,255,0.1); }
.controls-bar { position:absolute;bottom:0;left:0;right:0;z-index:20; }
</style>
