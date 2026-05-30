import { useAuthStore } from '../stores/auth'
import { wsClient } from './wsClient'

type CallType = 'voice' | 'video'

interface CallCallbacks {
  onRemoteStream?: (stream: MediaStream) => void
  onCallEnded?: () => void
  onCallRejected?: () => void
}

class CallService {
  private peerConnection: RTCPeerConnection | null = null
  private localStream: MediaStream | null = null
  private remoteStream: MediaStream | null = null
  private screenStream: MediaStream | null = null
  private callType: CallType = 'voice'
  private callbacks: CallCallbacks = {}

  private readonly iceServers: RTCConfiguration = {
    iceServers: [{ urls: 'stun:stun.l.google.com:19302' }]
  }

  constructor() {
    this.handleWsEvents()
  }

  private handleWsEvents() {
    wsClient.on('call', (data: any) => {
      if (data.type === 'offer') this.handleOffer(data.offer)
      else if (data.type === 'answer') this.handleAnswer(data.answer)
      else if (data.type === 'ice-candidate') this.handleIceCandidate(data.candidate)
      else if (data.type === 'end') { this.callbacks.onCallEnded?.(); this.cleanup() }
      else if (data.type === 'reject') { this.callbacks.onCallRejected?.(); this.cleanup() }
    })
  }

  createPeerConnection(): RTCPeerConnection {
    this.peerConnection = new RTCPeerConnection(this.iceServers)

    this.remoteStream = new MediaStream()
    this.peerConnection.ontrack = (event) => {
      event.streams[0].getTracks().forEach(track => this.remoteStream!.addTrack(track))
      this.callbacks.onRemoteStream?.(this.remoteStream!)
    }

    this.peerConnection.onicecandidate = (event) => {
      if (event.candidate) {
        const auth = useAuthStore()
        wsClient.sendCallSignal('/app/call/signal', {
          type: 'ice-candidate',
          candidate: event.candidate,
          senderId: auth.userId
        })
      }
    }

    return this.peerConnection
  }

  async initiateCall(calleeId: number, callType: CallType) {
    this.callType = callType
    const constraints: MediaStreamConstraints = {
      audio: true,
      video: callType === 'video'
    }
    this.localStream = await navigator.mediaDevices.getUserMedia(constraints)
    const pc = this.createPeerConnection()
    this.localStream.getTracks().forEach(track => pc.addTrack(track, this.localStream!))

    const offer = await pc.createOffer()
    await pc.setLocalDescription(offer)

    const auth = useAuthStore()
    wsClient.sendCallSignal('/app/call/signal', {
      type: 'offer',
      offer,
      calleeId,
      senderId: auth.userId,
      callType
    })
  }

  getLocalStream(): MediaStream | null { return this.localStream }

  async handleOffer(offer: RTCSessionDescriptionInit) {
    const pc = this.createPeerConnection()
    await pc.setRemoteDescription(new RTCSessionDescription(offer))
    this.localStream?.getTracks().forEach(track => pc.addTrack(track, this.localStream!))
    const answer = await pc.createAnswer()
    await pc.setLocalDescription(answer)
    const auth = useAuthStore()
    wsClient.sendCallSignal('/app/call/signal', {
      type: 'answer',
      answer,
      senderId: auth.userId
    })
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
    const auth = useAuthStore()
    wsClient.sendCallSignal('/app/call/signal', { type: 'end', senderId: auth.userId })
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

  setCallbacks(callbacks: CallCallbacks) { this.callbacks = callbacks }

  private cleanup() {
    this.localStream?.getTracks().forEach(t => t.stop())
    this.screenStream?.getTracks().forEach(t => t.stop())
    this.peerConnection?.close()
    this.localStream = null
    this.remoteStream = null
    this.screenStream = null
    this.peerConnection = null
  }
}

export const callService = new CallService()
