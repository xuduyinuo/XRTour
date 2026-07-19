import request from '@/utils/request'
import type { AiChatLog, Carousel, Category, KnowledgeGraph, KnowledgeItem, KnowledgeRelation, Notice, PageResult, RouteRecommendRequest, RouteRecommendResponse, TourResource, TourRoute } from '@/types'

export function publicCategories() {
  return request.get<Category[]>('/public/categories')
}

export function publicCarousels() {
  return request.get<Carousel[]>('/public/carousels')
}

export function publicNotices() {
  return request.get<Notice[]>('/public/notices')
}

export function publicResources(params: Record<string, unknown>) {
  return request.get<PageResult<TourResource>>('/public/resources', { params })
}

export function publicResourceDetail(id: string | number) {
  return request.get<TourResource>(`/public/resources/${id}`)
}

export function publicRoutes(params: Record<string, unknown>) {
  return request.get<PageResult<TourRoute>>('/public/routes', { params })
}

export function publicRouteDetail(id: string | number) {
  return request.get<TourRoute>(`/public/routes/${id}`)
}

export function publicRouteResources(id: string | number) {
  return request.get<TourResource[]>(`/public/routes/${id}/resources`)
}

export function publicRouteRecommendations(data: RouteRecommendRequest) {
  return request.post<RouteRecommendResponse>('/public/route-recommendations', data)
}

export function publicKnowledgeItems(params: Record<string, unknown>) {
  return request.get<PageResult<KnowledgeItem>>('/public/knowledge/items', { params })
}

export function publicKnowledgeDetail(id: string | number) {
  return request.get<KnowledgeItem>(`/public/knowledge/items/${id}`)
}

export function publicKnowledgeGraph(itemId: string | number) {
  return request.get<KnowledgeRelation[]>('/public/knowledge/graph', { params: { itemId } })
}

export function publicKnowledgeFullGraph(params: Record<string, unknown>) {
  return request.get<KnowledgeGraph>('/public/knowledge/graph/full', { params })
}

export function publicAiChatHistory(sessionId?: string) {
  return request.get<AiChatLog[]>('/public/ai/chat/history', { params: { sessionId } })
}
