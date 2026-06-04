import { defineStore } from "pinia"
import { ref } from "vue"
import type { Message, Conversation } from "../types"

export const useChatStore = defineStore("chat", () => {
  const conversations = ref<Conversation[]>([])
  const activeConversationId = ref("")
  const messagesMap = ref<Map<string, Message[]>>(new Map())

  function setActiveConversation(id: string) { activeConversationId.value = id }

  function normalizeMessage(msg: Message): Message {
    return {
      ...msg,
      reactions: msg.reactions ?? [],
      readBy: msg.readBy ?? [],
      isPinned: msg.isPinned ?? false,
    }
  }

  function appendMessage(conversationId: string, message: Message) {
    const normalized = normalizeMessage(message)
    const msgs = messagesMap.value.get(conversationId) || []
    const idx = msgs.findIndex(m => m.clientMsgId === normalized.clientMsgId)
    if (idx >= 0) msgs[idx] = { ...msgs[idx], ...normalized }
    else msgs.push(normalized)
    messagesMap.value.set(conversationId, [...msgs])
  }

  function updateMessageReaction(conversationId: string, messageId: number, emoji: string, action: "add" | "remove", userId: number) {
    const msgs = messagesMap.value.get(conversationId)
    if (!msgs) return
    const msg = msgs.find(m => m.id === messageId)
    if (!msg) return
    if (action === "add") {
      const existing = msg.reactions.find(r => r.emoji === emoji)
      if (existing) { if (!existing.userIds.includes(userId)) { existing.userIds.push(userId); existing.count++ } }
      else msg.reactions.push({ emoji, userIds: [userId], count: 1 })
    } else {
      const existing = msg.reactions.find(r => r.emoji === emoji)
      if (existing) {
        existing.userIds = existing.userIds.filter(id => id !== userId)
        existing.count--
        if (existing.count <= 0) msg.reactions = msg.reactions.filter(r => r.emoji !== emoji)
      }
    }
    messagesMap.value.set(conversationId, [...msgs])
  }

  function setMessages(conversationId: string, messages: Message[]) { messagesMap.value.set(conversationId, messages) }
  function setConversations(list: Conversation[]) { conversations.value = list }

  return { conversations, activeConversationId, messagesMap, setActiveConversation, appendMessage, updateMessageReaction, setMessages, setConversations }
})
