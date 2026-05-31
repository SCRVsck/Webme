import { useAuthStore } from '../stores/auth'
import { wsClient } from './wsClient'

type CallType = 'voice' | 'video'

interface CallCallbacks {
  onRemoteStream?: (stream: MediaStream) => void
  onCallEnded?: () => void
  onCallRejected?: () => void
  onIncomingCall?: (callerId: number, callerName: string, callType: CallType, offer: RTCSessionDescriptionInit) => void
}

class CallService {
  private peerConnection: RTCPeerConnection | null = null
  private localStream: MediaStream | null = null
  private remoteStream: MediaStream | null = null
  private screenStream: MediaStream | null = null
  private callType: CallType = 'voice'
  private callbacks: CallCallbacks = {}
  private pendingOffer: RTCSessionDescriptionInit | null = null
  private pendingCallerId: number | null = null
  private pendingCallerName: string = ''
  private pendingCallType: CallType = 'voice'
  private peerUserId: number | null = null
  private callId: string | null = null

  private readonly iceServers: RTCConfiguration = {
    iceServers: [{ urls: 'stun:stun.l.google.com:19302' }]
  }

  constructor() {
    this.handleWsEvents()
  }

  private handleWsEvents() {
    wsClient.on('call', (data: any) => {
      if (data.type === 'offer') {
        const auth = useAuthStore()
        if (data.callerId === auth.userId) return
        this.pendingOffer = data.sdp
        this.pendingCallerId = data.callerId
        this.pendingCallerName = '用户 ' + data.callerId
        this.pendingCallType = data.callType || 'voice'
        this.callId = data.callId || null
        this.callbacks.onIncomingCall?.(data.callerId, this.pendingCallerName, this.pendingCallType, data.sdp)
      } else if (data.type === 'answer') {
        this.handleAnswer(data.sdp)
      } else if (data.type === 'ice-candidate') {
        this.handleIceCandidate(data.candidate)
      } else if (data.type === 'end') {
        this.callbacks.onCallEnded?.()
        this.cleanup()
      } else if (data.type === 'reject') {
        this.callbacks.onCallRejected?.()
        this.cleanup()
      }
    })
  }

  getPendingCall() {
    if (!this.pendingOffer) return null
    return { callerId: this.pendingCallerId, callerName: this.pendingCallerName, callType: this.pendingCallType }
  }

  createPeerConnection(): RTCPeerConnection {
    this.peerConnection = new RTCPeerConnection(this.iceServers)

    this.remoteStream = new MediaStream()
    this.peerConnection.ontrack = (event) => {
      event.streams[0].getTracks().forEach(track => this.remoteStream!.addTrack(track))
      this.callbacks.onRemoteStream?.(this.remoteStream!)
    }

    this.peerConnection.onicecandidate = (event) => {
      if (event.candidate && this.peerUserId) {
        wsClient.send('/app/call/ice-candidate', {
          targetUserId: this.peerUserId,
          callId: this.callId,
          candidate: event.candidate
        })
      }
    }

    return this.peerConnection
  }

  async initiateCall(calleeId: number, callType: CallType) {
    this.callType = callType
    this.peerUserId = calleeId
    const constraints: MediaStreamConstraints = {
      audio: true,
      video: callType === 'video'
    }
    try {
      this.localStream = await navigator.mediaDevices.getUserMedia(constraints)
    } catch (err: any) {
      if (err.name === 'NotAllowedError') {
        console.error('[CallService] getUserMedia denied: user blocked camera/microphone permission')
      } else if (err.name === 'NotFoundError') {
        console.error('[CallService] getUserMedia failed: no camera or microphone found')
      } else if (err.name === 'NotReadableError') {
        console.error('[CallService] getUserMedia failed: device is already in use or hardware error')
      } else if (err.name === 'OverconstrainedError') {
        console.error('[CallService] getUserMedia failed: constraints cannot be satisfied', err.constraint)
      } else {
        console.error('[CallService] getUserMedia failed:', err.name, err.message)
      }
      throw err
    }
    const pc = this.createPeerConnection()
    this.localStream.getTracks().forEach(track => pc.addTrack(track, this.localStream!))

    const offer = await pc.createOffer()
    await pc.setLocalDescription(offer)

    const auth = useAuthStore()
    this.callId = crypto.randomUUID()
    console.log('[CallService] Sending offer to callee', calleeId);
    wsClient.send('/app/call/offer', {
      calleeId,
      callType,
      sdp: offer,
      callerId: auth.userId,
      callId: this.callId
    })
  }

  getLocalStream(): MediaStream | null { return this.localStream }

  async acceptPendingCall() {
    if (!this.pendingOffer) return
    this.callType = this.pendingCallType
    this.peerUserId = this.pendingCallerId
    // Get local media for callee — must throw on failure so caller knows to stop waiting
    try {
      this.localStream = await navigator.mediaDevices.getUserMedia({ audio: true, video: this.callType === 'video' })
    } catch (err: any) {
      if (err.name === 'NotAllowedError') {
        console.error('[CallService] getUserMedia denied: user blocked camera/microphone permission')
      } else if (err.name === 'NotFoundError') {
        console.error('[CallService] getUserMedia failed: no camera or microphone found')
      } else if (err.name === 'NotReadableError') {
        console.error('[CallService] getUserMedia failed: device is already in use or hardware error')
      } else if (err.name === 'OverconstrainedError') {
        console.error('[CallService] getUserMedia failed: constraints cannot be satisfied', err.constraint)
      } else {
        console.error('[CallService] getUserMedia failed:', err.name, err.message)
      }
      throw err
    }
    const pc = this.createPeerConnection()
    await pc.setRemoteDescription(new RTCSessionDescription(this.pendingOffer))
    this.localStream.getTracks().forEach(track => pc.addTrack(track, this.localStream!))
    const answer = await pc.createAnswer()
    await pc.setLocalDescription(answer)
    wsClient.send('/app/call/answer', {
      callerId: this.pendingCallerId,
      callId: this.callId,
      sdp: answer
    })
    this.pendingOffer = null
  }

  rejectPendingCall() {
    if (!this.pendingOffer) return
    wsClient.send('/app/call/reject', { callerId: this.pendingCallerId, callId: this.callId })
    this.pendingOffer = null
  }

  async handleAnswer(answer: RTCSessionDescriptionInit) {
    if (!this.peerConnection) return
    await this.peerConnection.setRemoteDescription(new RTCSessionDescription(answer))
  }

  async handleIceCandidate(candidate: RTCIceCandidateInit) {
    if (!this.peerConnection) return
    await this.peerConnection.addIceCandidate(new RTCIceCandidate(candidate))
  }

  endCall() {
    if (this.peerUserId) {
      wsClient.send('/app/call/end', { targetUserId: this.peerUserId, callId: this.callId })
    }
    this.cleanup()
  }

  toggleMute(): boolean {
    if (!this.localStream) return false
    const audioTrack = this.localStream.getAudioTracks()[0]
    if (audioTrack) { audioTrack.enabled = !audioTrack.enabled; return !audioTrack.enabled }
    return false
  }

  toggleVideo(): boolean {
    if (!this.localStream) return false
    const videoTrack = this.localStream.getVideoTracks()[0]
    if (videoTrack) { videoTrack.enabled = !videoTrack.enabled; return !videoTrack.enabled }
    return false
  }

  async toggleScreenShare(): Promise<MediaStream | null> {
    if (this.screenStream) {
      this.screenStream.getTracks().forEach(t => t.stop())
      this.screenStream = null
      if (this.localStream && this.peerConnection) {
        const videoTrack = this.localStream.getVideoTracks()[0]
        const sender = this.peerConnection.getSenders().find(s => s.track?.kind === 'video')
        if (sender && videoTrack) await sender.replaceTrack(videoTrack)
      }
      return null
    }
    try {
      this.screenStream = await navigator.mediaDevices.getDisplayMedia({ video: true })
      const screenTrack = this.screenStream.getVideoTracks()[0]
      const sender = this.peerConnection?.getSenders().find(s => s.track?.kind === 'video')
      if (sender) await sender.replaceTrack(screenTrack)
      screenTrack.onended = () => this.toggleScreenShare()
      return this.screenStream
    } catch { return null }
  }

  setCallbacks(callbacks: CallCallbacks) { this.callbacks = { ...this.callbacks, ...callbacks } }

  private cleanup() {
    this.localStream?.getTracks().forEach(t => t.stop())
    this.screenStream?.getTracks().forEach(t => t.stop())
    this.peerConnection?.close()
    this.localStream = null
    this.remoteStream = null
    this.screenStream = null
    this.peerConnection = null
    this.pendingOffer = null
    this.peerUserId = null
    this.callId = null
  }
}

export const callService = new CallService()
