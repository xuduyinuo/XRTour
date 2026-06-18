<template>
  <section class="page-wrap">
    <div class="toolbar">
      <h1>旅游路线</h1>
      <el-button type="primary" @click="$router.push('/recommend')">帮我推荐路线</el-button>
    </div>
    <div class="card-grid">
      <article v-for="item in list" :key="item.id" class="resource-card" @click="$router.push(`/routes/${item.id}`)">
        <img :src="item.coverImage" alt="" />
        <div>
          <el-tag size="small">{{ item.theme || '主题路线' }}</el-tag>
          <h3>{{ item.name }}</h3>
          <p>{{ item.summary }}</p>
        </div>
      </article>
    </div>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { publicRoutes } from '@/api/public'
import type { TourRoute } from '@/types'

const route = useRoute()
const keyword = ref('')
const list = ref<TourRoute[]>([])
const page = reactive({ current: 1, size: 9, total: 0 })

async function load() {
  const data = await publicRoutes({ current: page.current, size: page.size, keyword: keyword.value })
  list.value = data.records
  page.total = data.total
}

function syncQuery() {
  keyword.value = typeof route.query.keyword === 'string' ? route.query.keyword : ''
}

watch(() => route.query, () => {
  page.current = 1
  syncQuery()
  load()
})

onMounted(() => {
  syncQuery()
  load()
})
</script>
