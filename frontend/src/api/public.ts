import request from '@/utils/request'
import type { Carousel, Category, Notice, PageResult, TourResource, TourRoute } from '@/types'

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
