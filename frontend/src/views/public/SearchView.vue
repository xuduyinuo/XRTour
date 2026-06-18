<template>
  <section class="page-wrap search-page">
    <div class="toolbar">
      <h1>全站搜索</h1>
      <span class="search-summary">关键词：{{ keyword || '未输入' }}</span>
    </div>

    <section class="search-section">
      <div class="section-title">文旅资源</div>
      <div v-if="resources.length" class="search-result-list">
        <article v-for="item in resources" :key="item.id" class="search-result-row" @click="$router.push(`/resources/${item.id}`)">
          <img :src="item.coverImage" alt="" />
          <div>
            <el-tag size="small">{{ item.resourceType === 'SCENIC_SPOT' ? '景点' : '民族故事' }}</el-tag>
            <h3>{{ item.name }}</h3>
            <p>{{ item.summary }}</p>
          </div>
        </article>
      </div>
      <el-empty v-else description="暂无匹配资源" />
    </section>

    <section class="search-section">
      <div class="section-title">旅游路线</div>
      <div v-if="routes.length" class="search-result-list">
        <article v-for="item in routes" :key="item.id" class="search-result-row" @click="$router.push(`/routes/${item.id}`)">
          <img :src="item.coverImage" alt="" />
          <div>
            <el-tag size="small" type="warning">{{ item.theme || '主题路线' }}</el-tag>
            <h3>{{ item.name }}</h3>
            <p>{{ item.summary }}</p>
          </div>
        </article>
      </div>
      <el-empty v-else description="暂无匹配路线" />
    </section>

    <section class="search-section">
      <div class="section-title">知识库</div>
      <div v-if="knowledgeItems.length" class="search-result-list">
        <article v-for="item in knowledgeItems" :key="item.id" class="search-result-row knowledge" @click="$router.push(`/knowledge/${item.id}`)">
          <div>
            <el-tag size="small" type="success">{{ item.itemType || '知识条目' }}</el-tag>
            <h3>{{ item.title }}</h3>
            <p>{{ item.summary || item.content }}</p>
          </div>
        </article>
      </div>
      <el-empty v-else description="暂无匹配知识条目" />
    </section>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { publicKnowledgeItems, publicResources, publicRoutes } from '@/api/public'
import type { KnowledgeItem, TourResource, TourRoute } from '@/types'

const route = useRoute()
const keyword = ref('')
const resources = ref<TourResource[]>([])
const routes = ref<TourRoute[]>([])
const knowledgeItems = ref<KnowledgeItem[]>([])

async function load() {
  keyword.value = typeof route.query.keyword === 'string' ? route.query.keyword.trim() : ''
  if (!keyword.value) {
    resources.value = []
    routes.value = []
    knowledgeItems.value = []
    return
  }
  const [resourceData, routeData, knowledgeData] = await Promise.all([
    publicResources({ current: 1, size: 6, keyword: keyword.value }),
    publicRoutes({ current: 1, size: 6, keyword: keyword.value }),
    publicKnowledgeItems({ current: 1, size: 6, keyword: keyword.value })
  ])
  resources.value = resourceData.records
  routes.value = routeData.records
  knowledgeItems.value = knowledgeData.records
}

watch(() => route.query.keyword, load)
onMounted(load)
</script>
