export interface User {
  id: number
  username: string
  role: 'USER' | 'ADMIN'
  avatarUrl?: string
  bio?: string
  statusMessage?: string
  createdAt: string
}

export interface UserProfile extends User {
  friendCount: number
  groupCount: number
  messageCount: number
  isOnline: boolean
  isFriend: boolean
}
