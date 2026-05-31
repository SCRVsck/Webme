import { ref, onUnmounted } from 'vue'
import { callService } from '../services/callService'

export type CallState = 'idle' | 'ringing' | 'connecting' | 'connected' | 'ended'
export type CallType = 'voice' | 'video'

export function useWebRTC() {
  const callState = ref<CallState>('idle')
  const localStream = ref<MediaStream | null>(null)
  const remoteStream = ref<MediaStream | null>(null)
  const callType = ref<CallType>('voice')
  const callDuration = ref(0)
  const isMuted = ref(false)
  const isVideoEnabled = ref(true)
  const isScreenSharing = ref(false)

  let durationTimer: ReturnType<typeof setInterval> | null = null

  function startTimer() {
    callDuration.value = 0
    durationTimer = setInterval(() => { callDuration.value++ }, 1000)
  }

  function stopTimer() {
    if (durationTimer) { clearInterval(durationTimer); durationTimer = null }
  }

  callService.setCallbacks({
    onRemoteStream(stream) {
      remoteStream.value = stream
      callState.value = 'connected'
      startTimer()
    },
    onCallEnded() {
      callState.value = 'ended'
      stopTimer()
    },
    onCallRejected() {
      callState.value = 'ended'
      stopTimer()
    }
  })

  async function call(calleeId: number, type: CallType) {
    callType.value = type
    callState.value = 'ringing'
    isVideoEnabled.value = type === 'video'
    await callService.initiateCall(calleeId, type)
    localStream.value = callService.getLocalStream()
  }

  async function answer() {
    callState.value = 'connecting'
    await callService.acceptPendingCall()
    localStream.value = callService.getLocalStream()
  }

  function reject() {
    callService.endCall()
    callState.value = 'ended'
  }

  function end() {
    callService.endCall()
    callState.value = 'ended'
    stopTimer()
  }

  function toggleMute() { isMuted.value = callService.toggleMute() }
  function toggleVideo() { isVideoEnabled.value = !callService.toggleVideo() }
  async function toggleScreenShare() {
    const stream = await callService.toggleScreenShare()
    isScreenSharing.value = !!stream
  }

  onUnmounted(() => { stopTimer(); callService.endCall() })

  return {
    callState, localStream, remoteStream, callType, callDuration,
    isMuted, isVideoEnabled, isScreenSharing,
    call, answer, reject, end, toggleMute, toggleVideo, toggleScreenShare
  }
}
