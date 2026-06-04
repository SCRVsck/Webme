import { describe, it, expect, vi, beforeEach } from 'vitest'
import { useAi } from '../useAi'

// Mock the api module
vi.mock('../../services/api', () => ({
  default: {
    post: vi.fn(),
  },
}))

import api from '../../services/api'

describe('useAi', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  it('smartReply returns empty array on API error', async () => {
    vi.mocked(api.post).mockRejectedValueOnce(new Error('Network error'))
    const { smartReply } = useAi()
    const result = await smartReply('hello')
    expect(result).toEqual([])
  })

  it('smartReply returns replies on success', async () => {
    vi.mocked(api.post).mockResolvedValueOnce({ data: { replies: ['Hi!', 'Hello!', 'Hey!'] } })
    const { smartReply } = useAi()
    const result = await smartReply('hello')
    expect(result).toEqual(['Hi!', 'Hello!', 'Hey!'])
  })

  it('summarize returns empty string on error', async () => {
    vi.mocked(api.post).mockRejectedValueOnce(new Error('fail'))
    const { summarize } = useAi()
    const result = await summarize(['msg1', 'msg2'])
    expect(result).toBe('')
  })

  it('summarize returns summary on success', async () => {
    vi.mocked(api.post).mockResolvedValueOnce({ data: { summary: 'Chat about weather' } })
    const { summarize } = useAi()
    const result = await summarize(['msg1', 'msg2'])
    expect(result).toBe('Chat about weather')
  })

  it('translate returns translated text on success', async () => {
    vi.mocked(api.post).mockResolvedValueOnce({ data: { translation: '你好' } })
    const { translate } = useAi()
    const result = await translate('hello', 'zh')
    expect(result).toBe('你好')
  })

  it('loading is true during API call', async () => {
    let resolvePromise: any
    vi.mocked(api.post).mockReturnValueOnce(new Promise((resolve) => { resolvePromise = resolve }))
    const { loading, smartReply } = useAi()
    expect(loading.value).toBe(false)
    const promise = smartReply('test')
    expect(loading.value).toBe(true)
    resolvePromise!({ data: { replies: ['ok'] } })
    await promise
    expect(loading.value).toBe(false)
  })
})
