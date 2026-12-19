<template>
  <el-card v-loading="loading">
    <el-select v-model="status" placeholder="状态" clearable @change="() => { page = 1; load() }" style="margin-bottom:12px;margin-right:12px">
      <el-option label="待支付" value="CREATED" />
      <el-option label="已支付" value="PAID" />
      <el-option label="已发货" value="SHIPPED" />
      <el-option label="已完成" value="COMPLETED" />
    </el-select>
    <el-button type="primary" plain @click="exportCsv">导出 CSV</el-button>
    <el-table :data="orders">
      <el-table-column prop="orderNo" label="订单号" />
      <el-table-column prop="payAmount" label="实付" />
      <el-table-column prop="shippingFee" label="运费" width="80" />
      <el-table-column prop="pointsUsed" label="积分" width="70" />
      <el-table-column prop="expireAt" label="支付截止" width="160" />
      <el-table-column prop="status" label="状态" />
      <el-table-column label="发货" width="280">
        <template #default="{ row }">
          <template v-if="row.status === 'PAID'">
            <el-input v-model="shipForm[row.id].company" placeholder="快递公司" size="small" style="width:100px" />
            <el-input v-model="shipForm[row.id].tracking" placeholder="单号" size="small" style="width:100px;margin:0 8px" />
            <el-button size="small" type="primary" @click="ship(row.id)">发货</el-button>
          </template>
          <span v-else>{{ row.trackingNo || '-' }}</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="page"
      :page-size="size"
      :total="total"
      layout="total, prev, pager, next"
      style="margin-top:12px"
      @current-change="load"
    />
  </el-card>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const loading = ref(false)
const orders = ref([])
const initial = useRoute().query.status
const status = ref(initial === 'all' ? '' : initial === 'CREATED' ? 'CREATED' : 'PAID')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const shipForm = reactive({})

onMounted(load)

async function load() {
  loading.value = true
  try {
    const res = await http.get('/trade/admin/orders', {
      params: { status: status.value || undefined, page: page.value, size: size.value }
    })
    orders.value = res.records || []
    total.value = res.total || 0
    for (const o of orders.value) {
      shipForm[o.id] = shipForm[o.id] || { company: '顺丰', tracking: '' }
    }
  } finally {
    loading.value = false
  }
}

async function ship(id) {
  const f = shipForm[id]
  await http.post(
    `/trade/admin/orders/${id}/ship`,
    { shippingCompany: f.company, trackingNo: f.tracking },
    { headers: { 'X-Idempotent-Key': newIdempotentKey() } }
  )
  ElMessage.success('已发货')
  load()
}

async function exportCsv() {
  const token = localStorage.getItem('admin_token')
  const qs = new URLSearchParams()
  if (status.value) qs.set('status', status.value)
  qs.set('limit', '2000')
  const res = await fetch(`/api/trade/admin/orders/export?${qs}`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {}
  })
  if (!res.ok) {
    ElMessage.error('导出失败')
    return
  }
  const blob = await res.blob()
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'orders.csv'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出')
}
</script>