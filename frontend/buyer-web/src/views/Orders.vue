<template>
  <div>
    <PageHeader title="我的订单" subtitle="查看进度、支付、售后与物流" />
    <el-card v-loading="loading">
    <el-tabs v-model="statusTab" @tab-change="onTab">
      <el-tab-pane label="全部" name="" />
      <el-tab-pane label="待付款" name="CREATED" />
      <el-tab-pane label="待发货" name="PAID" />
      <el-tab-pane label="待收货" name="SHIPPED" />
      <el-tab-pane label="已完成" name="COMPLETED" />
      <el-tab-pane label="退款中" name="REFUNDING" />
    </el-tabs>
    <el-input v-model="keyword" placeholder="订单号" clearable style="max-width:220px;margin-bottom:12px" @keyup.enter="load" />
    <el-table :data="orders">
      <el-table-column label="订单号" width="200">
        <template #default="{ row }">
          <el-link type="primary" @click="router.push(`/orders/${row.id}`)">{{ row.orderNo }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="payAmount" label="实付" />
      <el-table-column prop="shippingFee" label="运费" width="80" />
      <el-table-column prop="pointsUsed" label="积分" width="70" />
      <el-table-column label="支付剩余" width="120">
        <template #default="{ row }">
          <span v-if="row.status === 'CREATED'" class="countdown">{{ countdownText(row.expireAt) }}</span>
          <span v-else class="muted">—</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" />
      <el-table-column prop="trackingNo" label="物流单号" />
      <el-table-column prop="receiverAddress" label="收货地址" show-overflow-tooltip />
      <el-table-column label="操作" width="380">
        <template #default="{ row }">
          <el-button v-if="row.status !== 'CREATED'" size="small" plain @click="contactCs(row)">客服</el-button>
          <el-button v-if="row.status === 'CREATED'" size="small" type="primary" @click="pay(row.id)">支付</el-button>
          <el-button v-if="row.status === 'CREATED'" size="small" @click="cancel(row.id)">取消</el-button>
          <el-button v-if="row.status === 'PAID'" size="small" type="warning" @click="cancel(row.id)">取消并退款</el-button>
          <el-button v-if="row.status === 'SHIPPED'" size="small" type="success" @click="confirm(row.id)">确认收货</el-button>
          <el-button v-if="row.trackingNo" size="small" @click="logistics(row.id)">物流</el-button>
          <el-button v-if="canAftersale(row)" size="small" @click="afterSale(row)">售后</el-button>
          <el-button v-if="row.status === 'COMPLETED'" size="small" type="primary" link @click="goReview(row)">评价</el-button>
          <el-button v-if="canBuyAgain(row)" size="small" link @click="buyAgain(row)">再次购买</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="page"
      v-model:page-size="size"
      :total="total"
      layout="total, prev, pager, next"
      style="margin-top:16px"
      @current-change="load"
    />
    </el-card>
    <AftersaleApplyDialog ref="aftersaleDialog" />
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, ref } from 'vue'
import { formatCountdown } from '../utils/orderCountdown'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import AftersaleApplyDialog from '../components/AftersaleApplyDialog.vue'

const router = useRouter()
const loading = ref(false)
const orders = ref([])
const statusTab = ref('')
const keyword = ref('')
const page = ref(1)
const size = ref(10)
const total = ref(0)
const aftersaleDialog = ref(null)
const clockTick = ref(0)
let clockTimer = null

function canAftersale(row) {
  return ['PAID', 'SHIPPED', 'COMPLETED', 'REFUNDING'].includes(row.status)
}

onMounted(() => {
  load()
  clockTimer = setInterval(() => { clockTick.value++ }, 1000)
})
onUnmounted(() => {
  if (clockTimer) clearInterval(clockTimer)
})

function countdownText(expireAt) {
  clockTick.value
  return formatCountdown(expireAt) || '—'
}

function canBuyAgain(row) {
  return ['COMPLETED', 'CANCELLED', 'SHIPPED', 'PAID'].includes(row.status)
}

function onTab() {
  page.value = 1
  load()
}

async function load() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    const res = await http.get('/trade/orders', {
      params: {
        status: statusTab.value || undefined,
        keyword: keyword.value || undefined,
        page: page.value,
        size: size.value
      }
    })
    orders.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function logistics(id) {
  router.push(`/orders/${id}/logistics`)
}

async function pay(id) {
  router.push(`/orders/${id}`)
}

async function cancel(id) {
  await http.post(`/trade/orders/${id}/cancel`)
  ElMessage.success('已提交')
  load()
}

async function confirm(id) {
  await http.post(`/trade/orders/${id}/confirm`)
  ElMessage.success('已确认收货')
  load()
}

async function afterSale(row) {
  try {
    await aftersaleDialog.value.open(row.orderNo, { payAmount: row.payAmount })
    ElMessage.success('售后申请已提交')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '提交失败')
  }
}

async function buyAgain(row) {
  try {
    const detail = await http.get(`/trade/orders/${row.id}`)
    for (const line of detail.items || []) {
      await http.post('/trade/cart', { skuId: line.skuId, quantity: line.quantity })
    }
    ElMessage.success('已加入购物车')
    router.push('/cart')
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function contactCs(row) {
  try {
    const existing = await http.get('/aftersale/consults/by-order', { params: { orderId: row.id } })
    if (existing) {
      router.push(`/consults/${existing}`)
      return
    }
    const opened = await http.post('/aftersale/consults', {
      orderId: row.id,
      subject: `订单 ${row.orderNo} 咨询`
    })
    router.push(`/consults/${opened.thread.id}`)
  } catch (e) {
    ElMessage.error(e.message || '无法打开客服')
  }
}

async function goReview(row) {
  try {
    const detail = await http.get(`/trade/orders/${row.id}`)
    const skuId = detail.items?.[0]?.skuId
    if (skuId) {
      const sku = await http.get(`/products/skus/${skuId}`)
      if (sku?.productId) {
        router.push(`/products/${sku.productId}`)
        ElMessage.info('请在页面下方填写商品评价')
        return
      }
    }
    router.push(`/orders/${row.id}`)
  } catch {
    router.push(`/orders/${row.id}`)
  }
}
</script>

<style scoped>
.countdown {
  color: #dc2626;
  font-size: 13px;
  font-weight: 600;
}
.muted {
  color: var(--hc-muted);
}
</style>