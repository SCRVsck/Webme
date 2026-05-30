export type CallType = "voice" | "video"
export type CallState = "idle" | "ringing" | "connecting" | "connected" | "ended"

export interface CallSignal {
  callId: string
  callType?: CallType
  sdp?: string
  candidate?: RTCIceCandidate
  reason?: string
}
