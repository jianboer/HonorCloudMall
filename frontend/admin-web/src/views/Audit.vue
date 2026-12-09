<template>
  <el-card v-loading="loading">
    <template #header>管理操作审计（网关记录 POST/PUT/DELETE /admin/）</template>
    <el-table :data="rows" size="small">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="operatorName" label="操作人" width="100" />
      <el-table-column prop="method" label="方法" width="80" />
      <el-table-column prop="path" label="路径" min-width="220" show-overflow-tooltip />
      <el-table-column prop="action" label="动作" width="120" />
      <el-table-column prop="createdAt" label="时间" width="170" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api'

const loading = ref(false)
const rows = ref([])

onMounted(async () => {
  loading.value = true
  try {
    rows.value = await http.get('/users/admin/audit-logs', { params: { limit: 100 } })
  } finally {
    loading.value = false
  }
})
</script>