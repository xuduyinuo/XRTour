<template>
  <section>
    <div class="admin-toolbar">
      <h1 class="admin-title">类型管理</h1>
      <el-input v-model="keyword" placeholder="名称/编码" clearable />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="open">新增</el-button>
    </div>
    <el-table :data="filteredList" border>
      <el-table-column prop="name" label="类型名称" />
      <el-table-column prop="code" label="类型编码" />
      <el-table-column prop="sort" label="排序" width="100" />
      <el-table-column label="状态" width="120">
        <template #default="{ row }"><el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该类型？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="资源类型">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="编码"><el-input v-model="form.code" placeholder="例如 SCENIC_SPOT" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { ResourceTypeDict } from '@/types'

const keyword = ref('')
const list = ref<ResourceTypeDict[]>([])
const visible = ref(false)
const form = reactive<Partial<ResourceTypeDict>>({ status: 1, sort: 0 })

const filteredList = computed(() => {
  const value = keyword.value.trim().toLowerCase()
  if (!value) return list.value
  return list.value.filter((item) => item.name.toLowerCase().includes(value) || item.code.toLowerCase().includes(value))
})

async function load() {
  list.value = await adminApi.resourceTypes()
}

function open(row?: ResourceTypeDict) {
  Object.assign(form, row || { id: undefined, name: '', code: '', sort: 0, status: 1, remark: '' })
  visible.value = true
}

async function save() {
  if (form.id) await adminApi.updateResourceType(form.id, form)
  else await adminApi.createResourceType(form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(id: number) {
  await adminApi.deleteResourceType(id)
  ElMessage.success('删除成功')
  load()
}

onMounted(load)
</script>
