<template>
  <section class="graph-page">
    <div class="graph-hero">
      <div>
        <p>知识图谱技术应用</p>
        <h1>铸牢中华民族共同体意识知识图谱</h1>
        <span>以仙人洞镇文旅知识库为基础，呈现地方故事、非遗传承、研学路线与共同体主题之间的关联。</span>
      </div>
      <el-button type="primary" @click="$router.push('/ai?topic=community')">询问 AI 助手</el-button>
    </div>

    <div class="graph-layout">
      <aside class="graph-filter-panel">
        <h2>图谱筛选</h2>
        <el-input v-model="filters.keyword" placeholder="搜索主题/故事/标签" clearable @keyup.enter="load" />
        <el-select v-model="filters.itemType" placeholder="节点类型" clearable>
          <el-option label="共同体主题" value="COMMUNITY_THEME" />
          <el-option label="地方故事" value="STORY_KNOWLEDGE" />
          <el-option label="文化知识" value="CULTURE_KNOWLEDGE" />
          <el-option label="研学路线" value="ROUTE_KNOWLEDGE" />
        </el-select>
        <el-select v-model="filters.relationType" placeholder="关系类型" clearable>
          <el-option label="支撑主题" value="THEME_SUPPORT" />
          <el-option label="交流交融" value="COMMUNICATION_BLEND" />
          <el-option label="非遗传承" value="HERITAGE_LINK" />
          <el-option label="路线串联" value="ROUTE_SUPPORT" />
        </el-select>
        <el-button type="primary" :loading="loading" @click="load">生成图谱</el-button>
        <div class="graph-stats">
          <strong>{{ graph.nodes.length }}</strong><span>节点</span>
          <strong>{{ graph.links.length }}</strong><span>关系</span>
        </div>
      </aside>

      <section class="graph-stage">
        <KnowledgeGraphPanel :graph="graph" height="calc(100vh - 286px)" @node-click="selectNode" @link-click="selectLink" />
      </section>
    </div>

    <el-drawer v-model="drawerVisible" size="420px" title="图谱节点详情">
      <template v-if="selectedNode">
        <el-tag>{{ selectedNode.categoryName }}</el-tag>
        <h2>{{ selectedNode.name }}</h2>
        <p class="drawer-summary">{{ selectedNode.summary || selectedNode.tags }}</p>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="类型">{{ selectedNode.itemType || '-' }}</el-descriptions-item>
          <el-descriptions-item label="标签">{{ selectedNode.tags || '-' }}</el-descriptions-item>
          <el-descriptions-item label="关联资源">{{ selectedNode.resourceId || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div class="drawer-actions">
          <el-button type="primary" @click="$router.push(`/knowledge/${selectedNode.rawId}`)">查看知识详情</el-button>
          <el-button v-if="selectedNode.resourceId" @click="$router.push(`/resources/${selectedNode.resourceId}`)">查看资源</el-button>
          <el-button @click="askAboutNode">问 AI</el-button>
        </div>
      </template>
      <template v-else-if="selectedLink">
        <el-tag type="warning">{{ selectedLink.relationType }}</el-tag>
        <h2>{{ selectedLink.relationLabel || '知识关系' }}</h2>
        <p class="drawer-summary">{{ selectedLink.description || '暂无关系说明' }}</p>
      </template>
    </el-drawer>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import KnowledgeGraphPanel from '@/components/KnowledgeGraphPanel.vue'
import { publicKnowledgeFullGraph } from '@/api/public'
import type { KnowledgeGraph, KnowledgeGraphLink, KnowledgeGraphNode } from '@/types'

const route = useRoute()
const router = useRouter()
const graph = ref<KnowledgeGraph>({ categories: [], nodes: [], links: [] })
const loading = ref(false)
const drawerVisible = ref(false)
const selectedNode = ref<KnowledgeGraphNode>()
const selectedLink = ref<KnowledgeGraphLink>()
const filters = reactive({
  keyword: '',
  itemType: '',
  relationType: ''
})

onMounted(() => {
  filters.keyword = typeof route.query.keyword === 'string' ? route.query.keyword : ''
  load()
})

watch(() => route.query.keyword, value => {
  filters.keyword = typeof value === 'string' ? value : ''
})

async function load() {
  loading.value = true
  try {
    graph.value = await publicKnowledgeFullGraph({
      keyword: filters.keyword || undefined,
      itemType: filters.itemType || undefined,
      relationType: filters.relationType || undefined
    })
  } catch {
    ElMessage.error('知识图谱加载失败')
  } finally {
    loading.value = false
  }
}

function selectNode(node: KnowledgeGraphNode) {
  selectedNode.value = node
  selectedLink.value = undefined
  drawerVisible.value = true
}

function selectLink(link: KnowledgeGraphLink) {
  selectedLink.value = link
  selectedNode.value = undefined
  drawerVisible.value = true
}

function askAboutNode() {
  if (!selectedNode.value) return
  router.push({ path: '/ai', query: { q: `请介绍${selectedNode.value.name}与铸牢中华民族共同体意识的关系` } })
}
</script>
