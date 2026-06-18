<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">知识库管理</h1>
      <el-input v-model="keyword" placeholder="标题/摘要/标签" clearable />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open">新增</el-button>
      <el-button :loading="rebuilding" @click="rebuild">重建向量</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="itemType" label="类型" width="150" />
      <el-table-column prop="summary" label="摘要" min-width="260" show-overflow-tooltip />
      <el-table-column prop="tags" label="标签" min-width="180" show-overflow-tooltip />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }"><el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="adminApi.knowledgeItemStatus(row.id, row.status)" /></template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该知识条目？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />

    <el-drawer v-model="visible" size="72%" destroy-on-close>
      <template #header><h2>{{ form.id ? '编辑知识条目' : '新增知识条目' }}</h2></template>
      <el-form :model="form" label-position="top">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <div class="form-grid">
          <el-form-item label="类型"><el-input v-model="form.itemType" placeholder="如 CULTURE_KNOWLEDGE" /></el-form-item>
          <el-form-item label="关联资源ID"><el-input-number v-model="form.resourceId" :min="1" /></el-form-item>
          <el-form-item label="分类ID"><el-input-number v-model="form.categoryId" :min="1" /></el-form-item>
          <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        </div>
        <el-form-item label="摘要"><el-input v-model="form.summary" type="textarea" :rows="3" /></el-form-item>
        <el-form-item label="正文内容"><el-input v-model="form.content" type="textarea" :rows="5" /></el-form-item>
        <el-form-item label="文化内涵"><el-input v-model="form.culturalMeaning" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="旅游价值"><el-input v-model="form.tourismValue" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="标签"><el-input v-model="form.tags" placeholder="多个标签用逗号分隔" /></el-form-item>
        <div class="form-grid">
          <el-form-item label="来源名称"><el-input v-model="form.sourceName" /></el-form-item>
          <el-form-item label="来源链接"><el-input v-model="form.sourceUrl" /></el-form-item>
        </div>
        <el-form-item label="来源说明"><el-input v-model="form.sourceNote" /></el-form-item>
        <el-form-item label="发布状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-drawer>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { KnowledgeItem } from '@/types'

const keyword = ref('')
const list = ref<KnowledgeItem[]>([])
const page = reactive({ current: 1, size: 10, total: 0 })
const visible = ref(false)
const rebuilding = ref(false)
const form = reactive<Partial<KnowledgeItem>>({ status: 1, sort: 0 })

async function load() {
  const data = await adminApi.knowledgeItems({ current: page.current, size: page.size, keyword: keyword.value })
  list.value = data.records
  page.total = data.total
}

function open(row?: KnowledgeItem) {
  Object.assign(form, row || { id: undefined, title: '', itemType: 'CULTURE_KNOWLEDGE', resourceId: undefined, categoryId: undefined, summary: '', content: '', culturalMeaning: '', tourismValue: '', tags: '', sourceName: '平台整理资料', sourceUrl: '', sourceNote: '', sort: 0, status: 1 })
  visible.value = true
}

async function save() {
  if (form.id) await adminApi.updateKnowledgeItem(form.id, form)
  else await adminApi.createKnowledgeItem(form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id: number) {
  await adminApi.deleteKnowledgeItem(id)
  ElMessage.success('删除成功')
  load()
}

async function rebuild() {
  rebuilding.value = true
  try {
    const data = await adminApi.rebuildKnowledgeEmbeddings()
    ElMessage.success(`已重建 ${data.count} 条知识向量`)
  } finally {
    rebuilding.value = false
  }
}

onMounted(load)
</script>
