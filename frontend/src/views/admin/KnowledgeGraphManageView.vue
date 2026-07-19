<template>
  <section class="admin-graph-page">
    <div class="admin-toolbar">
      <h1 class="admin-title">知识图谱管理</h1>
      <el-input v-model="filters.keyword" placeholder="标题/摘要/标签" clearable />
      <el-select v-model="filters.itemType" placeholder="节点类型" clearable>
        <el-option label="共同体主题" value="COMMUNITY_THEME" />
        <el-option label="地方故事" value="STORY_KNOWLEDGE" />
        <el-option label="文化知识" value="CULTURE_KNOWLEDGE" />
        <el-option label="研学路线" value="ROUTE_KNOWLEDGE" />
      </el-select>
      <el-button type="primary" :loading="loading" @click="load">刷新图谱</el-button>
      <el-button @click="openRelation()">新增关系</el-button>
    </div>

    <div class="admin-graph-layout">
      <section class="dashboard-panel admin-graph-stage">
        <div class="dashboard-panel-head">
          <div>
            <h2>图谱预览</h2>
            <p>点击节点查看知识条目，点击关系边进行编辑。</p>
          </div>
          <el-tag>{{ graph.nodes.length }} 节点 / {{ graph.links.length }} 关系</el-tag>
        </div>
        <KnowledgeGraphPanel :graph="graph" height="660px" @node-click="selectNode" @link-click="openRelationByLink" />
      </section>

      <aside class="dashboard-panel graph-admin-side">
        <h2>当前选择</h2>
        <template v-if="selectedNode">
          <el-tag>{{ selectedNode.categoryName }}</el-tag>
          <h3>{{ selectedNode.name }}</h3>
          <p>{{ selectedNode.summary || selectedNode.tags || '暂无摘要' }}</p>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="状态">{{ selectedNode.status === 1 ? '启用' : '停用' }}</el-descriptions-item>
            <el-descriptions-item label="类型">{{ selectedNode.itemType || '-' }}</el-descriptions-item>
            <el-descriptions-item label="资源ID">{{ selectedNode.resourceId || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-button type="primary" @click="$router.push({ path: '/admin/knowledge', query: { keyword: selectedNode.name } })">进入知识库管理</el-button>
        </template>
        <el-empty v-else description="点击图谱节点查看详情" />
      </aside>
    </div>

    <el-dialog v-model="relationVisible" :title="relationForm.id ? '编辑知识关系' : '新增知识关系'" width="640px">
      <el-form :model="relationForm" label-width="110px">
        <el-form-item label="源条目">
          <el-select v-model="relationForm.sourceItemId" placeholder="请选择源知识条目" clearable filterable class="full-select">
            <el-option v-for="item in knowledgeItems" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标条目">
          <el-select v-model="relationForm.targetItemId" placeholder="请选择目标知识条目" clearable filterable class="full-select">
            <el-option v-for="item in knowledgeItems" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关系类型"><el-input v-model="relationForm.relationType" /></el-form-item>
        <el-form-item label="关系名称"><el-input v-model="relationForm.relationLabel" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="relationForm.description" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="排序/状态">
          <el-input-number v-model="relationForm.sort" :min="0" />
          <el-switch v-model="relationForm.status" :active-value="1" :inactive-value="0" class="ml12" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button v-if="relationForm.id" type="danger" plain @click="removeRelation">删除</el-button>
        <el-button @click="relationVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRelation">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import KnowledgeGraphPanel from '@/components/KnowledgeGraphPanel.vue'
import { adminApi } from '@/api/admin'
import type { KnowledgeGraph, KnowledgeGraphLink, KnowledgeGraphNode, KnowledgeItem, KnowledgeRelation } from '@/types'

const loading = ref(false)
const graph = ref<KnowledgeGraph>({ categories: [], nodes: [], links: [] })
const selectedNode = ref<KnowledgeGraphNode>()
const knowledgeItems = ref<KnowledgeItem[]>([])
const relationVisible = ref(false)
const filters = reactive({ keyword: '', itemType: '' })
const relationForm = reactive<Partial<KnowledgeRelation>>({ relationType: 'RELATED', relationLabel: '相关', status: 1, sort: 0 })

onMounted(async () => {
  await Promise.all([loadKnowledgeItems(), load()])
})

async function load() {
  loading.value = true
  try {
    graph.value = await adminApi.knowledgeFullGraph({
      keyword: filters.keyword || undefined,
      itemType: filters.itemType || undefined
    })
  } finally {
    loading.value = false
  }
}

async function loadKnowledgeItems() {
  const data = await adminApi.knowledgeItems({ current: 1, size: 1000 })
  knowledgeItems.value = data.records
}

function selectNode(node: KnowledgeGraphNode) {
  selectedNode.value = node
}

function openRelation(row?: Partial<KnowledgeRelation>) {
  Object.assign(relationForm, row || { id: undefined, sourceItemId: undefined, targetItemId: undefined, relationType: 'RELATED', relationLabel: '相关', description: '', status: 1, sort: 0 })
  relationVisible.value = true
}

function openRelationByLink(link: KnowledgeGraphLink) {
  const sourceId = Number(String(link.source).replace(/^K/, ''))
  const targetId = Number(String(link.target).replace(/^K/, ''))
  openRelation({
    id: link.rawId,
    sourceItemId: sourceId,
    targetItemId: targetId,
    relationType: link.relationType,
    relationLabel: link.relationLabel,
    description: link.description,
    status: link.status,
    sort: 0
  })
}

async function saveRelation() {
  if (!relationForm.sourceItemId || !relationForm.targetItemId) {
    ElMessage.warning('请选择源条目和目标条目')
    return
  }
  if (relationForm.id) await adminApi.updateKnowledgeRelation(relationForm.id, relationForm)
  else await adminApi.createKnowledgeRelation(relationForm)
  ElMessage.success('保存成功')
  relationVisible.value = false
  await load()
}

async function removeRelation() {
  if (!relationForm.id) return
  await ElMessageBox.confirm('确认删除该知识关系？', '提示')
  await adminApi.deleteKnowledgeRelation(relationForm.id)
  ElMessage.success('删除成功')
  relationVisible.value = false
  await load()
}
</script>
