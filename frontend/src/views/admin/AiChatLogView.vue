<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">AI 问答日志</h1>
      <el-input v-model="userName" placeholder="用户名称/游客" clearable />
      <el-input v-model="sessionId" placeholder="会话ID" clearable />
      <el-button type="primary" @click="search">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
      <el-button @click="exportLogs">导出日志</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="createTime" label="时间" width="170" />
      <el-table-column prop="userName" label="用户名称" width="120">
        <template #default="{ row }">{{ row.userName || '游客' }}</template>
      </el-table-column>
      <el-table-column prop="sessionId" label="会话ID" width="180" show-overflow-tooltip />
      <el-table-column label="记录" min-width="520" show-overflow-tooltip>
        <template #default="{ row }">
          <code class="chat-log-record">{{ row.recordJson || buildRecord(row) }}</code>
        </template>
      </el-table-column>
      <el-table-column prop="matchedItemIds" label="命中知识ID" width="190">
        <template #default="{ row }"><span class="single-line-cell">{{ row.matchedItemIds || '-' }}</span></template>
      </el-table-column>
      <el-table-column prop="ip" label="IP" width="130" />
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="exportSession(row)">导出会话</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { AiChatLog } from '@/types'

const list = ref<AiChatLog[]>([])
const userName = ref('')
const sessionId = ref('')
const page = reactive({ current: 1, size: 10, total: 0 })

async function load() {
  const data = await adminApi.aiChatLogs({ current: page.current, size: page.size, userName: userName.value || undefined, sessionId: sessionId.value || undefined })
  list.value = data.records
  page.total = data.total
}

function search() {
  page.current = 1
  load()
}

function resetSearch() {
  userName.value = ''
  sessionId.value = ''
  search()
}

async function exportLogs() {
  const blob = await adminApi.exportAiChatLogs({ userName: userName.value || undefined, sessionId: sessionId.value || undefined })
  downloadBlob(blob, `ai-chat-logs-${new Date().toISOString().slice(0, 10)}.csv`)
  ElMessage.success('导出成功')
}

function exportSession(row: AiChatLog) {
  if (!row.sessionId) {
    ElMessage.warning('该记录缺少会话ID')
    return
  }
  const payload = {
    sessionId: row.sessionId,
    userName: row.userName || '游客',
    createTime: row.createTime,
    ip: row.ip,
    matchedItemIds: row.matchedItemIds ? row.matchedItemIds.split(',').map(item => item.trim()).filter(Boolean) : [],
    records: parseRecordJson(row)
  }
  downloadJson(payload, `ai-chat-session-${row.sessionId}.json`)
  ElMessage.success('会话导出成功')
}

function downloadJson(data: unknown, filename: string) {
  downloadBlob(new Blob([JSON.stringify(data, null, 2)], { type: 'application/json;charset=utf-8' }), filename)
}

function downloadBlob(blob: Blob, filename: string) {
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}

function buildRecord(row: AiChatLog) {
  return JSON.stringify({ question: row.question || '', answer: row.answer || '' })
}

function parseRecordJson(row: AiChatLog) {
  try {
    return JSON.parse(row.recordJson || buildRecord(row))
  } catch {
    return [{ question: row.question || '', answer: row.answer || '' }]
  }
}

onMounted(load)
</script>
