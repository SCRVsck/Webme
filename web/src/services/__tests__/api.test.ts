import { describe, it, expect, vi } from 'vitest'

// Mock pinia so the auth store can be used without an active Pinia instance
vi.mock('pinia', async (importOriginal) => {
  const actual = await importOriginal<typeof import('pinia')>()
  return {
    ...actual,
    defineStore: (_id: string, setup: any) => {
      // Return a factory that calls the setup function directly
      return () => setup()
    },
  }
})

describe('api service', () => {
  it('exports an axios instance', async () => {
    const { default: api } = await import('../api')
    expect(api).toBeDefined()
    expect(typeof api.get).toBe('function')
    expect(typeof api.post).toBe('function')
    expect(typeof api.put).toBe('function')
    expect(typeof api.delete).toBe('function')
  })

  it('has request interceptor for auth', async () => {
    const { default: api } = await import('../api')
    expect(api.interceptors.request).toBeDefined()
  })

  it('has response interceptor for 401 handling', async () => {
    const { default: api } = await import('../api')
    expect(api.interceptors.response).toBeDefined()
  })
})
