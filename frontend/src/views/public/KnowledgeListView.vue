<template>
  <section class="page-wrap">
    <div class="toolbar">
      <h1>仙人洞镇数字化知识库</h1>
    </div>
    <div class="card-grid">
      <article v-for="item in list" :key="item.id" class="resource-card" @click="$router.push(`/knowledge/${item.id}`)">
        <div>
          <el-tag size="small">{{ item.itemType || '知识条目' }}</el-tag>
          <h3>{{ item.title }}</h3>
          <p>{{ item.summary || item.content }}</p>
          <span>{{ item.tags }}</span>
        </div>
      </article>
    </div>
    <el-empty v-if="!list.length" description="暂无知识条目" />
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { publicKnowledgeItems } from '@/api/public'
import type { KnowledgeItem } from '@/types'

const route = useRoute()
const keyword = ref('')
const list = ref<KnowledgeItem[]>([])
const page = reactive({ current: 1, size: 9, total: 0 })

async function load() {
  const data = await publicKnowledgeItems({ current: page.current, size: page.size, keyword: keyword.value })
  list.value = data.records
  page.total = data.total
}

watch(() => route.query.keyword, () => {
  keyword.value = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  load()
}, { immediate: true })

onMounted(load)
</script>
