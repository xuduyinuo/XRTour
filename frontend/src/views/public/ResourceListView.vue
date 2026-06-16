<template>
  <section class="page-wrap">
    <div class="toolbar">
      <h1>文旅资源</h1>
    </div>
    <div class="card-grid">
      <article v-for="item in list" :key="item.id" class="resource-card" @click="$router.push(`/resources/${item.id}`)">
        <img :src="item.coverImage" alt="" />
        <div>
          <el-tag size="small">{{ item.resourceType === 'SCENIC_SPOT' ? '景点' : '民族故事' }}</el-tag>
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
import { publicResources } from '@/api/public'
import type { TourResource } from '@/types'

const route = useRoute()
const keyword = ref('')
const categoryId = ref<number | undefined>()
const list = ref<TourResource[]>([])
const page = reactive({ current: 1, size: 9, total: 0 })

async function load() {
  const data = await publicResources({ current: page.current, size: page.size, keyword: keyword.value, categoryId: categoryId.value })
  list.value = data.records
  page.total = data.total
}

function syncQuery() {
  keyword.value = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  const rawCategoryId = typeof route.query.categoryId === 'string' ? Number(route.query.categoryId) : undefined
  categoryId.value = Number.isFinite(rawCategoryId) ? rawCategoryId : undefined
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
