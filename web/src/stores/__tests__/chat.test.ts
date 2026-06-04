import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useChatStore } from '../chat'
import type { Message } from '../../types'

function makeMessage(overrides: Partial<Message> = {}): Message {
  return {
    id: 1,
    type: 'PRIVATE',
    messageType: 'TEXT',
    fromUserId: 1,
    fromUsername: 'user1',
    toUserId: 2,
    content: 'hello',
    clientMsgId: 'msg-1',
    createdAt: '2026-01-01T00:00:00Z',
    reactions: [],
    readBy: [],
    isPinned: false,
    ...overrides,
  }
}

describe('chat store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('setActiveConversation updates the id', () => {
    const store = useChatStore()
    store.setActiveConversation('conv-1')
    expect(store.activeConversationId).toBe('conv-1')
  })

  it('appendMessage adds a new message', () => {
    const store = useChatStore()
    const msg = makeMessage()
    store.appendMessage('conv-1', msg)
    expect(store.messagesMap.get('conv-1')).toHaveLength(1)
    expect(store.messagesMap.get('conv-1')![0].content).toBe('hello')
  })

  it('appendMessage deduplicates by clientMsgId', () => {
    const store = useChatStore()
    const msg = makeMessage({ clientMsgId: 'unique-1' })
    store.appendMessage('conv-1', msg)
    store.appendMessage('conv-1', { ...msg, id: 2, content: 'updated' })
    expect(store.messagesMap.get('conv-1')).toHaveLength(1)
    expect(store.messagesMap.get('conv-1')![0].content).toBe('updated')
  })

  it('updateMessageReaction adds a reaction', () => {
    const store = useChatStore()
    const msg = makeMessage({ id: 10 })
    store.appendMessage('conv-1', msg)
    store.updateMessageReaction('conv-1', 10, '👍', 'add', 1)
    const updated = store.messagesMap.get('conv-1')![0]
    expect(updated.reactions).toHaveLength(1)
    expect(updated.reactions[0].emoji).toBe('👍')
    expect(updated.reactions[0].count).toBe(1)
  })

  it('updateMessageReaction removes a reaction', () => {
    const store = useChatStore()
    const msg = makeMessage({ id: 10, reactions: [{ emoji: '👍', userIds: [1], count: 1 }] })
    store.appendMessage('conv-1', msg)
    store.updateMessageReaction('conv-1', 10, '👍', 'remove', 1)
    const updated = store.messagesMap.get('conv-1')![0]
    expect(updated.reactions).toHaveLength(0)
  })

  it('setMessages replaces all messages for a conversation', () => {
    const store = useChatStore()
    store.setMessages('conv-1', [makeMessage({ id: 1 }), makeMessage({ id: 2 })])
    expect(store.messagesMap.get('conv-1')).toHaveLength(2)
  })

  it('setConversations sets the list', () => {
    const store = useChatStore()
    store.setConversations([
      { id: 'c1', type: 'PRIVATE', name: 'Alice', unreadCount: 0 },
    ])
    expect(store.conversations).toHaveLength(1)
    expect(store.conversations[0].name).toBe('Alice')
  })
})
