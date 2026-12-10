<template>
  <el-card v-loading="loading">
    <el-alert v-if="returnAddress" type="info" :closable="false" show-icon style="margin-bottom:12px" :title="'平台退货地址：' + returnAddress" />
    <template #header>我的售后</template>
    <el-table :data="list">
      <el-table-column prop="orderNo" label="订单号" />
      <el-table-column prop="reason" label="原因" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="refundType" label="类型" width="90" />
      <el-table-column prop="refundAmount" label="退款额" width="90" />
      <el-table-column prop="createdAt" label="申请时间" width="170" />
      <el-table-column label="进度" width="90">
        <template #default="{ row }">
          <el-button size="small" link type="primary" @click="openTimeline(row.id)">时间轴</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="dlg" title="售后进度" width="480">
      <el-timeline v-if="timeline.length">
        <el-timeline-item v-for="(t, i) in timeline" :key="i" :timestamp="t.createdAt">
          <strong>{{ t.status }}</strong> — {{ t.note }}
        </el-timeline-item>
      </el-timeline>
      <p v-else>暂无进度记录</p>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const list = ref([])
const dlg = ref(false)
const timeline = ref([])
const returnAddress = ref('')

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  try {
    returnAddress.value = await http.get('/trade/settings/return-address')
  } catch { /* ignore */ }
  loading.value = true
  try {
    list.value = await http.get('/aftersale/requests')
  } finally { loading.value = false }
})

async function openTimeline(id) {
  timeline.value = await http.get(`/aftersale/requests/${id}/timeline`)
  dlg.value = true
}
</script>