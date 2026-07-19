<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">知识关系管理</h1>
      <el-select v-model="itemId" placeholder="知识条目名称" clearable filterable class="toolbar-select">
        <el-option v-for="item in knowledgeItems" :key="item.id" :label="item.title" :value="item.id" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column label="源条目" min-width="180">
        <template #default="{ row }">{{ knowledgeTitle(row.sourceItemId) }}</template>
      </el-table-column>
      <el-table-column label="目标条目" min-width="180">
        <template #default="{ row }">{{ knowledgeTitle(row.targetItemId) }}</template>
      </el-table-column>
      <el-table-column prop="relationType" label="关系类型" width="150" />
      <el-table-column prop="relationLabel" label="关系名称" width="140" />
      <el-table-column prop="description" label="说明" min-width="260" show-overflow-tooltip />
      <el-table-column label="状态" width="100">
        <template #default="{ row }"><el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="adminApi.knowledgeRelationStatus(row.id, row.status)" /></template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认删除该关系？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" title="知识关系" width="620px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="源条目">
          <el-select v-model="form.sourceItemId" placeholder="请选择源知识条目" clearable filterable class="full-select">
            <el-option v-for="item in knowledgeItems" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标条目">
          <el-select v-model="form.targetItemId" placeholder="请选择目标知识条目" clearable filterable class="full-select">
            <el-option v-for="item in knowledgeItems" :key="item.id" :label="item.title" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关系类型"><el-input v-model="form.relationType" /></el-form-item>
        <el-form-item label="关系名称"><el-input v-model="form.relationLabel" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="排序/状态">
          <el-input-number v-model="form.sort" :min="0" />
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" class="ml12" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { KnowledgeItem, KnowledgeRelation } from '@/types'

const itemId = ref<number>()
const list = ref<KnowledgeRelation[]>([])
const knowledgeItems = ref<KnowledgeItem[]>([])
const visible = ref(false)
const form = reactive<Partial<KnowledgeRelation>>({ relationType: 'RELATED', relationLabel: '相关', status: 1, sort: 0 })

async function load() {
  list.value = await adminApi.knowledgeRelations({ itemId: itemId.value })
}

async function loadKnowledgeItems() {
  const data = await adminApi.knowledgeItems({ current: 1, size: 1000 })
  knowledgeItems.value = data.records
}

function knowledgeTitle(id?: number) {
  return knowledgeItems.value.find((item) => item.id === id)?.title || `#${id || '-'}`
}

function open(row?: KnowledgeRelation) {
  Object.assign(form, row || { id: undefined, sourceItemId: undefined, targetItemId: undefined, relationType: 'RELATED', relationLabel: '相关', description: '', status: 1, sort: 0 })
  visible.value = true
}

async function save() {
  if (!form.sourceItemId || !form.targetItemId) {
    ElMessage.warning('请选择源条目和目标条目')
    return
  }
  if (form.id) await adminApi.updateKnowledgeRelation(form.id, form)
  else await adminApi.createKnowledgeRelation(form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id: number) {
  await adminApi.deleteKnowledgeRelation(id)
  ElMessage.success('删除成功')
  load()
}

onMounted(async () => {
  await loadKnowledgeItems()
  await load()
})
</script>
