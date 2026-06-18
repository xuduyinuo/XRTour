<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">用户管理</h1>
      <el-input v-model="keyword" placeholder="账号/昵称" clearable />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="openCreate">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="username" label="账号" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="role" label="角色" />
      <el-table-column prop="status" label="状态">
        <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="edit(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该用户？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination v-model:current-page="page.current" :page-size="page.size" :total="page.total" layout="prev, pager, next" @current-change="load" />
    <el-dialog v-model="visible" title="用户">
      <el-form :model="form" label-width="90px">
        <el-form-item label="账号"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item>
        <el-form-item v-if="!form.id" label="密码"><el-input v-model="form.password" /></el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="角色"><el-select v-model="form.role"><el-option label="USER" value="USER" /><el-option label="ADMIN" value="ADMIN" /></el-select></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { UserInfo } from '@/types'

const keyword = ref('')
const list = ref<UserInfo[]>([])
const page = reactive({ current: 1, size: 10, total: 0 })
const visible = ref(false)
const form = reactive<Partial<UserInfo> & { password?: string }>({ role: 'USER', status: 1 })

async function load() {
  const data = await adminApi.users({ current: page.current, size: page.size, keyword: keyword.value })
  list.value = data.records
  page.total = data.total
}
function openCreate() {
  Object.assign(form, { id: undefined, username: '', password: '123456', nickname: '', role: 'USER', status: 1 })
  visible.value = true
}
function edit(row: UserInfo) {
  Object.assign(form, row)
  visible.value = true
}
async function save() {
  if (form.id) await adminApi.updateUser(form.id, form)
  else await adminApi.createUser(form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}
async function remove(id: number) {
  await adminApi.deleteUser(id)
  ElMessage.success('删除成功')
  load()
}
onMounted(load)
</script>
