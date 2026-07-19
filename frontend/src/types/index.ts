export type Role = 'USER' | 'ADMIN'

export interface ApiResult<T> {
  code: number
  message: string
  data: T
}

export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

export interface UserInfo {
  id: number
  username: string
  nickname: string
  avatar?: string
  phone?: string
  email?: string
  role: Role
  status: number
}

export interface LoginResult {
  token: string
  userId: number
  username: string
  nickname: string
  role: Role
}

export interface Category {
  id: number
  name: string
  code?: string
  sort: number
  status: number
  remark?: string
}

export interface Carousel {
  id: number
  title: string
  subtitle?: string
  imageUrl: string
  linkType: 'RESOURCE' | 'ROUTE' | 'URL'
  linkId?: number
  linkUrl?: string
  sort: number
  status: number
}

export interface Notice {
  id: number
  title: string
  content: string
  sort: number
  status: number
}

export interface ResourceTypeDict {
  id: number
  name: string
  code: string
  sort: number
  status: number
  remark?: string
}

export interface TourResource {
  id: number
  name: string
  categoryId: number
  resourceType: 'SCENIC_SPOT' | 'CULTURAL_STORY' | 'STUDY_BASE' | 'HERITAGE_EXPERIENCE' | 'RURAL_SERVICE'
  summary?: string
  detail?: string
  coverImage?: string
  imageUrls?: string
  address?: string
  longitude?: string
  latitude?: string
  recommendSeason?: string
  suitableCrowd?: string
  culturalTags?: string
  viewCount: number
  sort: number
  status: number
}

export interface TourRoute {
  id: number
  name: string
  theme?: string
  summary?: string
  detail?: string
  coverImage?: string
  duration?: string
  suitableCrowd?: string
  recommendSeason?: string
  sort: number
  status: number
  resourceIds?: number[]
}

export interface KnowledgeItem {
  id: number
  title: string
  resourceId?: number
  categoryId?: number
  itemType?: string
  summary?: string
  content?: string
  culturalMeaning?: string
  tourismValue?: string
  tags?: string
  sourceName?: string
  sourceUrl?: string
  sourceNote?: string
  sort: number
  status: number
}

export interface KnowledgeRelation {
  id: number
  sourceItemId: number
  targetItemId: number
  relationType: string
  relationLabel?: string
  description?: string
  sort: number
  status: number
}

export interface KnowledgeGraphCategory {
  name: string
}

export interface KnowledgeGraphNode {
  id: string
  rawId: number
  name: string
  itemType?: string
  categoryName: string
  category: number
  summary?: string
  tags?: string
  resourceId?: number
  status: number
  symbolSize: number
}

export interface KnowledgeGraphLink {
  id: string
  rawId: number
  source: string
  target: string
  relationType: string
  relationLabel?: string
  description?: string
  status: number
}

export interface KnowledgeGraph {
  categories: KnowledgeGraphCategory[]
  nodes: KnowledgeGraphNode[]
  links: KnowledgeGraphLink[]
}

export interface AiChatLog {
  id: number
  sessionId?: string
  userId?: number
  userName?: string
  question: string
  answer?: string
  recordJson?: string
  matchedItemIds?: string
  sourceSnapshot?: string
  ip?: string
  createTime?: string
}

export interface KnowledgeSource {
  id: number
  title: string
  resourceId?: number
  summary?: string
  sourceName?: string
  score?: number
}

export interface RouteRecommendRequest {
  interests: string[]
  duration: string
  crowd: string
  season: string
  transport: string
}

export interface DistanceTip {
  fromResourceId: number
  toResourceId: number
  distanceKm?: number
  level: string
  tip: string
}

export interface RecommendedStop {
  resourceId: number
  name: string
  summary?: string
  coverImage?: string
  address?: string
  culturalTags?: string
  longitude?: string
  latitude?: string
  sort: number
}

export interface RecommendedRoute {
  routeId?: number
  name: string
  theme?: string
  summary?: string
  duration?: string
  suitableCrowd?: string
  recommendSeason?: string
  matchScore: number
  matchReasons: string[]
  resourceStops: RecommendedStop[]
  distanceTips: DistanceTip[]
  recommendationText: string
  generated: boolean
}

export interface RouteRecommendResponse {
  requestSummary: string
  items: RecommendedRoute[]
  fallbackUsed: boolean
  aiEnhanced: boolean
  message?: string
}
