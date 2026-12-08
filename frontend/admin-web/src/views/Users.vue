<template>
  <el-card v-loading="loading">
    <el-table :data="users">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="role" label="角色" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="toggle(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const users = ref([])

onMounted(load)

async function load() {
  loading.value = true
  try { users.value = await http.get('/users/admin/list') } finally { loading.value = false }
}

async function toggle(row) {
  const next = row.status === 1 ? 0 : 1
  await http.post(`/users/admin/${row.id}/status?status=${next}`)
  ElMessage.success('已更新')
  load()
}
</script>