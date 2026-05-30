export interface WsTypingPayload {
  chatType: string
  chatId: number
  userId: number
}

export interface WsReadPayload {
  chatType: string
  chatId: number
  messageIds: number[]
  readByUserId: number
}

export interface WsReactionPayload {
  messageId: number
  emoji: string
  action: "add" | "remove"
  userId: number
}

export interface WsPresencePayload {
  userId: number
  online: boolean
}

export interface WsNotificationPayload {
  id: number
  type: string
  title: string
  content: string
  referenceType?: string
  referenceId?: number
  createdAt: string
}
