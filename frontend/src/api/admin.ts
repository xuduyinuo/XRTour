import request from '@/utils/request'
import type { AiChatLog, Carousel, Category, KnowledgeGraph, KnowledgeItem, KnowledgeRelation, Notice, PageResult, ResourceTypeDict, TourResource, TourRoute, UserInfo } from '@/types'

export const adminApi = {
  users: (params: Record<string, unknown>) => request.get<PageResult<UserInfo>>('/admin/users', { params }),
  createUser: (data: Partial<UserInfo> & { password?: string }) => request.post<UserInfo>('/admin/users', data),
  updateUser: (id: number, data: Partial<UserInfo>) => request.put(`/admin/users/${id}`, data),
  deleteUser: (id: number) => request.delete(`/admin/users/${id}`),

  categories: () => request.get<Category[]>('/admin/categories'),
  createCategory: (data: Partial<Category>) => request.post<Category>('/admin/categories', data),
  updateCategory: (id: number, data: Partial<Category>) => request.put(`/admin/categories/${id}`, data),
  deleteCategory: (id: number) => request.delete(`/admin/categories/${id}`),

  resourceTypes: () => request.get<ResourceTypeDict[]>('/admin/resource-types'),
  createResourceType: (data: Partial<ResourceTypeDict>) => request.post<ResourceTypeDict>('/admin/resource-types', data),
  updateResourceType: (id: number, data: Partial<ResourceTypeDict>) => request.put(`/admin/resource-types/${id}`, data),
  deleteResourceType: (id: number) => request.delete(`/admin/resource-types/${id}`),

  carousels: (params: Record<string, unknown>) => request.get<PageResult<Carousel>>('/admin/carousels', { params }),
  createCarousel: (data: Partial<Carousel>) => request.post<Carousel>('/admin/carousels', data),
  updateCarousel: (id: number, data: Partial<Carousel>) => request.put<Carousel>(`/admin/carousels/${id}`, data),
  deleteCarousel: (id: number) => request.delete(`/admin/carousels/${id}`),
  carouselStatus: (id: number, status: number) => request.put(`/admin/carousels/${id}/status`, null, { params: { status } }),

  notices: (params: Record<string, unknown>) => request.get<PageResult<Notice>>('/admin/notices', { params }),
  createNotice: (data: Partial<Notice>) => request.post<Notice>('/admin/notices', data),
  updateNotice: (id: number, data: Partial<Notice>) => request.put<Notice>(`/admin/notices/${id}`, data),
  deleteNotice: (id: number) => request.delete(`/admin/notices/${id}`),
  noticeStatus: (id: number, status: number) => request.put(`/admin/notices/${id}/status`, null, { params: { status } }),

  resources: (params: Record<string, unknown>) => request.get<PageResult<TourResource>>('/admin/resources', { params }),
  createResource: (data: Partial<TourResource>) => request.post<TourResource>('/admin/resources', data),
  updateResource: (id: number, data: Partial<TourResource>) => request.put<TourResource>(`/admin/resources/${id}`, data),
  deleteResource: (id: number) => request.delete(`/admin/resources/${id}`),
  resourceStatus: (id: number, status: number) => request.put(`/admin/resources/${id}/status`, null, { params: { status } }),

  routes: (params: Record<string, unknown>) => request.get<PageResult<TourRoute>>('/admin/routes', { params }),
  createRoute: (data: Partial<TourRoute>) => request.post<TourRoute>('/admin/routes', data),
  updateRoute: (id: number, data: Partial<TourRoute>) => request.put<TourRoute>(`/admin/routes/${id}`, data),
  deleteRoute: (id: number) => request.delete(`/admin/routes/${id}`),
  routeStatus: (id: number, status: number) => request.put(`/admin/routes/${id}/status`, null, { params: { status } }),
  routeResources: (id: number) => request.get<TourResource[]>(`/admin/routes/${id}/resources`),

  knowledgeItems: (params: Record<string, unknown>) => request.get<PageResult<KnowledgeItem>>('/admin/knowledge/items', { params }),
  knowledgeItemDetail: (id: number) => request.get<KnowledgeItem>(`/admin/knowledge/items/${id}`),
  createKnowledgeItem: (data: Partial<KnowledgeItem>) => request.post<KnowledgeItem>('/admin/knowledge/items', data),
  updateKnowledgeItem: (id: number, data: Partial<KnowledgeItem>) => request.put<KnowledgeItem>(`/admin/knowledge/items/${id}`, data),
  deleteKnowledgeItem: (id: number) => request.delete(`/admin/knowledge/items/${id}`),
  knowledgeItemStatus: (id: number, status: number) => request.put(`/admin/knowledge/items/${id}/status`, null, { params: { status } }),
  knowledgeRelations: (params: Record<string, unknown>) => request.get<KnowledgeRelation[]>('/admin/knowledge/relations', { params }),
  createKnowledgeRelation: (data: Partial<KnowledgeRelation>) => request.post<KnowledgeRelation>('/admin/knowledge/relations', data),
  updateKnowledgeRelation: (id: number, data: Partial<KnowledgeRelation>) => request.put<KnowledgeRelation>(`/admin/knowledge/relations/${id}`, data),
  knowledgeRelationStatus: (id: number, status: number) => request.put(`/admin/knowledge/relations/${id}/status`, null, { params: { status } }),
  deleteKnowledgeRelation: (id: number) => request.delete(`/admin/knowledge/relations/${id}`),
  knowledgeFullGraph: (params: Record<string, unknown>) => request.get<KnowledgeGraph>('/admin/knowledge/graph/full', { params }),
  rebuildKnowledgeEmbeddings: () => request.post<{ count: number }>('/admin/knowledge/embeddings/rebuild'),
  aiChatLogs: (params: Record<string, unknown>) => request.get<PageResult<AiChatLog>>('/admin/ai/chat-logs', { params }),
  exportAiChatLogs: (params: Record<string, unknown>) => {
    const query = new URLSearchParams()
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        query.set(key, String(value))
      }
    })
    const token = localStorage.getItem('xrtour_token')
    return fetch(`/api/admin/ai/chat-logs/export?${query.toString()}`, {
      headers: token ? { Authorization: `Bearer ${token}` } : {}
    }).then(async (response) => {
      if (!response.ok) {
        throw new Error(await response.text())
      }
      return response.blob()
    })
  },

  uploadImage: (file: File) => {
    const form = new FormData()
    form.append('file', file)
    return request.post<string>('/admin/upload/image', form)
  },
  releaseImages: (urls: string[]) => request.post<void>('/admin/upload/release', urls)
}
