<template>
  <section class="page-wrap detail-page" v-if="detail">
    <el-page-header content="知识条目详情" @back="$router.back()" />
    <article class="detail-card">
      <h1>{{ detail.title }}</h1>
      <p class="summary">{{ detail.summary }}</p>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="类型">{{ detail.itemType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="标签">{{ detail.tags || '-' }}</el-descriptions-item>
        <el-descriptions-item label="来源">{{ detail.sourceName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="关联资源">
          <RouterLink v-if="detail.resourceId" :to="`/resources/${detail.resourceId}`">查看文旅资源</RouterLink>
          <span v-else>-</span>
        </el-descriptions-item>
      </el-descriptions>
      <h2>知识内容</h2>
      <p>{{ detail.content }}</p>
      <h2>文化内涵</h2>
      <p>{{ detail.culturalMeaning }}</p>
      <h2>旅游价值</h2>
      <p>{{ detail.tourismValue }}</p>
    </article>
    <section class="detail-card" v-if="relations.length">
      <div class="detail-card-head">
        <h2>知识关系</h2>
        <el-button type="primary" @click="$router.push({ path: '/knowledge-graph', query: { keyword: detail.title } })">在图谱中查看</el-button>
      </div>
      <el-timeline>
        <el-timeline-item v-for="item in relations" :key="item.id" :timestamp="item.relationLabel || item.relationType">
          {{ item.description }}
        </el-timeline-item>
      </el-timeline>
    </section>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { publicKnowledgeDetail, publicKnowledgeGraph } from '@/api/public'
import type { KnowledgeItem, KnowledgeRelation } from '@/types'

const route = useRoute()
const detail = ref<KnowledgeItem>()
const relations = ref<KnowledgeRelation[]>([])

onMounted(async () => {
  const id = route.params.id as string
  detail.value = await publicKnowledgeDetail(id)
  relations.value = await publicKnowledgeGraph(id)
})
</script>
