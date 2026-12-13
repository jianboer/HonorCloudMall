<template>
  <el-card v-loading="loading">
    <template v-if="detail">
      <div class="head">
        <h3>订单 {{ detail.order.orderNo }}</h3>
        <el-tag>{{ detail.order.status }}</el-tag>
        <el-tag v-if="detail.order.giftMode === 1" type="danger" effect="plain" round>礼盒</el-tag>
        <el-tag v-if="detail.order.deliveryPreference === 'FLEX'" type="success" effect="plain" round>闲时达</el-tag>
        <el-tag v-if="detail.order.lateCompensation === 1" type="warning" effect="plain" round>慢必赔</el-tag>
      </div>
      <p>
        实付
        <template v-if="hidePrices">礼品单 · 价格已隐藏</template>
        <template v-else>¥{{ detail.order.payAmount }} · 运费 ¥{{ detail.order.shippingFee }} · 积分抵扣 {{ detail.order.pointsUsed }}</template>
      </p>
      <p v-if="Number(detail.order.flexDeliveryDiscount) > 0" class="flex-tip">闲时达已减免运费 ¥{{ detail.order.flexDeliveryDiscount }}</p>
      <p v-if="detail.order.lateCompensation === 1" class="flex-tip">已开通慢必赔：超时未发/延误可赔 50 积分（演示规则）</p>
      <p v-if="detail.order.preferredDeliveryDate" class="flex-tip">期望送达：{{ detail.order.preferredDeliveryDate }}</p>
      <p v-if="detail.order.status === 'CREATED' && detail.order.expireAt" class="pay-deadline">
        请在 <strong>{{ payCountdown }}</strong> 内完成支付，超时订单将自动取消
      </p>
      <el-alert
        v-if="detail.order.status === 'PAID'"
        type="info"
        :closable="false"
        show-icon
        style="margin-top:8px"
        title="规格后悔锁：支付后 30 分钟内且未发货可换一次；同价免费，更高价补差、更低价退差（余额）"
      />
      <p v-if="detail.order.receiverAddress">收货：{{ detail.order.receiverName }} {{ detail.order.receiverPhone }} {{ detail.order.receiverAddress }}</p>
      <p v-if="detail.order.giftMode === 1 && detail.order.giftMessage" class="gift-msg">礼品卡：「{{ detail.order.giftMessage }}」</p>
      <p v-if="detail.order.invoiceTitle">发票：{{ detail.order.invoiceTitle }} {{ detail.order.invoiceTaxNo }}</p>
      <p v-if="detail.order.trackingNo">物流：{{ detail.order.shippingCompany }} {{ detail.order.trackingNo }}</p>
      <el-table :data="detail.items" style="margin-top:12px">
        <el-table-column prop="productName" label="商品" />
        <el-table-column prop="skuName" label="规格" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column v-if="!hidePrices" prop="price" label="单价" width="90" />
        <el-table-column v-if="detail.order.status === 'PAID'" label="换规格" width="100">
          <template #default="{ row }">
            <el-button
              v-if="row.specSwapped !== 1"
              link
              type="warning"
              size="small"
              @click="openSpecSwap(row)"
            >
              换规格
            </el-button>
            <el-tag v-else size="small" type="info" effect="plain">已换过</el-tag>
          </template>
        </el-table-column>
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

      <el-card v-if="showChecklist" class="checklist" shadow="never">
        <template #header>
          <div class="checklist-head">
            <strong>开箱 / 首次使用清单</strong>
            <span>{{ checklistDone }}/{{ checklist.length }}</span>
          </div>
        </template>
        <div v-if="checklistVideo" class="unbox-video">
          <p class="unbox-video__title">{{ checklistVideoTitle }}</p>
          <video
            class="unbox-video__player"
            :src="checklistVideo"
            controls
            playsinline
            preload="metadata"
          />
        </div>
        <el-checkbox-group v-model="checklistChecked">
          <div v-for="t in checklist" :key="t.id" class="check-row">
            <el-checkbox :label="t.id">{{ t.text }}</el-checkbox>
          </div>
        </el-checkbox-group>
      </el-card>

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
        <el-button v-if="upsellItems.length" type="danger" plain @click="upsellOpen = true">换购好物</el-button>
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

    <el-dialog v-model="specSwapOpen" title="规格后悔锁 · 换规格" width="460px">
      <p class="upsell-tip">{{ specSwapInfo?.reason || '加载中…' }}</p>
      <p v-if="specSwapInfo?.remainingSeconds != null" class="pay-deadline">
        剩余窗口约 {{ Math.max(0, Math.floor(specSwapInfo.remainingSeconds / 60)) }} 分
        {{ Math.max(0, specSwapInfo.remainingSeconds % 60) }} 秒（未发货才可换）
      </p>
      <el-radio-group
        v-if="specSwapInfo?.options?.length"
        v-model="pickedSwapSkuId"
        class="spec-options"
      >
        <el-radio
          v-for="opt in specSwapInfo.options"
          :key="opt.skuId"
          :value="opt.skuId"
          :disabled="!opt.eligible"
          border
          class="spec-opt"
        >
          {{ opt.skuName }} · ¥{{ opt.price }}
          <el-tag v-if="opt.current" size="small" effect="plain">当前</el-tag>
          <el-tag v-else-if="opt.eligible" size="small" type="success" effect="plain">可换</el-tag>
          <el-tag v-else size="small" type="info" effect="plain">不可换</el-tag>
          <span class="stock">{{ opt.hint || `库存 ${opt.stock}` }}</span>
        </el-radio>
      </el-radio-group>
      <p v-if="pickedSwapHint" class="settle-hint">{{ pickedSwapHint }}</p>
      <template #footer>
        <el-button @click="specSwapOpen = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="!specSwapInfo?.canSwap || !pickedSwapSkuId"
          :loading="specSwapping"
          @click="confirmSpecSwap"
        >
          确认更换
        </el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="upsellOpen" title="支付成功 · 超值换购" size="420px">
      <p class="upsell-tip">{{ upsellExplanation || '再加一点钱，把强相关配套带回家' }}</p>
      <div v-for="item in upsellItems" :key="item.skuId" class="upsell-item">
        <img :src="item.coverUrl || 'https://placehold.co/64x64?text=P'" alt="" />
        <div class="upsell-meta">
          <strong>{{ item.name }}</strong>
          <p>{{ item.reason }}</p>
          <div class="upsell-price">
            <span>+¥{{ item.price }}</span>
            <el-tag size="small" effect="plain" round>{{ channelLabel(item.channel) }}</el-tag>
          </div>
        </div>
        <el-button type="warning" size="small" :loading="upsellingSku === item.skuId" @click="addUpsell(item)">
          换购加购
        </el-button>
      </div>
      <el-button v-if="upsellItems.length" type="primary" style="width:100%;margin-top:12px" @click="addAllUpsell">
        全部加购并去购物车
      </el-button>
    </el-drawer>
  </el-card>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import { formatCountdown, isExpired } from '../utils/orderCountdown'
import { buildUnboxingChecklist } from '../utils/unboxingChecklist'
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
const checklist = ref([])
const checklistChecked = ref([])
const checklistVideo = ref('')
const checklistVideoTitle = ref('')
const upsellOpen = ref(false)
const upsellItems = ref([])
const upsellExplanation = ref('')
const upsellingSku = ref(null)
const specSwapOpen = ref(false)
const specSwapInfo = ref(null)
const specSwapItemId = ref(null)
const pickedSwapSkuId = ref(null)
const specSwapping = ref(false)
const pickedSwapHint = computed(() => {
  const opt = (specSwapInfo.value?.options || []).find((o) => o.skuId === pickedSwapSkuId.value)
  return opt?.hint || ''
})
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

const hidePrices = computed(() => detail.value?.order?.hidePriceOnReceipt === 1)

const showChecklist = computed(() => {
  const s = detail.value?.order?.status
  return s && ['PAID', 'SHIPPED', 'COMPLETED'].includes(s) && checklist.value.length
})

const checklistDone = computed(() => checklistChecked.value.length)

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await reload()
  countdownTimer = setInterval(tickCountdown, 1000)
})
onUnmounted(() => {
  if (countdownTimer) clearInterval(countdownTimer)
})

watch(checklistChecked, (val) => {
  const orderId = route.params.id
  if (!orderId) return
  localStorage.setItem(`order_checklist_${orderId}`, JSON.stringify(val || []))
})

function channelLabel(ch) {
  return ({ SAME: '同类兴趣', RELATED: '关联配套', COOCCUR: '常一起买', HOT: '热销' })[ch] || (ch || '推荐')
}

function tickCountdown() {
  const exp = detail.value?.order?.expireAt
  if (detail.value?.order?.status === 'CREATED' && exp) {
    payCountdown.value = formatCountdown(exp)
    if (isExpired(exp)) payCountdown.value = '已超时'
  } else {
    payCountdown.value = ''
  }
}

function hydrateChecklist() {
  const items = detail.value?.items || []
  const built = buildUnboxingChecklist(items)
  checklist.value = built.tasks || built || []
  checklistVideo.value = built.videoUrl || ''
  checklistVideoTitle.value = built.videoTitle || '开箱要点'
  const saved = localStorage.getItem(`order_checklist_${route.params.id}`)
  try {
    checklistChecked.value = saved ? JSON.parse(saved) : []
  } catch {
    checklistChecked.value = []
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
    hydrateChecklist()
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

async function loadUpsell() {
  const skuIds = (detail.value?.items || []).map((i) => i.skuId).filter(Boolean)
  if (!skuIds.length) {
    upsellItems.value = []
    return
  }
  try {
    const res = await http.get('/search/recommend/checkout-related', {
      params: { skuIds: skuIds.join(','), limit: 4 }
    })
    upsellItems.value = res?.items || []
    upsellExplanation.value = res?.explanation || ''
  } catch {
    upsellItems.value = []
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
    await loadUpsell()
    if (upsellItems.value.length) upsellOpen.value = true
  } catch (e) {
    ElMessage.error(e.message || '支付失败，请检查余额或稍后重试')
  } finally {
    paying.value = false
  }
}

async function addUpsell(item) {
  upsellingSku.value = item.skuId
  try {
    await http.post('/trade/cart', { skuId: item.skuId, quantity: 1 })
    ElMessage.success(`已换购加购：${item.name}`)
  } catch (e) {
    ElMessage.error(e.message || '加购失败')
  } finally {
    upsellingSku.value = null
  }
}

async function addAllUpsell() {
  try {
    for (const item of upsellItems.value) {
      await http.post('/trade/cart', { skuId: item.skuId, quantity: 1 })
    }
    ElMessage.success('已全部加购')
    upsellOpen.value = false
    router.push('/cart')
  } catch (e) {
    ElMessage.error(e.message || '加购失败')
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

async function openSpecSwap(row) {
  specSwapItemId.value = row.id
  pickedSwapSkuId.value = null
  specSwapInfo.value = null
  specSwapOpen.value = true
  try {
    specSwapInfo.value = await http.get(
      `/trade/orders/${route.params.id}/items/${row.id}/spec-swap`
    )
    const first = (specSwapInfo.value?.options || []).find((o) => o.eligible)
    if (first) pickedSwapSkuId.value = first.skuId
  } catch (e) {
    ElMessage.error(e.message || '无法加载可换规格')
    specSwapOpen.value = false
  }
}

async function confirmSpecSwap() {
  if (!specSwapItemId.value || !pickedSwapSkuId.value) return
  const hint = pickedSwapHint.value || '确认更换该规格？'
  try {
    await ElMessageBox.confirm(hint + '（差额走余额）', '确认换规格', {
      type: 'warning',
      confirmButtonText: '确认',
      cancelButtonText: '取消'
    })
  } catch {
    return
  }
  specSwapping.value = true
  try {
    detail.value = await http.post(
      `/trade/orders/${route.params.id}/items/${specSwapItemId.value}/spec-swap`,
      { newSkuId: pickedSwapSkuId.value }
    )
    ElMessage.success(pickedSwapHint.value ? `规格已更换 · ${pickedSwapHint.value}` : '规格已更换')
    specSwapOpen.value = false
    logs.value = await http.get(`/trade/orders/${route.params.id}/logs`)
  } catch (e) {
    ElMessage.error(e.message || '换规格失败（补差价请先确保余额充足）')
  } finally {
    specSwapping.value = false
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
    await aftersaleDialog.value.open(detail.value.order.orderNo, {
      payAmount: detail.value.order.payAmount
    })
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
.head { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.pay-deadline { color: #dc2626; font-size: 14px; }
.actions { margin-top: 16px; display: flex; flex-wrap: wrap; gap: 8px; align-items: center; }
.flex-tip { font-size: 13px; color: var(--hc-muted); margin: 4px 0; }
.gift-msg {
  padding: 10px 12px;
  background: #fff7ed;
  border-radius: 8px;
  color: #9a3412;
}
.checklist { margin-top: 16px; }
.checklist-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.check-row { margin-bottom: 6px; }
.unbox-video {
  margin-bottom: 12px;
  padding: 10px;
  border-radius: 10px;
  background: #0f172a0a;
}
.unbox-video__title {
  margin: 0 0 8px;
  font-size: 13px;
  color: var(--hc-muted);
}
.unbox-video__player {
  width: 100%;
  max-height: 220px;
  border-radius: 8px;
  background: #000;
}
.upsell-tip { color: var(--hc-muted); font-size: 13px; margin: 0 0 12px; }
.upsell-item {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.upsell-item img {
  width: 56px;
  height: 56px;
  object-fit: cover;
  border-radius: 8px;
  background: #f3f4f6;
}
.upsell-meta { flex: 1; min-width: 0; }
.upsell-meta p { margin: 2px 0 4px; font-size: 12px; color: var(--hc-muted); }
.upsell-price {
  display: flex;
  gap: 8px;
  align-items: center;
  color: #dc2626;
  font-weight: 700;
}
.spec-options {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}
.spec-opt {
  width: 100%;
  margin: 0 !important;
  height: auto;
  padding: 10px 12px;
}
.stock {
  margin-left: 8px;
  font-size: 12px;
  color: var(--hc-muted);
}
.settle-hint {
  margin: 12px 0 0;
  font-size: 13px;
  color: #b45309;
}
</style>
