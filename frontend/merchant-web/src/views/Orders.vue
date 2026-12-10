<template>
  <el-card v-loading="loading">
    <template #header>本店订单</template>
    <el-select v-model="status" clearable placeholder="状态" style="width:140px;margin-bottom:12px" @change="() => { page = 1; load() }">
      <el-option label="待发货" value="PAID" />
      <el-option label="已发货" value="SHIPPED" />
      <el-option label="已完成" value="COMPLETED" />
    </el-select>
    <el-button type="primary" plain style="margin-left:8px;margin-bottom:12px" @click="exportCsv">导出 CSV</el-button>
    <el-table :data="orders">
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column prop="payAmount" label="实付" width="100" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="shippingFee" label="运费" width="80" />
      <el-table-column prop="pointsUsed" label="积分抵" width="80" />
      <el-table-column label="履约" width="120">
        <template #default="{ row }">
          <el-button link size="small" @click="loadFf(row.id)">查看</el-button>
          <div v-if="fulfillments[row.id]">{{ fulfillments[row.id].status }}</div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="{ row }">
          <template v-if="row.status === 'PAID'">
            <el-input v-model="shipForm[row.id].company" placeholder="物流公司" size="small" style="width:100px" />
            <el-input v-model="shipForm[row.id].tracking" placeholder="单号" size="small" style="width:100px;margin:0 4px" />
            <el-button size="small" type="primary" @click="ship(row.id)">发货</el-button>
          </template>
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
import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams, newIdempotentKey } from '../api'

const loading = ref(false)
const orders = ref([])
const status = ref('PAID')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const shipForm = reactive({})
const fulfillments = reactive({})

onMounted(() => {
  load()
  window.addEventListener('merchant-shop-changed', load)
})
onUnmounted(() => window.removeEventListener('merchant-shop-changed', load))

async function load() {
  loading.value = true
  try {
    const res = await http.get('/merchant/orders', {
      params: merchantShopParams({ status: status.value || undefined, page: page.value, size: size.value })
    })
    orders.value = res.records || []
    total.value = res.total || 0
    for (const o of orders.value) {
      if (!shipForm[o.id]) shipForm[o.id] = { company: '顺丰', tracking: '' }
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function loadFf(orderId) {
  const ff = await http.get(`/merchant/orders/${orderId}/fulfillments`, { params: merchantShopParams() })
  fulfillments[orderId] = ff?.[0] || { status: '未知' }
}

async function ship(orderId) {
  const f = shipForm[orderId]
  await http.post(
    `/merchant/orders/${orderId}/ship`,
    { shippingCompany: f.company, trackingNo: f.tracking },
    { params: merchantShopParams(), headers: { 'X-Idempotent-Key': newIdempotentKey() } }
  )
  ElMessage.success('已发货')
  load()
}

async function exportCsv() {
  const token = localStorage.getItem('merchant_token')
  const qs = new URLSearchParams()
  if (status.value) qs.set('status', status.value)
  const shopParams = merchantShopParams()
  if (shopParams.shopId) qs.set('shopId', String(shopParams.shopId))
  const res = await fetch(`/api/merchant/orders/export?${qs}`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {}
  })
  const blob = await res.blob()
  const a = document.createElement('a')
  a.href = URL.createObjectURL(blob)
  a.download = 'merchant-orders.csv'
  a.click()
  ElMessage.success('已导出')
}
</script>