import { Client } from "@stomp/stompjs"
import SockJS from "sockjs-client"
import { useAuthStore } from "../stores/auth"

type MessageHandler = (message: any) => void

class WsClient {
  private client: Client | null = null
  private handlers: Map<string, MessageHandler[]> = new Map()
  private pendingMessages: Map<string, any> = new Map()

  connect() {
    const auth = useAuthStore()
    if (!auth.token) return
    if (this.client?.active) return // Already connected

    this.client = new Client({
      webSocketFactory: () => new SockJS((import.meta.env.VITE_WS_URL || "http://localhost:8080") + "/ws"),
      connectHeaders: { Authorization: "Bearer " + auth.token },
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
      onConnect: () => {
        console.log("[WS] Connected")
        this.subscribeUserTopics(auth.userId)
        this.resendPending()
      },
      onDisconnect: () => console.log("[WS] Disconnected"),
      onStompError: (frame) => console.error("[WS] Error:", frame.headers["message"])
    })
    this.client.activate()
  }

  disconnect() {
    this.client?.deactivate()
    this.client = null
    this.handlers.clear()
  }

  private subscribeUserTopics(userId: number) {
    if (!this.client) return
    const topics = [
      "/topic/priv." + userId, "/topic/privack." + userId,
      "/topic/typing." + userId, "/topic/read." + userId,
      "/topic/reaction." + userId, "/topic/notification." + userId,
      "/topic/call." + userId, "/topic/presence"
    ]
    topics.forEach(topic => {
      this.client!.subscribe(topic, (message) => {
        try {
          const body = JSON.parse(message.body)
          const topicName = topic.split("/topic/")[1].split(".")[0]
          this.emit(topicName, body)
        } catch (e) {
          console.error("[WS] Failed to parse message:", e)
        }
      })
    })
  }

  subscribeGroup(groupId: number) {
    if (!this.client) return
    this.client.subscribe("/topic/group." + groupId, (message) => {
      try {
        this.emit("group", JSON.parse(message.body))
      } catch (e) {
        console.error("[WS] Failed to parse group message:", e)
      }
    })
  }

  send(destination: string, body: any, headers?: Record<string, string>) {
    if (!this.client?.connected) {
      this.pendingMessages.set(body.clientMsgId || destination, { destination, body, headers })
      return
    }
    this.client.publish({ destination, body: JSON.stringify(body), headers: headers || {} })
  }

  sendMessage(payload: any) { this.send("/app/chat/send", payload) }
  sendTyping(chatType: string, chatId: number) { this.send("/app/typing/ping", { chatType, chatId }) }
  sendReadReceipt(chatType: string, chatId: number, lastMessageId: number) { this.send("/app/read/mark", { chatType, chatId, lastMessageId }) }
  sendReaction(messageId: number, emoji: string, action: "add" | "remove") { this.send("/app/reaction/" + action, { messageId, emoji }) }
  sendCallSignal(destination: string, payload: any) { this.send(destination, payload) }

  on(event: string, handler: MessageHandler) {
    if (!this.handlers.has(event)) this.handlers.set(event, [])
    this.handlers.get(event)!.push(handler)
  }

  off(event: string, handler: MessageHandler) {
    const handlers = this.handlers.get(event)
    if (handlers) this.handlers.set(event, handlers.filter(h => h !== handler))
  }

  private emit(event: string, data: any) { (this.handlers.get(event) || []).forEach(h => h(data)) }

  private resendPending() {
    if (!this.client?.connected) return
    this.pendingMessages.forEach(({ destination, body, headers }) => {
      this.client!.publish({ destination, body: JSON.stringify(body), headers: headers || {} })
    })
    this.pendingMessages.clear()
  }
}

export const wsClient = new WsClient()
