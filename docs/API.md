# WebMe v2 API Reference

Base URL: http://localhost:8080
Auth: Bearer JWT token in Authorization header

## Auth

### POST /api/auth/register
Body: { username, password, role? }
Response: { token, userId, username, role }

### POST /api/auth/login
Body: { username, password }
Response: { token, userId, username, role }

## Account

### GET /api/account/profile
Response: { id, username, role, avatarUrl, bio, statusMessage }

### GET /api/account/my-stats
Response: { friendCount, groupCount, sentMessageCount, receivedMessageCount }

### PUT /api/account/password
Body: { currentPassword, newPassword }

## Friends

### GET /api/friends
Response: User[] with isOnline

### GET /api/friends/user-search?keyword=
Response: User[] with relation status

### GET /api/friends/requests/incoming
Response: FriendRequest[]

### POST /api/friends/invite
Body: { peerId?, username? }

### POST /api/friends/requests/accept
Body: { requestId }

## Groups

### GET /api/groups?keyword=
Response: GroupSummaryDto[]

### POST /api/groups
Body: { name, memberIds? }
Response: { id }

### GET /api/groups/{id}/members
Response: GroupMemberViewDto[]

### POST /api/groups/{id}/members
Body: { userId }

### DELETE /api/groups/{id}/members/{userId}

## Messages

### GET /api/messages/private/{userId}?beforeId=&limit=50
Response: ChatMessageResponse[]

### GET /api/messages/group/{groupId}?beforeId=&limit=50
Response: ChatMessageResponse[]

## Files

### POST /api/files/upload
Multipart: file
Response: { id, url, mimeType, size }

### GET /api/files/{id}
Response: File binary with Content-Type

## Moments

### POST /api/moments
Body: { content, images?, privacy? }
Response: { id }

### GET /api/moments/feed?limit=20
Response: Moment[] with likeCount, isLiked, commentCount

### DELETE /api/moments/{id}

### POST /api/moments/{id}/like
Response: { liked: boolean }

### POST /api/moments/{id}/comments
Body: { content, replyToCommentId? }
Response: { id }

### GET /api/moments/{id}/comments
Response: MomentComment[]

## Notifications

### GET /api/notifications?page=0&size=20
Response: Notification[]

### PUT /api/notifications/{id}/read

### PUT /api/notifications/read-all

### GET /api/notifications/unread-count
Response: { count }

## Stickers

### GET /api/stickers/packs
Response: StickerPack[]

### GET /api/stickers/packs/{id}
Response: Sticker[]

## Search

### GET /api/search?q=&type=contacts
Response: User[]

## Users

### GET /api/users
Response: UserInfoDto[] with isOnline

## Admin (requires ADMIN role)

### GET /api/admin/users
### GET /api/admin/groups
### GET /api/admin/dashboard/stats

## WebSocket (STOMP over SockJS)

Endpoint: /ws
Auth: Authorization header with Bearer token

### Client -> Server
- /app/chat/send { type, content, toUserId?, groupId?, clientMsgId, replyToId?, messageType? }
- /app/typing/ping { chatType, chatId }
- /app/read/mark { chatType, chatId, lastMessageId }
- /app/reaction/add { messageId, emoji }
- /app/reaction/remove { messageId, emoji }
- /app/call/offer { calleeId, callType, sdp, callId }
- /app/call/answer { callerId, callId, sdp }
- /app/call/ice-candidate { targetUserId, callId, candidate }
- /app/call/end { targetUserId, callId }
- /app/call/reject { callerId, callId }

### Server -> Client
- /topic/priv.{userId} - Private message delivery
- /topic/privack.{userId} - Message ACK { clientMsgId, serverMsgId }
- /topic/group.{groupId} - Group message
- /topic/typing.{userId} - Typing { chatType, chatId, userId }
- /topic/read.{userId} - Read receipt { chatType, chatId, readByUserId }
- /topic/reaction.{userId} - Reaction { messageId, emoji, action, userId }
- /topic/notification.{userId} - Notification push
- /topic/call.{userId} - Call signaling { type, callId, sdp?, candidate? }
- /topic/presence - Presence { userId, online }
