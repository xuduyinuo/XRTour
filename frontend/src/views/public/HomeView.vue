<template>
  <section class="home-wrap">
    <div class="notice-bar">
      <span>{{ noticeText }}</span>
    </div>
    <div class="feature-grid">
      <el-carousel class="hero-carousel" height="390px" @change="activeCarousel = $event">
        <el-carousel-item v-for="item in visibleCarousels" :key="item.id">
          <div class="hero-card" @click="openCarousel(item)">
            <img :src="item.imageUrl" alt="" />
            <div class="hero-caption">
              <strong>{{ item.title }}</strong>
              <span>{{ item.subtitle }}</span>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
      <div class="recommend-panel">
        <div class="panel-title">热门推荐</div>
        <article v-for="item in hotItems" :key="`${item.type}-${item.id}`" class="hot-item" @click="openHot(item)">
          <img :src="item.coverImage" alt="" />
          <div>
            <el-tag size="small" :type="item.type === 'route' ? 'warning' : 'success'">{{ item.type === 'route' ? '路线' : '资源' }}</el-tag>
            <h3>{{ item.name }}</h3>
            <p>{{ item.summary }}</p>
          </div>
        </article>
      </div>
    </div>
    <section class="content-columns">
      <div>
        <div class="section-title">精选资源</div>
        <article v-for="item in resources" :key="item.id" class="news-row" @click="$router.push(`/resources/${item.id}`)">
          <img :src="item.coverImage" alt="" />
          <div>
            <h3>{{ item.name }}</h3>
            <p>{{ item.summary }}</p>
          </div>
        </article>
      </div>
      <div>
        <div class="section-title">精品路线</div>
        <article v-for="route in routes" :key="route.id" class="route-row" @click="$router.push(`/routes/${route.id}`)">
          <img :src="route.coverImage" alt="" />
          <div>
            <h3>{{ route.name }}</h3>
            <p>{{ route.summary }}</p>
          </div>
        </article>
      </div>
    </section>
    <section class="community-section">
      <div>
        <p>专题能力</p>
        <h2>铸牢中华民族共同体意识</h2>
        <span>以地方民族团结故事、满族非遗体验、研学路线和文旅资源为节点，使用知识图谱展示交流交往交融脉络。</span>
      </div>
      <div class="community-actions">
        <el-button type="primary" @click="$router.push('/knowledge-graph')">查看知识图谱</el-button>
        <el-button @click="$router.push('/ai?topic=community')">AI 主题问答</el-button>
      </div>
    </section>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { publicCarousels, publicNotices, publicResources, publicRoutes } from '@/api/public'
import type { Carousel, Notice, TourResource, TourRoute } from '@/types'

const router = useRouter()
const resources = ref<TourResource[]>([])
const routes = ref<TourRoute[]>([])
const carousels = ref<Carousel[]>([])
const notices = ref<Notice[]>([])
const activeCarousel = ref(0)
const HOT_ROUTE_COUNT = 2
const HOT_RESOURCE_COUNT = 2
const FEATURED_RESOURCE_COUNT = 5
const FEATURED_ROUTE_COUNT = 5
const hotItems = ref<Array<{ id: number; name: string; summary?: string; coverImage?: string; type: 'route' | 'resource' }>>([])
const visibleCarousels = computed(() => carousels.value.length ? carousels.value : fallbackCarousels)
const noticeText = computed(() => notices.value.length
  ? notices.value.map((item) => `${item.title}：${item.content}`).join('　　')
  : '平台通知：文旅资源数据持续更新中，欢迎浏览最新景点、民族团结故事与精品旅游路线。'
)

onMounted(async () => {
  try {
    carousels.value = await publicCarousels()
    notices.value = await publicNotices()
    resources.value = (await publicResources({ current: 1, size: FEATURED_RESOURCE_COUNT })).records
    routes.value = (await publicRoutes({ current: 1, size: FEATURED_ROUTE_COUNT })).records
  } catch {
    carousels.value = fallbackCarousels
    resources.value = fallbackResources
    routes.value = fallbackRoutes
  }
  if (!carousels.value.length) {
    carousels.value = fallbackCarousels
  }
  hotItems.value = [
    ...routes.value.slice(0, HOT_ROUTE_COUNT).map((item) => ({ id: item.id, name: item.name, summary: item.summary, coverImage: item.coverImage, type: 'route' as const })),
    ...resources.value.slice(0, HOT_RESOURCE_COUNT).map((item) => ({ id: item.id, name: item.name, summary: item.summary, coverImage: item.coverImage, type: 'resource' as const }))
  ]
})

function openCarousel(item: Carousel) {
  if (item.linkType === 'ROUTE' && item.linkId) {
    router.push(`/routes/${item.linkId}`)
    return
  }
  if (item.linkType === 'URL' && item.linkUrl) {
    window.open(item.linkUrl, '_blank')
    return
  }
  if (item.linkId) {
    router.push(`/resources/${item.linkId}`)
  }
}

function openHot(item: { id: number; type: 'route' | 'resource' }) {
  router.push(item.type === 'route' ? `/routes/${item.id}` : `/resources/${item.id}`)
}

const fallbackResources: TourResource[] = [
  { id: 3001, name: '仙人洞镇山水秘境', categoryId: 2001, resourceType: 'SCENIC_SPOT', summary: '山水相依的生态旅游资源，适合周末休闲与研学。', detail: '', coverImage: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee', address: '辽宁省大连市', viewCount: 0, sort: 100, status: 1 },
  { id: 3002, name: '民族团结共建故事', categoryId: 2002, resourceType: 'CULTURAL_STORY', summary: '记录多民族交流交往交融的文化故事。', detail: '', coverImage: 'https://images.unsplash.com/photo-1529156069898-49953e39b3ac', address: '辽宁省大连市', viewCount: 0, sort: 90, status: 1 }
]
const fallbackRoutes: TourRoute[] = [
  { id: 4001, name: '山水文化一日游', theme: '生态研学', summary: '串联自然景观与民族文化内容的一日游线路。', detail: '', coverImage: 'https://images.unsplash.com/photo-1469474968028-56623f02e42e', duration: '1天', sort: 100, status: 1 }
]
const fallbackCarousels: Carousel[] = [
  { id: 6001, title: '仙人洞镇山水秘境', subtitle: '山水相依的生态旅游资源，适合周末休闲与研学。', imageUrl: 'https://images.unsplash.com/photo-1500530855697-b586d89ba3ee', linkType: 'RESOURCE', linkId: 3001, sort: 10, status: 1 },
  { id: 6002, title: '山水文化一日游', subtitle: '串联自然景观与民族文化内容的一日游线路。', imageUrl: 'https://images.unsplash.com/photo-1469474968028-56623f02e42e', linkType: 'ROUTE', linkId: 4001, sort: 20, status: 1 },
  { id: 6003, title: '民族团结共建故事', subtitle: '记录多民族交流交往交融的文化故事。', imageUrl: 'https://images.unsplash.com/photo-1529156069898-49953e39b3ac', linkType: 'RESOURCE', linkId: 3002, sort: 30, status: 1 }
]
</script>
