<template>
  <el-card v-loading="loading">
    <el-alert
      v-if="stats"
      type="info"
      :closable="false"
      style="margin-bottom:12px"
      :title="`Outbox 待发送 ${stats.outboxPending} / 死信 ${stats.outboxDead}；补偿任务 待处理 ${stats.payPostPending} / 死信 ${stats.payPostDead}`"
    />
    <el-tabs v-model="tab" @tab-change="load">
      <el-tab-pane label="Outbox 死信" name="outbox">
        <el-button type="warning" plain size="small" style="margin-bottom:8px" @click="retryAllOutbox">
          批量重试 DEAD
        </el-button>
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
        <p style="color:#909399;margin-bottom:8px">
          支付后销量/积分/发票登记、下单券核销失败时入队，定时重试最多 5 次。
        </p>
        <el-button type="warning" plain size="small" style="margin-bottom:8px" @click="retryAllPayPost">
          批量重试 DEAD
        </el-button>
        <el-table :data="payPostRows">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="orderId" label="订单ID" width="90" />
          <el-table-column prop="taskType" label="类型" width="140" />
          <el-table-column label="详情" min-width="160">
            <template #default="{ row }">
              <span v-if="row.taskType === 'SALES_BUMP'">SKU {{ row.skuId }} × {{ row.quantity }}</span>
              <span v-else-if="row.taskType === 'POINTS_EARN'">用户 {{ row.userId }} +{{ row.pointsDelta }} 分</span>
              <span v-else-if="row.taskType === 'COUPON_MARK'">券 {{ row.refNo }} 用户 {{ row.userId }}</span>
              <span v-else-if="row.taskType === 'INVOICE_PENDING'">订单 {{ row.orderId }} 待开票登记</span>
              <span v-else>—</span>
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
import { useRoute } from 'vue-router'
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const tab = ref(useRoute().query.tab === 'paypost' ? 'paypost' : 'outbox')
const outboxRows = ref([])
const payPostRows = ref([])
const stats = ref(null)

onMounted(async () => {
  stats.value = await http.get('/trade/admin/robustness-stats')
  load()
})

async function loadStats() {
  stats.value = await http.get('/trade/admin/robustness-stats')
}

async function load() {
  loading.value = true
  try {
    if (tab.value === 'outbox') {
      outboxRows.value = await http.get('/trade/admin/outbox')
    } else {
      payPostRows.value = await http.get('/trade/admin/pay-post-tasks')
    }
    await loadStats()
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

async function retryAllOutbox() {
  const n = await http.post('/trade/admin/outbox/retry-dead')
  ElMessage.success(`已重置 ${n} 条 Outbox DEAD`)
  load()
}

async function retryAllPayPost() {
  const n = await http.post('/trade/admin/pay-post-tasks/retry-dead')
  ElMessage.success(`已重置 ${n} 条补偿任务 DEAD`)
  load()
}
</script>