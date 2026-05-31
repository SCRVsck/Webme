export type ChatType = 'PRIVATE' | 'GROUP'
export type MessageType = 'TEXT' | 'IMAGE' | 'FILE' | 'VOICE' | 'VIDEO' | 'STICKER' | 'SYSTEM'

export interface Message {
  id: number
  type: ChatType
  messageType: MessageType
  fromUserId: number
  fromUsername?: string
  toUserId?: number
  groupId?: number
  content: string
  clientMsgId: string
  replyToId?: number
  replyToContent?: string
  replyToUsername?: string
  forwardedFrom?: number
  editedAt?: string
  deletedAt?: string
  createdAt: string
  reactions: Reaction[]
  readBy: ReadReceipt[]
  isPinned: boolean
}

export interface Reaction {
  emoji: string
  userIds: number[]
  count: number
}

export interface ReadReceipt {
  userId: number
  readAt: string
}

export interface Conversation {
  id: string
  type: ChatType
  name: string
  avatarUrl?: string
  lastMessage?: string
  lastMessageTime?: string
  unreadCount: number
  isOnline?: boolean
  peerUserId?: number
  groupId?: number
  memberCount?: number
}
