<template>
  <el-card v-loading="loading">
    <template v-if="detail">
      <div class="head">
        <h3>订单 {{ detail.order.orderNo }}</h3>
        <el-tag>{{ detail.order.status }}</el-tag>
      </div>
      <p>实付 ¥{{ detail.order.payAmount }} · 运费 ¥{{ detail.order.shippingFee }} · 积分抵扣 {{ detail.order.pointsUsed }}</p>
      <p v-if="detail.order.status === 'CREATED' && detail.order.expireAt" class="pay-deadline">
        请在 <strong>{{ payCountdown }}</strong> 内完成支付，超时订单将自动取消
      </p>
      <p v-if="detail.order.receiverAddress">收货：{{ detail.order.receiverName }} {{ detail.order.receiverPhone }} {{ detail.order.receiverAddress }}</p>
      <p v-if="detail.order.invoiceTitle">发票：{{ detail.order.invoiceTitle }} {{ detail.order.invoiceTaxNo }}</p>
      <p v-if="detail.order.trackingNo">物流：{{ detail.order.shippingCompany }} {{ detail.order.trackingNo }}</p>
      <el-table :data="detail.items" style="margin-top:12px">
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="skuName" label="规格" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="price" label="单价" width="90" />
        <el-table-column v-if="detail.order.status === 'COMPLETED'" label="评价" width="90">
          <template #default="{ row }">
            <el-button v-if="row.skuId" link type="primary" size="small" @click="goProductReview(row.skuId)">去评价</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-alert
        v-if="detail.order.status === 'COMPLETED'"
        type="success"
        :closable="false"
        show-icon
        style="margin-top:12px"
        title="交易完成，欢迎对商品进行评价，帮助其他买家选购。"
      />
      <div class="actions">
        <template v-if="detail.order.status === 'CREATED'">
          <el-radio-group v-model="payChannel">
            <el-radio value="MOCK">模拟支付</el-radio>
            <el-radio value="WALLET">余额支付</el-radio>
          </el-radio-group>
          <el-button type="primary" :loading="paying" @click="pay">去支付</el-button>
          <el-button @click="cancel">取消订单</el-button>
        </template>
        <el-button v-if="detail.order.status === 'PAID'" type="warning" @click="cancel">取消并退款</el-button>
        <el-button v-if="detail.order.status === 'SHIPPED'" type="success" @click="confirm">确认收货</el-button>
        <el-button v-if="detail.order.trackingNo" @click="goLogistics">查看物流地图</el-button>
        <el-button v-if="showConsult" type="primary" plain @click="contactCs">联系客服</el-button>
        <el-button v-if="canAftersale" @click="openAftersale">申请售后</el-button>
        <el-button v-if="canInvoice" @click="showInvoice = true">补开发票</el-button>
        <el-button v-if="canBuyAgain" @click="buyAgain">再次购买</el-button>
      </div>
      <el-divider />
      <h4>状态流水</h4>
      <el-timeline>
        <el-timeline-item v-for="l in logs" :key="l.id" :timestamp="l.createdAt">
          {{ l.fromStatus || '-' }} → {{ l.toStatus }}（{{ l.operator }}）{{ l.note }}
        </el-timeline-item>
      </el-timeline>
    </template>
    <el-dialog v-model="showInvoice" title="补开发票" width="400px">
      <el-form label-width="80px">
        <el-form-item label="抬头"><el-input v-model="invoiceForm.title" /></el-form-item>
        <el-form-item label="税号"><el-input v-model="invoiceForm.taxNo" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showInvoice = false">取消</el-button>
        <el-button type="primary" @click="applyInvoice">提交</el-button>
      </template>
    </el-dialog>
    <AftersaleApplyDialog ref="aftersaleDialog" />
  </el-card>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import { formatCountdown, isExpired } from '../utils/orderCountdown'
import AftersaleApplyDialog from '../components/AftersaleApplyDialog.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)
const logs = ref([])
const payChannel = ref('MOCK')
const paying = ref(false)
const showInvoice = ref(false)
const invoiceForm = reactive({ title: '', taxNo: '' })
const aftersaleDialog = ref(null)
const payCountdown = ref('')
let countdownTimer = null

const canInvoice = computed(() => {
  const s = detail.value?.order?.status
  return s && ['PAID', 'SHIPPED', 'COMPLETED'].includes(s)
})

const canAftersale = computed(() => {
  const s = detail.value?.order?.status
  return s && ['PAID', 'SHIPPED', 'COMPLETED', 'REFUNDING'].includes(s)
})

const canBuyAgain = computed(() => {
  const s = detail.value?.order?.status
  return s && ['COMPLETED', 'CANCELLED', 'SHIPPED', 'PAID'].includes(s)
})

const showConsult = computed(() => {
  const s = detail.value?.order?.status
  return s && s !== 'CREATED'
})

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await reload()
  countdownTimer = setInterval(tickCountdown, 1000)
})
onUnmounted(() => {
  if (countdownTimer) clearInterval(countdownTimer)
})

function tickCountdown() {
  const exp = detail.value?.order?.expireAt
  if (detail.value?.order?.status === 'CREATED' && exp) {
    payCountdown.value = formatCountdown(exp)
    if (isExpired(exp)) payCountdown.value = '已超时'
  } else {
    payCountdown.value = ''
  }
}

async function reload() {
  loading.value = true
  try {
    const id = route.params.id
    detail.value = await http.get(`/trade/orders/${id}`)
    logs.value = await http.get(`/trade/orders/${id}/logs`)
    invoiceForm.title = detail.value.order.invoiceTitle || ''
    invoiceForm.taxNo = detail.value.order.invoiceTaxNo || ''
    tickCountdown()
  } finally { loading.value = false }
}

async function buyAgain() {
  const items = detail.value?.items || []
  if (!items.length) return
  try {
    for (const line of items) {
      await http.post('/trade/cart', { skuId: line.skuId, quantity: line.quantity })
    }
    ElMessage.success('已加入购物车')
    router.push('/cart')
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function pay() {
  if (paying.value) return
  paying.value = true
  try {
    await http.post(
      `/trade/orders/${route.params.id}/pay`,
      {},
      {
        params: { payChannel: payChannel.value },
        headers: { 'X-Idempotent-Key': newIdempotentKey() }
      }
    )
    ElMessage.success('支付成功')
    await reload()
  } catch (e) {
    ElMessage.error(e.message || '支付失败，请检查余额或稍后重试')
  } finally {
    paying.value = false
  }
}

async function cancel() {
  await http.post(`/trade/orders/${route.params.id}/cancel`)
  ElMessage.success('已提交')
  reload()
}

async function confirm() {
  await http.post(`/trade/orders/${route.params.id}/confirm`)
  ElMessage.success('已确认收货')
  reload()
}

function goLogistics() {
  router.push(`/orders/${route.params.id}/logistics`)
}

async function goProductReview(skuId) {
  try {
    const sku = await http.get(`/products/skus/${skuId}`)
    if (sku?.productId) router.push(`/products/${sku.productId}`)
  } catch (e) {
    ElMessage.error(e.message || '无法打开商品页')
  }
}

async function contactCs() {
  const orderId = Number(route.params.id)
  if (!orderId) return
  try {
    const existing = await http.get('/aftersale/consults/by-order', { params: { orderId } })
    if (existing) {
      router.push(`/consults/${existing}`)
      return
    }
    const opened = await http.post('/aftersale/consults', {
      orderId,
      subject: `订单 ${detail.value?.order?.orderNo} 咨询`,
      content: ''
    })
    router.push(`/consults/${opened.thread.id}`)
  } catch (e) {
    ElMessage.error(e.message || '无法打开客服会话')
  }
}

async function openAftersale() {
  try {
    await aftersaleDialog.value.open(detail.value.order.orderNo)
    ElMessage.success('售后申请已提交')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '提交失败')
  }
}

async function applyInvoice() {
  await http.post('/trade/invoices', {
    orderId: Number(route.params.id),
    title: invoiceForm.title,
    taxNo: invoiceForm.taxNo || null
  })
  ElMessage.success('发票申请已提交')
  showInvoice.value = false
}
</script>

<style scoped>
.head { display: flex; align-items: center; gap: 12px; }
.pay-deadline { color: #dc2626; font-size: 14px; }
.actions { margin-top: 16px; display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
</style>