import { http } from './client'
import type { ApiResponse, ChatReply, Recommendation, SearchHit } from './types'

/** 语义搜索。 */
export async function search(q: string, topK = 10): Promise<SearchHit[]> {
  const { data } = await http.get<ApiResponse<SearchHit[]>>('/api/search', {
    params: { q, topK }
  })
  return data.data
}

/** 个性化推荐。 */
export async function recommend(userId: string, topN = 10): Promise<Recommendation[]> {
  const { data } = await http.get<ApiResponse<Recommendation[]>>(`/api/recommend/${userId}`, {
    params: { topN }
  })
  return data.data
}

/** 智能客服对话。 */
export async function chat(message: string, conversationId?: string): Promise<ChatReply> {
  const { data } = await http.post<ApiResponse<ChatReply>>('/api/chat', {
    message,
    conversationId
  })
  return data.data
}
