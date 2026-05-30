export interface Moment {
  id: number
  userId: number
  username: string
  avatarUrl?: string
  content: string
  images: string[]
  privacy: "PUBLIC" | "FRIENDS" | "PRIVATE"
  likeCount: number
  commentCount: number
  isLiked: boolean
  createdAt: string
}

export interface MomentComment {
  id: number
  momentId: number
  userId: number
  username: string
  avatarUrl?: string
  content: string
  replyToCommentId?: number
  createdAt: string
}
