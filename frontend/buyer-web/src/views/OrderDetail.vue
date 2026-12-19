<template>
  <section class="order-space" v-loading="loading">
    <header class="order-heading">
      <h1>订单详情</h1>
      <router-link to="/orders">← 我的订单</router-link>
    </header>
    <el-empty v-if="!loading && !order" description="订单无法加载"
      ><el-button @click="reload">重试</el-button></el-empty
    >
    <template v-if="order">
      <section class="order-panel order-banner">
        <div>
          <h2>{{ statusName(order.status) }}</h2>
          <p>订单号　{{ order.orderNo }}　·　{{ dateText(order.createdAt) }}</p>
          <div class="order-flags">
            <span v-if="order.giftMode">礼盒</span
            ><span v-if="order.deliveryPreference === 'FLEX'">闲时达</span
            ><span v-if="order.lateCompensation">慢必赔 · 超时赔 50 积分</span>
          </div>
        </div>
        <div class="order-buttons">
          <el-button
            v-if="order.status === 'SHIPPED'"
            type="primary"
            round
            @click="act('confirm')"
            >确认收货</el-button
          >
          <el-button
            v-if="order.trackingNo"
            round
            type="primary"
            plain
            @click="goLogistics"
            >查看物流</el-button
          >
          <el-button v-if="showConsult" round @click="contactCs"
            >联系客服</el-button
          >
          <el-button v-if="canAftersale" round @click="openAftersale"
            >申请售后</el-button
          >
          <el-button v-if="canBuyAgain" round @click="buyAgain"
            >再次购买</el-button
          >
          <el-button
            v-if="['CREATED', 'PAID'].includes(order.status)"
            link
            :disabled="
              paying || uncertain || (paid && order.status === 'CREATED')
            "
            @click="act('cancel')"
            >{{
              order.status === 'CREATED' ? '取消订单' : '取消并退款'
            }}</el-button
          >
        </div>
      </section>
      <section v-if="paid" class="order-panel payment-result" role="status">
        <CircleCheck />支付成功，等待商家发货
        <el-button v-if="order.status === 'CREATED'" @click="reload"
          >刷新订单</el-button
        >
        <el-button
          v-if="upsellItems.length"
          round
          type="primary"
          @click="upsellOpen = true"
          >查看换购好物</el-button
        >
      </section>
      <section
        v-else-if="order.status === 'CREATED'"
        class="order-panel cashier"
      >
        <div class="cashier-heading">
          <h2>收银台</h2>
          <span v-if="payCountdown">付款剩余时间　{{ payCountdown }}</span>
        </div>
        <div class="pay-options">
          <button
            :aria-pressed="payChannel === 'MOCK'"
            :disabled="paying"
            @click="payChannel = 'MOCK'"
          >
            <CreditCard /><span>模拟支付<small>仅演示支付流程</small></span>
          </button>
          <button
            :aria-pressed="payChannel === 'WALLET'"
            :disabled="paying"
            @click="payChannel = 'WALLET'"
          >
            <Wallet /><span
              >余额支付<small>{{
                balance == null ? '使用商城钱包' : '可用 ' + money(balance)
              }}</small></span
            >
          </button>
          <div>
            应付金额 <strong>{{ money(order.payAmount) }}</strong>
          </div>
          <el-button
            round
            type="primary"
            :loading="paying"
            :disabled="expired || insufficient || uncertain"
            @click="pay"
            >{{
              expired ? '已超时' : insufficient ? '余额不足' : '确认支付'
            }}</el-button
          >
        </div>
        <p v-if="insufficient">
          <router-link to="/wallet">前往钱包充值 →</router-link>
        </p>
        <p v-if="payError" role="alert">
          {{ payError }}
          <el-button link type="primary" @click="reload">刷新状态</el-button>
        </p>
      </section>
      <div class="order-body">
        <div>
          <section class="order-panel" id="items">
            <h2>商品清单</h2>
            <p v-if="order.status === 'PAID'" class="swap-note">
              规格后悔锁 · 支付后 30
              分钟内未发货可换一次，差价通过余额多退少补。
            </p>
            <div
              v-for="item in detail.items"
              :key="item.id"
              class="order-product"
            >
              <StorePhoto :name="item.productName" />
              <div>
                <b>{{ item.productName }}</b>
                <p>{{ item.skuName }}　× {{ item.quantity }}</p>
              </div>
              <strong v-if="!hidePrices">{{ money(item.price) }}</strong>
              <template v-if="order.status === 'PAID'">
                <small v-if="item.specSwapped">已更换</small
                ><el-button
                  v-else
                  link
                  type="primary"
                  @click="openSpecSwap(item)"
                  >换规格</el-button
                >
              </template>
              <el-button
                v-if="order.status === 'COMPLETED' && item.skuId"
                type="primary"
                plain
                round
                @click="goProductReview(item.skuId)"
                >去评价</el-button
              >
            </div>
            <div class="order-total" v-if="!hidePrices">
              <span>运费 {{ money(order.shippingFee) }}</span>
              <span v-if="order.flexDeliveryDiscount"
                >闲时达已减 {{ money(order.flexDeliveryDiscount) }}</span
              >
              <span v-if="order.pointsUsed"
                >使用 {{ order.pointsUsed }} 积分</span
              >
              <span v-if="order.tradeInDeduct"
                >以旧换新 {{ money(order.tradeInDeduct) }}</span
              >
              <span
                >订单金额 <strong>{{ money(order.payAmount) }}</strong></span
              >
            </div>
            <p v-else>礼品单 · 价格已隐藏</p>
          </section>
          <section class="order-panel order-info">
            <h2>配送与发票</h2>
            <p v-if="order.receiverAddress">
              收货信息　{{ order.receiverName }}　{{ order.receiverPhone }}　{{
                order.receiverAddress
              }}
            </p>
            <p v-if="order.trackingNo">
              物流单号　{{ order.shippingCompany }}　{{ order.trackingNo }}
            </p>
            <p v-if="order.preferredDeliveryDate">
              期望送达　{{ order.preferredDeliveryDate }}
            </p>
            <p v-if="order.remark">订单备注　{{ order.remark }}</p>
            <p v-if="order.giftMode && order.giftMessage">
              礼品卡　{{ order.giftMessage }}
            </p>
            <p>
              发票信息　{{ order.invoiceTitle || '未填写抬头' }}
              {{ order.invoiceTaxNo }}
              <el-button
                v-if="canInvoice && !invoiceExists"
                type="primary"
                link
                @click="showInvoice = true"
                >补开发票</el-button
              >　<router-link to="/invoices">我的发票 →</router-link>
            </p>
          </section>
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
                aria-label="开箱指引"
              />
            </div>
            <el-checkbox-group v-model="checklistChecked">
              <div v-for="t in checklist" :key="t.id" class="check-row">
                <el-checkbox :value="t.id">{{ t.text }}</el-checkbox>
              </div>
            </el-checkbox-group>
          </el-card>
        </div>
        <aside class="order-panel">
          <h2>订单进度</h2>
          <p v-if="!logs.length">暂无记录</p>
          <el-timeline>
            <el-timeline-item
              v-for="(l, i) in [...logs].reverse()"
              :key="l.id"
              :timestamp="dateText(l.createdAt)"
              :type="i ? 'info' : 'primary'"
            >
              <b>{{ statusName(l.toStatus) }}</b>
              <p>{{ l.note }} {{ actors[l.operator] || l.operator }}</p>
            </el-timeline-item>
          </el-timeline>
        </aside>
      </div>
    </template>
    <el-dialog v-model="showInvoice" title="补开发票" width="400px">
      <el-form label-width="80px">
        <el-form-item label="抬头"
          ><el-input v-model="invoiceForm.title"
        /></el-form-item>
        <el-form-item label="税号"
          ><el-input v-model="invoiceForm.taxNo"
        /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showInvoice = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="!invoiceForm.title.trim()"
          :loading="invoicing"
          @click="applyInvoice"
          >提交</el-button
        >
      </template>
    </el-dialog>
    <AftersaleApplyDialog ref="aftersaleDialog" />

    <el-dialog v-model="specSwapOpen" title="规格后悔锁 · 换规格" width="460px">
      <p class="upsell-tip">{{ specSwapInfo?.reason || '加载中…' }}</p>
      <p v-if="specSwapInfo?.remainingSeconds != null" class="pay-deadline">
        剩余窗口约 {{ Math.max(0, Math.floor(remaining / 60)) }} 分
        {{ Math.max(0, remaining % 60) }} 秒（未发货才可换）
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
          <el-tag
            v-else-if="opt.eligible"
            size="small"
            type="success"
            effect="plain"
            >可换</el-tag
          >
          <el-tag v-else size="small" type="info" effect="plain">不可换</el-tag>
          <span class="stock">{{ opt.hint || `库存 ${opt.stock}` }}</span>
        </el-radio>
      </el-radio-group>
      <p v-if="pickedSwapHint" class="settle-hint">{{ pickedSwapHint }}</p>
      <template #footer>
        <el-button @click="specSwapOpen = false">取消</el-button>
        <el-button
          type="primary"
          :disabled="
            !specSwapInfo?.canSwap || !pickedSwapSkuId || remaining === 0
          "
          :loading="specSwapping"
          @click="confirmSpecSwap"
        >
          确认更换
        </el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="upsellOpen" title="支付成功 · 超值换购" size="420px">
      <p class="upsell-tip">
        {{ upsellExplanation || '再加一点钱，把强相关配套带回家' }}
      </p>
      <div v-for="item in upsellItems" :key="item.skuId" class="upsell-item">
        <StorePhoto
          class="upsell-cover"
          :url="item.coverUrl"
          :name="item.name"
        />
        <div class="upsell-meta">
          <strong>{{ item.name }}</strong>
          <p>{{ item.reason }}</p>
          <div class="upsell-price">
            <span>+¥{{ item.price }}</span>
            <el-tag size="small" effect="plain" round>{{
              channelLabel(item.channel)
            }}</el-tag>
          </div>
        </div>
        <el-button
          type="warning"
          size="small"
          :disabled="!!upsellingSku"
          :loading="upsellingSku === item.skuId"
          @click="addUpsell(item)"
        >
          加入购物车
        </el-button>
      </div>
      <el-button
        v-if="upsellItems.length"
        type="primary"
        style="width: 100%; margin-top: 12px"
        :disabled="!!upsellingSku"
        @click="addAllUpsell"
      >
        全部加购并去购物车
      </el-button>
    </el-drawer>
  </section>
</template>
<script setup>
import { CircleCheck, CreditCard, Wallet } from '@lucide/vue'
import { money } from '../utils/cartLines'
import { statusName, dateText, changeOrder } from '../utils/orders'
import '../styles/orders.css'
import StorePhoto from '../components/StorePhoto.vue'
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
const order = computed(() => detail.value?.order)
const actors = {
  buyer: '买家',
  merchant: '商家',
  system: '系统',
  admin: '管理员',
}
const paid = ref(false),
  uncertain = ref(false),
  balance = ref(null),
  payError = ref('')
const invoiceExists = ref(false),
  invoicing = ref(false)
const insufficient = computed(
  () =>
    payChannel.value === 'WALLET' &&
    balance.value != null &&
    Number(balance.value) < Number(order.value?.payAmount),
)
const expired = computed(() => payCountdown.value === '已超时')
const remaining = ref(null)
let swapDeadline = 0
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
  const opt = (specSwapInfo.value?.options || []).find(
    (o) => o.skuId === pickedSwapSkuId.value,
  )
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
  return (
    s && ['PAID', 'SHIPPED', 'COMPLETED'].includes(s) && checklist.value.length
  )
})

const checklistDone = computed(() => checklistChecked.value.length)

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  window.scrollTo(0, 0)
  countdownTimer = setInterval(() => {
    tickCountdown()
    if (specSwapOpen.value && swapDeadline)
      remaining.value = Math.max(
        0,
        Math.ceil((swapDeadline - Date.now()) / 1000),
      )
  }, 1000)
  await reload()
  if (route.hash === '#items')
    document.getElementById('items')?.scrollIntoView()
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
  return (
    { SAME: '同类兴趣', RELATED: '关联配套', COOCCUR: '常一起买', HOT: '热销' }[
      ch
    ] ||
    ch ||
    '推荐'
  )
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
    uncertain.value = false
    payError.value = ''
    logs.value = await http.get('/trade/orders/' + id + '/logs').catch(() => [])
    if (order.value.status === 'CREATED') {
      balance.value = await http
        .get('/users/wallet')
        .then((w) => w.balance)
        .catch(() => null)
    }
    if (canInvoice.value)
      invoiceExists.value = await http
        .get('/trade/invoices')
        .then((list) =>
          list.some(
            (x) =>
              x.orderId === order.value.id || x.orderNo === order.value.orderNo,
          ),
        )
        .catch(() => false)
    invoiceForm.title = detail.value.order.invoiceTitle || ''
    invoiceForm.taxNo = detail.value.order.invoiceTaxNo || ''
    hydrateChecklist()
    tickCountdown()
  } catch (e) {
    ElMessage.error(e.message || '订单刷新失败')
  } finally {
    loading.value = false
  }
}

async function buyAgain() {
  const items = detail.value?.items || []
  if (!items.length) return
  try {
    for (const line of items) {
      await http.post('/trade/cart', {
        skuId: line.skuId,
        quantity: line.quantity,
      })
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
      params: { skuIds: skuIds.join(','), limit: 4 },
    })
    upsellItems.value = res?.items || []
    upsellExplanation.value = res?.explanation || ''
  } catch {
    upsellItems.value = []
  }
}

async function pay() {
  if (
    paying.value ||
    paid.value ||
    uncertain.value ||
    insufficient.value ||
    isExpired(order.value?.expireAt) ||
    order.value?.status !== 'CREATED'
  )
    return
  paying.value = true
  payError.value = ''
  try {
    const result = await http.post(
      '/trade/orders/' + order.value.id + '/pay',
      {},
      {
        params: { payChannel: payChannel.value },
        headers: { 'X-Idempotent-Key': newIdempotentKey() },
      },
    )
    if (result?.status !== 'PAID') throw new Error('请核对订单状态')
    paid.value = true
    detail.value.order = result
    await reload()
    await loadUpsell()
    upsellOpen.value = upsellItems.value.length > 0
  } catch (e) {
    uncertain.value = true
    await reload()
    if (order.value?.status === 'PAID') {
      paid.value = true
      await loadUpsell()
    } else
      payError.value = uncertain.value
        ? '暂时无法确认付款结果，请刷新后再操作'
        : e.message || '支付未完成'
  } finally {
    paying.value = false
  }
}

async function addUpsell(item) {
  if (upsellingSku.value) return
  upsellingSku.value = item.skuId
  try {
    await http.post('/trade/cart', { skuId: item.skuId, quantity: 1 })
    window.dispatchEvent(new Event('mall-cart-updated'))
    upsellItems.value = upsellItems.value.filter((i) => i.skuId !== item.skuId)
    if (!upsellItems.value.length) upsellOpen.value = false
    ElMessage.success(`已换购加购：${item.name}`)
  } catch (e) {
    ElMessage.error(e.message || '加购失败')
  } finally {
    upsellingSku.value = null
  }
}

async function addAllUpsell() {
  if (upsellingSku.value) return
  upsellingSku.value = 'all'
  try {
    for (const item of [...upsellItems.value]) {
      await http.post('/trade/cart', { skuId: item.skuId, quantity: 1 })
      upsellItems.value = upsellItems.value.filter(
        (i) => i.skuId !== item.skuId,
      )
    }
    ElMessage.success('已全部加购')
    upsellOpen.value = false
    router.push('/cart')
  } catch (e) {
    ElMessage.error(e.message || '加购失败')
  } finally {
    upsellingSku.value = null
    window.dispatchEvent(new Event('mall-cart-updated'))
  }
}
async function act(action) {
  if (!paying.value && (await changeOrder(order.value, action))) {
    paid.value = false
    await reload()
  }
}

function goLogistics() {
  router.push(`/orders/${route.params.id}/logistics`)
}

async function goProductReview(skuId) {
  try {
    const sku = await http.get(`/products/skus/${skuId}`)
    if (sku?.productId) router.push(`/products/${sku.productId}?review=1`)
  } catch (e) {
    ElMessage.error(e.message || '无法打开商品页')
  }
}

async function openSpecSwap(row) {
  remaining.value = null
  swapDeadline = 0
  specSwapItemId.value = row.id
  pickedSwapSkuId.value = null
  specSwapInfo.value = null
  specSwapOpen.value = true
  try {
    specSwapInfo.value = await http.get(
      `/trade/orders/${route.params.id}/items/${row.id}/spec-swap`,
    )
    remaining.value = specSwapInfo.value?.remainingSeconds ?? null
    if (remaining.value != null)
      swapDeadline = Date.now() + remaining.value * 1000
    const first = (specSwapInfo.value?.options || []).find((o) => o.eligible)
    if (first) pickedSwapSkuId.value = first.skuId
  } catch (e) {
    ElMessage.error(e.message || '无法加载可换规格')
    specSwapOpen.value = false
  }
}

async function confirmSpecSwap() {
  if (
    specSwapping.value ||
    remaining.value === 0 ||
    !specSwapItemId.value ||
    !pickedSwapSkuId.value
  )
    return
  const hint = pickedSwapHint.value || '确认更换该规格？'
  try {
    await ElMessageBox.confirm(hint + '（差额走余额）', '确认换规格', {
      type: 'warning',
      confirmButtonText: '确认',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  specSwapping.value = true
  try {
    detail.value = await http.post(
      `/trade/orders/${route.params.id}/items/${specSwapItemId.value}/spec-swap`,
      { newSkuId: pickedSwapSkuId.value },
    )
    ElMessage.success(
      pickedSwapHint.value
        ? `规格已更换 · ${pickedSwapHint.value}`
        : '规格已更换',
    )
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
    const existing = await http.get('/aftersale/consults/by-order', {
      params: { orderId },
    })
    if (existing) {
      router.push(`/consults/${existing}`)
      return
    }
    const opened = await http.post('/aftersale/consults', {
      orderId,
      subject: `订单 ${detail.value?.order?.orderNo} 咨询`,
      content: '',
    })
    router.push(`/consults/${opened.thread.id}`)
  } catch (e) {
    ElMessage.error(e.message || '无法打开客服会话')
  }
}

async function openAftersale() {
  try {
    await aftersaleDialog.value.open(detail.value.order.orderNo, {
      payAmount: detail.value.order.payAmount,
    })
    ElMessage.success('售后申请已提交')
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '提交失败')
  }
}

async function applyInvoice() {
  if (invoicing.value || !invoiceForm.title.trim()) return
  invoicing.value = true
  try {
    await http.post('/trade/invoices', {
      orderId: Number(route.params.id),
      title: invoiceForm.title,
      taxNo: invoiceForm.taxNo || null,
    })
    ElMessage.success('发票申请已提交')
    showInvoice.value = false
    invoiceExists.value = true
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    invoicing.value = false
  }
}
</script>
<style scoped>
.checklist {
  margin-top: 16px;
}
.checklist-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.check-row {
  margin-bottom: 6px;
}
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
  max-height: 250px;
  border-radius: 8px;
  background: #fff6ec;
}
.upsell-tip {
  color: var(--hc-muted);
  font-size: 13px;
  margin: 0 0 12px;
}
.upsell-item {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.upsell-item .store-photo {
  flex: none;
  width: 56px;
  height: 56px;
  object-fit: cover;
  border-radius: 8px;
  background: #f3f4f6;
}
.upsell-meta {
  flex: 1;
  min-width: 0;
}
.upsell-meta p {
  margin: 2px 0 4px;
  font-size: 12px;
  color: var(--hc-muted);
}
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
.pay-deadline {
  color: var(--hc-primary-dark);
}
.spec-options :deep(.el-radio__label) {
  white-space: normal;
  line-height: 1.6;
}
.checklist :deep(.el-card__body) {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}
.check-row :deep(.el-checkbox) {
  white-space: normal;
  height: auto;
  line-height: 1.7;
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
