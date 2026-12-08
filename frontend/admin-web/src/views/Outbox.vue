<template>
  <el-card v-loading="loading">
    <template #header>Outbox 消息（待发送 / 死信）</template>
    <el-table :data="rows">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="topic" label="路由键" width="120" />
      <el-table-column prop="payload" label="载荷" />
      <el-table-column prop="status" label="状态" width="90" />
      <el-table-column prop="retryCount" label="重试" width="70" />
      <el-table-column prop="lastError" label="错误" show-overflow-tooltip />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" @click="resend(row.id)">重发</el-button>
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
const rows = ref([])

onMounted(load)

async function load() {
  loading.value = true
  try {
    rows.value = await http.get('/trade/admin/outbox')
  } finally {
    loading.value = false
  }
}

async function resend(id) {
  await http.post(`/trade/admin/outbox/${id}/resend`)
  ElMessage.success('已重置为待发送')
  load()
}
</script>