<template>
  <el-card v-loading="loading">
    <el-tabs v-model="tab" @tab-change="load">
      <el-tab-pane label="Outbox 死信" name="outbox">
        <el-table :data="outboxRows">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="topic" label="路由键" width="120" />
          <el-table-column prop="payload" label="载荷" />
          <el-table-column prop="status" label="状态" width="90" />
          <el-table-column prop="retryCount" label="重试" width="70" />
          <el-table-column prop="lastError" label="错误" show-overflow-tooltip />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button size="small" @click="resendOutbox(row.id)">重发</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="支付后补偿" name="paypost">
        <p style="color:#909399;margin-bottom:8px">支付成功后销量更新、积分发放失败时入队，定时重试最多 5 次。</p>
        <el-table :data="payPostRows">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="orderId" label="订单ID" width="90" />
          <el-table-column prop="taskType" label="类型" width="120" />
          <el-table-column label="详情" min-width="140">
            <template #default="{ row }">
              <span v-if="row.taskType === 'SALES_BUMP'">SKU {{ row.skuId }} × {{ row.quantity }}</span>
              <span v-else>用户 {{ row.userId }} +{{ row.pointsDelta }} 分</span>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90" />
          <el-table-column prop="retryCount" label="重试" width="70" />
          <el-table-column prop="lastError" label="错误" show-overflow-tooltip />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button size="small" @click="retryPayPost(row.id)">重试</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const tab = ref('outbox')
const outboxRows = ref([])
const payPostRows = ref([])

onMounted(load)

async function load() {
  loading.value = true
  try {
    if (tab.value === 'outbox') {
      outboxRows.value = await http.get('/trade/admin/outbox')
    } else {
      payPostRows.value = await http.get('/trade/admin/pay-post-tasks')
    }
  } finally {
    loading.value = false
  }
}

async function resendOutbox(id) {
  await http.post(`/trade/admin/outbox/${id}/resend`)
  ElMessage.success('已重置为待发送')
  load()
}

async function retryPayPost(id) {
  await http.post(`/trade/admin/pay-post-tasks/${id}/retry`)
  ElMessage.success('已触发重试')
  load()
}
</script>