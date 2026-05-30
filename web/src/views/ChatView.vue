<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from "vue"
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
import gsap from "gsap"

const auth = useAuthStore()
const chatStore = useChatStore()
const contactsStore = useContactsStore()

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
  }
}

async function loadMessages(conversationId: string) {
  const conv = chatStore.conversations.find(c => c.id === conversationId)
  if (!conv) return
  messagesLoading.value = true
  try {
    const params: Record<string, any> = { limit: 50 }
    if (conv.type === "PRIVATE") {
      params.peerUserId = conv.peerUserId
    } else {
      params.groupId = conv.groupId
    }
    const res = await api.get("/api/messages", { params })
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

function sendMessage(content: string, replyToId?: number) {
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
    messageType: "TEXT",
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

// WebSocket handlers
function onWsPriv(data: any) {
  const msg = data as Message
  const convId = msg.type === "PRIVATE"
    ? ["p", Math.min(msg.fromUserId, msg.toUserId!), Math.max(msg.fromUserId, msg.toUserId!)].join("-")
    : "g-" + msg.groupId
  chatStore.appendMessage(convId, msg)
}

function onWsTyping(data: WsTypingPayload) {
  const key = data.chatType === "PRIVATE" ? data.userId : data.chatId
  const users = typingUsers.value.get(key) || []
  if (!users.includes("User " + data.userId)) {
    users.push("User " + data.userId)
    typingUsers.value.set(key, [...users])
  }
  setTimeout(() => {
    const current = typingUsers.value.get(key) || []
    typingUsers.value.set(key, current.filter(u => u !== "User " + data.userId))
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
    for (const msg of msgs) {
      if (data.messageIds.includes(msg.id)) {
        if (!msg.readBy.some(r => r.userId === data.readByUserId)) {
          msg.readBy.push({ userId: data.readByUserId, readAt: new Date().toISOString() })
        }
      }
    }
  }
}

function onWsNotification(data: WsNotificationPayload) {
  // Could show toast; for now just log
  console.log("[Notification]", data.title, data.content)
}

onMounted(async () => {
  // Fetch conversations
  try {
    const res = await api.get("/api/conversations")
    chatStore.setConversations(res.data || [])
    // Animate conversation items after load
    setTimeout(() => {
      gsap.from('.conversation-item', { x: -20, opacity: 0, duration: 0.3, stagger: 0.05, ease: 'power2.out' })
    }, 50)
  } catch (e) {
    console.error("Failed to fetch conversations:", e)
  }

  // Fetch friends for contacts store
  try {
    const res = await api.get("/api/friends")
    contactsStore.setFriends(res.data || [])
  } catch (e) {
    console.error("Failed to fetch friends:", e)
  }

  // Connect WebSocket
  wsClient.connect()
  wsClient.on("priv", onWsPriv)
  wsClient.on("typing", onWsTyping)
  wsClient.on("reaction", onWsReaction)
  wsClient.on("read", onWsRead)
  wsClient.on("notification", onWsNotification)
})

onBeforeUnmount(() => {
  wsClient.off("priv", onWsPriv)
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
          @pins="pinnedVisible = true"
        />
        <MessageList
          :messages="activeMessages"
          :current-user-id="auth.userId"
          :loading="messagesLoading"
          @load-more="() => {}"
          @context-menu="onContextMenu"
          @reaction-toggle="onReactionToggle"
        />
        <TypingIndicator :usernames="currentTypingUsers" />
        <ChatInputBar
          :reply-to="replyTo"
          @send="sendMessage"
          @typing="sendTyping"
          @cancel-reply="replyTo = null"
        />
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
