<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from "vue"
import { useRouter } from "vue-router"
import { useAuthStore } from "../stores/auth"
import { useChatStore } from "../stores/chat"
import { useContactsStore } from "../stores/contacts"
import api from "../services/api"
import { wsClient } from "../services/wsClient"
import type { Message, WsTypingPayload, WsReactionPayload, WsReadPayload, WsNotificationPayload } from "../types"
import ChatSidebar from "../components/chat/ChatSidebar.vue"
import ChatHeader from "../components/chat/ChatHeader.vue"
import MessageList from "../components/chat/MessageList.vue"
import ChatInputBar from "../components/chat/ChatInputBar.vue"
import ForwardDialog from "../components/chat/ForwardDialog.vue"
import EditMessageDialog from "../components/chat/EditMessageDialog.vue"
import PinnedMessages from "../components/chat/PinnedMessages.vue"
import TypingIndicator from "../components/chat/TypingIndicator.vue"
import MessageContextMenu from "../components/chat/MessageContextMenu.vue"
import { AkEmojiPicker } from "../design-system"
import AiToolbar from "../components/chat/AiToolbar.vue"
import SmartReply from "../components/chat/SmartReply.vue"
import gsap from "gsap"

const auth = useAuthStore()
const chatStore = useChatStore()
const contactsStore = useContactsStore()
const router = useRouter()

const messagesLoading = ref(false)
const replyTo = ref<Message | null>(null)
const typingUsers = ref<Map<number, string[]>>(new Map())

// Context menu state
const ctxVisible = ref(false)
const ctxX = ref(0)
const ctxY = ref(0)
const ctxIsOwn = ref(false)
const ctxMessage = ref<Message | null>(null)

// Dialog states
const forwardVisible = ref(false)
const forwardMessageId = ref(0)
const editVisible = ref(false)
const editContent = ref("")
const editMessageId = ref(0)
const pinnedVisible = ref(false)
const showEmojiPicker = ref(false)
const showSmartReply = ref(false)
const lastIncomingContent = ref("")
const chatInputBarRef = ref<InstanceType<typeof ChatInputBar> | null>(null)

const activeConv = computed(() =>
  chatStore.conversations.find(c => c.id === chatStore.activeConversationId)
)

const activeMessages = computed(() =>
  chatStore.messagesMap.get(chatStore.activeConversationId) || []
)

const pinnedMessages = computed(() =>
  activeMessages.value.filter(m => m.isPinned)
)

const currentTypingUsers = computed(() => {
  const conv = activeConv.value
  if (!conv) return []
  const key = conv.type === "PRIVATE" ? conv.peerUserId : conv.groupId
  return typingUsers.value.get(key ?? 0) || []
})

function onConversationSelect(id: string) {
  chatStore.setActiveConversation(id)
  loadMessages(id)
  const conv = chatStore.conversations.find(c => c.id === id)
  if (conv) {
    typingUsers.value.delete(conv.peerUserId ?? 0)
    // Subscribe to group topic if this is a group conversation
    if (conv.type === 'GROUP' && conv.groupId) {
      wsClient.subscribeGroup(conv.groupId)
    }
  }
}

async function loadMessages(conversationId: string) {
  const conv = chatStore.conversations.find(c => c.id === conversationId)
  if (!conv) return
  messagesLoading.value = true
  try {
    let res
    if (conv.type === "PRIVATE") {
      res = await api.get("/api/messages/private/" + conv.peerUserId, { params: { limit: 50 } })
    } else {
      res = await api.get("/api/messages/group/" + conv.groupId, { params: { limit: 50 } })
    }
    chatStore.setMessages(conversationId, res.data || [])
    // Send read receipt
    const msgs = res.data as Message[]
    if (msgs.length > 0) {
      const lastId = msgs[msgs.length - 1].id
      wsClient.sendReadReceipt(conv.type, conv.peerUserId || conv.groupId || 0, lastId)
    }
  } catch (e) {
    console.error("Failed to load messages:", e)
  } finally {
    messagesLoading.value = false
  }
}

function sendMessage(content: string, replyToId?: number, messageType: string = "TEXT") {
  const conv = activeConv.value
  if (!conv) return
  const clientMsgId = crypto.randomUUID()
  const payload: Record<string, any> = {
    clientMsgId,
    content,
    type: conv.type,
    toUserId: conv.type === "PRIVATE" ? conv.peerUserId : undefined,
    groupId: conv.type === "GROUP" ? conv.groupId : undefined,
    replyToId: replyToId || undefined,
  }
  wsClient.sendMessage(payload)
  // Optimistic append
  const optimistic: Message = {
    id: 0,
    type: conv.type,
    messageType: messageType as any,
    fromUserId: auth.userId,
    fromUsername: auth.username,
    toUserId: conv.peerUserId,
    groupId: conv.groupId,
    content,
    clientMsgId,
    replyToId,
    createdAt: new Date().toISOString(),
    reactions: [],
    readBy: [],
    isPinned: false,
  }
  chatStore.appendMessage(conv.id, optimistic)
  replyTo.value = null
}

function sendTyping() {
  const conv = activeConv.value
  if (!conv) return
  wsClient.sendTyping(conv.type, conv.peerUserId || conv.groupId || 0)
}

function onContextMenu(payload: { message: Message; event: MouseEvent }) {
  ctxMessage.value = payload.message
  ctxX.value = payload.event.clientX
  ctxY.value = payload.event.clientY
  ctxIsOwn.value = payload.message.fromUserId === auth.userId
  ctxVisible.value = true
}

function onCtxReply() {
  if (ctxMessage.value) replyTo.value = ctxMessage.value
}

function onCtxCopy() {
  if (ctxMessage.value) {
    navigator.clipboard.writeText(ctxMessage.value.content)
  }
}

function onCtxForward() {
  if (ctxMessage.value) {
    forwardMessageId.value = ctxMessage.value.id
    forwardVisible.value = true
  }
}

function onCtxEdit() {
  if (ctxMessage.value) {
    editMessageId.value = ctxMessage.value.id
    editContent.value = ctxMessage.value.content
    editVisible.value = true
  }
}

async function onCtxDelete() {
  if (!ctxMessage.value) return
  try {
    await api.delete("/api/messages/" + ctxMessage.value.id)
  } catch (e) {
    console.error("Failed to delete message:", e)
  }
}

async function onCtxPin() {
  if (!ctxMessage.value) return
  try {
    await api.post("/api/messages/" + ctxMessage.value.id + "/pin")
  } catch (e) {
    console.error("Failed to pin message:", e)
  }
}

function onCtxReact(emoji: string) {
  if (!ctxMessage.value) return
  wsClient.sendReaction(ctxMessage.value.id, emoji, "add")
}

function onReactionToggle(messageId: number, emoji: string) {
  const msgs = activeMessages.value
  const msg = msgs.find(m => m.id === messageId)
  if (!msg) return
  const existing = msg.reactions.find(r => r.emoji === emoji)
  const action = existing && existing.userIds.includes(auth.userId) ? "remove" : "add"
  wsClient.sendReaction(messageId, emoji, action)
}

function onForward(targetId: number, targetType: "PRIVATE" | "GROUP") {
  // Forward is handled by the API; close dialog
  forwardVisible.value = false
}

async function onEditSave(newContent: string) {
  if (!editMessageId.value) return
  try {
    await api.put("/api/messages/" + editMessageId.value, { content: newContent })
  } catch (e) {
    console.error("Failed to edit message:", e)
  }
  editVisible.value = false
}

function scrollToMessage(messageId: number) {
  pinnedVisible.value = false
  // The MessageList could implement scrollToMessage via ref; for now just close panel
}

async function loadMoreHistory() {
  const convId = chatStore.activeConversationId
  const conv = activeConv.value
  if (!conv || messagesLoading.value) return
  const msgs = chatStore.messagesMap.get(convId) || []
  if (msgs.length === 0) return
  const beforeId = msgs[0].id // oldest message ID
  messagesLoading.value = true
  try {
    let res
    if (conv.type === "PRIVATE") {
      res = await api.get("/api/messages/private/" + conv.peerUserId, { params: { beforeId, limit: 50 } })
    } else {
      res = await api.get("/api/messages/group/" + conv.groupId, { params: { beforeId, limit: 50 } })
    }
    const older = res.data || []
    if (older.length > 0) {
      chatStore.setMessages(convId, [...older, ...msgs])
    }
  } catch (e) {
    console.error("Failed to load history:", e)
  } finally {
    messagesLoading.value = false
  }
}

function startVoiceCall() {
  if (!activeConv.value || activeConv.value.type !== "PRIVATE") return
  router.push("/call/" + activeConv.value.peerUserId + "?type=voice")
}

function startVideoCall() {
  if (!activeConv.value || activeConv.value.type !== "PRIVATE") return
  router.push("/call/" + activeConv.value.peerUserId + "?type=video")
}

function toggleSearch() {
  // TODO: implement in-conversation search
  console.log("Search in conversation")
}

function onEmojiSelect(emoji: string) {
  showEmojiPicker.value = false
  chatInputBarRef.value?.appendText(emoji)
}

function handleSmartReplySelect(reply: string) {
  sendMessage(reply)
  showSmartReply.value = false
}

async function onVoiceSend(blob: Blob) {
  const conv = activeConv.value
  if (!conv) return
  try {
    const formData = new FormData()
    formData.append('file', blob, 'voice.webm')
    const res = await api.post('/api/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    const fileUrl = res.data?.url || res.data?.fileUrl || ''
    if (fileUrl) {
      sendMessage(fileUrl, undefined, 'VOICE')
    }
  } catch (e) {
    console.error('Failed to upload voice message:', e)
  }
}

function onFileSelect(file: File) {
  const conv = activeConv.value
  if (!conv) return
  const formData = new FormData()
  formData.append('file', file)
  api.post('/api/messages/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then(res => {
    const fileUrl = res.data?.url || res.data?.fileUrl || ''
    if (fileUrl) sendMessage(fileUrl)
  }).catch(e => console.error('Failed to upload file:', e))
}

// WebSocket handlers
function onWsPriv(data: any) {
  const msg = data as Message
  const convId = msg.type === "PRIVATE"
    ? ["p", Math.min(msg.fromUserId, msg.toUserId!), Math.max(msg.fromUserId, msg.toUserId!)].join("-")
    : "g-" + msg.groupId
  chatStore.appendMessage(convId, msg)

  // Trigger smart reply for incoming messages from other users
  if (msg.fromUserId !== auth.userId) {
    lastIncomingContent.value = msg.content
    showSmartReply.value = true
  }

  // Auto-create conversation if it doesn't exist yet
  const exists = chatStore.conversations.some(c => c.id === convId)
  if (!exists) {
    if (msg.type === "PRIVATE") {
      chatStore.conversations.push({
        id: convId,
        type: "PRIVATE",
        name: msg.fromUsername || "用户 " + msg.fromUserId,
        isOnline: false,
        peerUserId: msg.fromUserId,
        lastMessage: msg.content,
        lastMessageTime: msg.createdAt,
        unreadCount: 1
      })
    } else if (msg.type === "GROUP" && msg.groupId) {
      chatStore.conversations.push({
        id: convId,
        type: "GROUP",
        name: "群组 " + msg.groupId,
        groupId: msg.groupId,
        lastMessage: msg.content,
        lastMessageTime: msg.createdAt,
        unreadCount: 1
      })
    }
  } else {
    // Update last message on existing conversation
    const conv = chatStore.conversations.find(c => c.id === convId)
    if (conv) {
      conv.lastMessage = msg.content
      conv.lastMessageTime = msg.createdAt
      if (convId !== chatStore.activeConversationId) {
        conv.unreadCount = (conv.unreadCount || 0) + 1
      }
    }
  }
}

function onWsTyping(data: WsTypingPayload) {
  const key = data.chatType === "PRIVATE" ? data.userId : data.chatId
  const users = typingUsers.value.get(key) || []
  if (!users.includes("用户 " + data.userId)) {
    users.push("用户 " + data.userId)
    typingUsers.value.set(key, [...users])
  }
  setTimeout(() => {
    const current = typingUsers.value.get(key) || []
    typingUsers.value.set(key, current.filter(u => u !== "用户 " + data.userId))
  }, 3000)
}

function onWsReaction(data: WsReactionPayload) {
  // Find conversation containing this message
  for (const [convId, msgs] of chatStore.messagesMap.entries()) {
    if (msgs.some(m => m.id === data.messageId)) {
      chatStore.updateMessageReaction(convId, data.messageId, data.emoji, data.action, data.userId)
      break
    }
  }
}

function onWsRead(data: WsReadPayload) {
  for (const [convId, msgs] of chatStore.messagesMap.entries()) {
    let changed = false
    for (const msg of msgs) {
      if (data.messageIds.includes(msg.id)) {
        if (!msg.readBy.some(r => r.userId === data.readByUserId)) {
          msg.readBy.push({ userId: data.readByUserId, readAt: new Date().toISOString() })
          changed = true
        }
      }
    }
    // Force Vue reactivity by re-setting the messages array
    if (changed) {
      chatStore.setMessages(convId, [...msgs])
    }
  }
}

function onWsGroup(data: any) {
  // Group messages arrive via /topic/group.{id} and carry same message shape
  onWsPriv(data)
}

function onWsNotification(data: WsNotificationPayload) {
  // Could show toast; for now just log
  console.log("[Notification]", data.title, data.content)
}

onMounted(async () => {
  // Fetch friends and groups, build conversation list
  try {
    const [friendsRes, groupsRes] = await Promise.all([
      api.get("/api/friends"),
      api.get("/api/groups")
    ])
    contactsStore.setFriends(friendsRes.data || [])
    contactsStore.setGroups(groupsRes.data || [])

    // Build conversations from friends + groups
    const convs: any[] = []
    for (const f of friendsRes.data || []) {
      const myId = auth.userId
      convs.push({
        id: "p-" + Math.min(myId, f.id) + "-" + Math.max(myId, f.id),
        type: "PRIVATE",
        name: f.username,
        avatarUrl: f.avatarUrl,
        isOnline: f.isOnline,
        peerUserId: f.id,
        lastMessage: "",
        lastMessageTime: "",
        unreadCount: 0
      })
    }
    for (const g of groupsRes.data || []) {
      convs.push({
        id: "g-" + g.id,
        type: "GROUP",
        name: g.name,
        avatarUrl: g.avatarUrl,
        groupId: g.id,
        memberCount: g.memberCount,
        lastMessage: "",
        lastMessageTime: "",
        unreadCount: 0
      })
    }
    chatStore.setConversations(convs)

    // Subscribe to all group WebSocket topics
    for (const g of groupsRes.data || []) {
      wsClient.subscribeGroup(g.id)
    }

    // If navigated from contacts with activeConversationId, load its messages
    if (chatStore.activeConversationId) {
      loadMessages(chatStore.activeConversationId)
    }

    setTimeout(() => {
      gsap.from('.conversation-item', {
        rotateX: 15,
        z: -50,
        opacity: 0,
        transformPerspective: 600,
        transformOrigin: 'center bottom',
        duration: 0.4,
        stagger: 0.05,
        ease: 'power2.out'
      })
    }, 50)
  } catch (e) {
    console.error("Failed to fetch contacts:", e)
  }

  // Connect WebSocket
  wsClient.connect()
  wsClient.on("priv", onWsPriv)
  wsClient.on("group", onWsGroup)
  wsClient.on("typing", onWsTyping)
  wsClient.on("reaction", onWsReaction)
  wsClient.on("read", onWsRead)
  wsClient.on("notification", onWsNotification)
})

onBeforeUnmount(() => {
  wsClient.off("priv", onWsPriv)
  wsClient.off("group", onWsGroup)
  wsClient.off("typing", onWsTyping)
  wsClient.off("reaction", onWsReaction)
  wsClient.off("read", onWsRead)
  wsClient.off("notification", onWsNotification)
})
</script>

<template>
  <div class="chat-view">
    <ChatSidebar
      :conversations="chatStore.conversations"
      :active-id="chatStore.activeConversationId"
      @select="onConversationSelect"
    />
    <div class="chat-main">
      <template v-if="activeConv">
        <ChatHeader
          :name="activeConv.name"
          :is-online="activeConv.isOnline"
          :is-group="activeConv.type === 'GROUP'"
          :member-count="activeConv.memberCount"
          @call="startVoiceCall"
          @video-call="startVideoCall"
          @search="toggleSearch"
          @pins="pinnedVisible = true"
        />
        <MessageList
          :messages="activeMessages"
          :current-user-id="auth.userId"
          :loading="messagesLoading"
          @load-more="loadMoreHistory"
          @context-menu="onContextMenu"
          @reaction-toggle="onReactionToggle"
        />
        <TypingIndicator :usernames="currentTypingUsers" />
        <AiToolbar
          :selected-message="activeMessages.length ? activeMessages[activeMessages.length - 1]?.content : ''"
          :conversation-messages="activeMessages.map(m => m.content)"
          @insert="(text: string) => sendMessage(text)"
          @summarize="(summary: string) => sendMessage(summary)"
        />
        <SmartReply
          :message-content="lastIncomingContent"
          :visible="showSmartReply"
          @select="handleSmartReplySelect"
          @close="showSmartReply = false"
        />
        <ChatInputBar
          ref="chatInputBarRef"
          :reply-to="replyTo"
          @send="sendMessage"
          @typing="sendTyping"
          @cancel-reply="replyTo = null"
          @emoji-click="showEmojiPicker = !showEmojiPicker"
          @file-select="onFileSelect"
          @voice-send="onVoiceSend"
        />
        <div v-if="showEmojiPicker" class="emoji-picker-overlay" @click.self="showEmojiPicker = false">
          <AkEmojiPicker @select="onEmojiSelect" />
        </div>
      </template>
      <div v-else class="chat-empty">
        <div class="empty-icon">💬</div>
        <h3>选择一个会话</h3>
        <p>选择好友或群组开始聊天</p>
      </div>
    </div>

    <!-- Pinned Messages Panel -->
    <PinnedMessages
      :visible="pinnedVisible"
      :messages="pinnedMessages"
      @close="pinnedVisible = false"
      @scroll-to="scrollToMessage"
    />

    <!-- Context Menu -->
    <MessageContextMenu
      :visible="ctxVisible"
      :x="ctxX"
      :y="ctxY"
      :is-own="ctxIsOwn"
      @reply="onCtxReply"
      @copy="onCtxCopy"
      @forward="onCtxForward"
      @edit="onCtxEdit"
      @delete="onCtxDelete"
      @pin="onCtxPin"
      @react="onCtxReact"
      @close="ctxVisible = false"
    />

    <!-- Forward Dialog -->
    <ForwardDialog
      :visible="forwardVisible"
      :message-id="forwardMessageId"
      @forward="onForward"
      @close="forwardVisible = false"
    />

    <!-- Edit Message Dialog -->
    <EditMessageDialog
      :visible="editVisible"
      :content="editContent"
      @save="onEditSave"
      @close="editVisible = false"
    />
  </div>
</template>

<style scoped>
.chat-view {
  display: flex;
  height: 100%;
  width: 100%;
  position: relative;
}
.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: var(--bg-primary);
  min-width: 0;
  position: relative;
}
.chat-empty {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
}
.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}
.chat-empty h3 {
  margin-bottom: 8px;
  color: var(--text-primary);
}
.chat-empty p {
  font-size: 14px;
  color: var(--text-muted);
}
@media (max-width: 768px) {
  .chat-view {
    flex-direction: column;
  }
}
</style>
