export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export interface SearchHit {
  productId: string
  title: string
  category: string
  price: number
  score: number
}

export type Recommendation = SearchHit

export interface ChatReply {
  conversationId: string
  answer: string
  referencedProducts: string[]
}
