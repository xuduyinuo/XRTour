<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">通知管理</h1>
      <el-input v-model="keyword" placeholder="标题/内容" clearable />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="title" label="标题" width="180" />
      <el-table-column prop="content" label="内容" min-width="320" show-overflow-tooltip />
      <el-table-column prop="sort" label="排序" width="90" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="adminApi.noticeStatus(row.id, row.status)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该通知？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />

    <el-dialog v-model="visible" title="通知" width="680px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="排序/状态">
          <el-input-number v-model="form.sort" />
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
import type { Notice } from '@/types'

const keyword = ref('')
const list = ref<Notice[]>([])
const page = reactive({ current: 1, size: 10, total: 0 })
const visible = ref(false)
const form = reactive<Partial<Notice>>({ status: 1, sort: 0 })

async function load() {
  const data = await adminApi.notices({ current: page.current, size: page.size, keyword: keyword.value })
  list.value = data.records
  page.total = data.total
}

function open(row?: Notice) {
  Object.assign(form, row || { id: undefined, title: '', content: '', sort: 0, status: 1 })
  visible.value = true
}

async function save() {
  if (form.id) await adminApi.updateNotice(form.id, form)
  else await adminApi.createNotice(form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id: number) {
  await adminApi.deleteNotice(id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
