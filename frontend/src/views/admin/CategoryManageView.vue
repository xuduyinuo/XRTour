<template>
  <section>
    <div class="admin-toolbar"><h1 class="admin-title">分类管理</h1><el-button type="primary" @click="open">新增</el-button></div>
    <el-table :data="list" border>
      <el-table-column prop="name" label="分类名称" />
      <el-table-column prop="code" label="编码" />
      <el-table-column prop="sort" label="排序" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="170" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="open(row)">编辑</el-button>
          <el-popconfirm title="确认逻辑删除该分类？" @confirm="remove(row.id)">
            <template #reference><el-button link type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="visible" title="分类">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="编码"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="visible = false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/admin'
import type { Category } from '@/types'

const list = ref<Category[]>([])
const visible = ref(false)
const form = reactive<Partial<Category>>({ status: 1, sort: 0 })
async function load() { list.value = await adminApi.categories() }
function open(row?: Category) {
  Object.assign(form, row || { id: undefined, name: '', code: '', sort: 0, status: 1, remark: '' })
  visible.value = true
}
async function save() {
  if (form.id) await adminApi.updateCategory(form.id, form)
  else await adminApi.createCategory(form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}
async function remove(id: number) {
  await adminApi.deleteCategory(id)
  ElMessage.success('删除成功')
  load()
}
onMounted(load)
</script>
