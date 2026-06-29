import { describe, expect, it, vi } from 'vitest'

import { chat, recommend, search } from '../src/api'
import { http } from '../src/api/client'

function mockResponse<T>(data: T) {
  return { data: { code: 0, message: 'ok', data } }
}

describe('api 客户端', () => {
  it('search 解包 data 字段', async () => {
    vi.spyOn(http, 'get').mockResolvedValueOnce(
      mockResponse([{ productId: 'p1', title: '耳机', category: '数码', price: 1, score: 0.9 }])
    )
    const hits = await search('耳机', 5)
    expect(hits).toHaveLength(1)
    expect(hits[0].productId).toBe('p1')
  })

  it('recommend 按 userId 拼接路径', async () => {
    const getSpy = vi.spyOn(http, 'get').mockResolvedValueOnce(mockResponse([]))
    await recommend('u1', 3)
    expect(getSpy).toHaveBeenCalledWith('/api/recommend/u1', { params: { topN: 3 } })
  })

  it('chat 返回回复体', async () => {
    vi.spyOn(http, 'post').mockResolvedValueOnce(
      mockResponse({ conversationId: 'c1', answer: '你好', referencedProducts: ['耳机'] })
    )
    const reply = await chat('在吗')
    expect(reply.conversationId).toBe('c1')
    expect(reply.referencedProducts).toContain('耳机')
  })
})
