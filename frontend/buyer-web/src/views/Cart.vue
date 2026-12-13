<template>
  <div>
    <PageHeader title="购物车" subtitle="勾选需要结算的商品，未勾选将保留在购物车" />
    <el-row :gutter="20">
      <el-col :xs="24" :lg="16">
        <el-card v-loading="loading" shadow="never">
          <div class="cart-toolbar">
            <el-checkbox v-model="selectAllValid" :indeterminate="indeterminate" @change="toggleSelectAll">
              全选有效商品
            </el-checkbox>
            <span class="picked-hint">已选 {{ selectedRows.length }} 件</span>
          </div>
          <el-table
            ref="tableRef"
            :data="rows"
            row-key="skuId"
            stripe
            @selection-change="onSelectionChange"
          >
            <el-table-column type="selection" width="48" :selectable="(row) => row.valid" />
            <el-table-column prop="productName" label="商品" min-width="140" />
            <el-table-column prop="skuName" label="规格" width="120" />
            <el-table-column prop="price" label="单价" width="100">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column label="数量" width="130">
              <template #default="{ row }">
                <el-input-number
                  v-if="row.valid"
                  :model-value="row.quantity"
                  :min="1"
                  :max="99"
                  size="small"
                  @change="(v) => updateQty(row, v)"
                />
                <span v-else>{{ row.quantity }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button link type="danger" size="small" @click="removeLine(row)">删除</el-button>
              </template>
            </el-table-column>
            <el-table-column label="小计" width="100">
              <template #default="{ row }">¥{{ lineAmount(row).toFixed(2) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="row.valid ? 'success' : 'danger'" round effect="light">
                  {{ row.valid ? '有效' : row.invalidReason }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!loading && !rows.length" description="购物车是空的，去首页逛逛吧" />
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="settle-card" shadow="never">
          <template #header>结算信息</template>
          <div class="summary-row"><span>已选商品金额</span><span>¥{{ goodsAmount.toFixed(2) }}</span></div>
          <el-alert
            v-if="shipGap > 0"
            class="ship-gap"
            type="warning"
            :closable="false"
            show-icon
            :title="`再买 ¥${shipGap.toFixed(2)} 即可包邮`"
            :description="shipGapHint"
          />
          <el-alert
            v-if="promoGap > 0"
            class="ship-gap"
            type="info"
            :closable="false"
            show-icon
            :title="`再买 ¥${promoGap.toFixed(2)} 可享满减「${promoGapRuleTitle}」`"
          />
          <div v-if="gapFillItems.length" class="gap-fill">
            <div class="gap-fill__label">凑单推荐（盖差额）</div>
            <div
              v-for="it in gapFillItems"
              :key="'gap-' + it.skuId"
              class="gap-fill__row"
            >
              <div class="gap-fill__meta">
                <span class="gap-fill__name">{{ it.name }}</span>
                <span class="gap-fill__price">¥{{ Number(it.price).toFixed(2) }}</span>
                <el-tag size="small" effect="plain" round>{{ gapCoverLabel(it) }}</el-tag>
              </div>
              <el-button size="small" type="warning" plain :loading="gapAddingId === it.skuId" @click="addGapFill(it)">
                一键加购
              </el-button>
            </div>
          </div>
          <div v-if="preview && Number(preview.couponDiscount) > 0" class="summary-row discount">
            <span>优惠券</span><span>-¥{{ preview.couponDiscount }}</span>
          </div>
          <div v-if="preview && Number(preview.fullReductionDiscount) > 0" class="summary-row discount">
            <span>满减</span><span>-¥{{ preview.fullReductionDiscount }}</span>
          </div>
          <div v-if="preview && Number(preview.pointsDiscount) > 0" class="summary-row discount">
            <span>积分抵现</span><span>-¥{{ preview.pointsDiscount }}</span>
          </div>
          <div v-if="preview && Number(preview.tradeInDiscount) > 0" class="summary-row discount">
            <span>以旧换新</span><span>-¥{{ preview.tradeInDiscount }}</span>
          </div>
          <div v-if="preview && Number(preview.flexDeliveryDiscount) > 0" class="summary-row discount">
            <span>闲时达减免</span><span>-¥{{ preview.flexDeliveryDiscount }}</span>
          </div>
          <el-select v-model="tradeInQuoteId" placeholder="以旧换新估价（可选）" clearable style="width:100%;margin-bottom:10px" @change="scheduleOrderPreview">
            <el-option v-for="q in tradeInQuotes" :key="q.id" :label="`${q.deviceModel} · ¥${q.quoteAmount}`" :value="q.id" />
          </el-select>
          <div v-if="couponPreview && !preview" class="summary-row discount">
            <span>优惠券</span><span>-¥{{ couponPreview.discountAmount }}</span>
          </div>
          <div class="summary-row hint-row" v-if="fullReductionRules.length">
            <span>活动</span>
            <span class="tags">
              <el-tag v-for="r in fullReductionRules" :key="r.id" size="small" type="danger" effect="light" round>
                {{ r.title }}
              </el-tag>
            </span>
          </div>
          <div class="summary-row">
            <span>运费</span>
            <span>{{ shippingHint }}</span>
          </div>
          <el-divider />
          <div class="summary-row total"><span>预估应付</span><span class="pay">¥{{ estimatedPay.toFixed(2) }}</span></div>
          <p v-if="previewLoading" class="preview-hint">正在试算运费…</p>

          <el-select v-model="addressId" placeholder="收货地址" style="width:100%;margin-bottom:10px" clearable>
            <el-option v-for="a in addresses" :key="a.id" :label="a.receiverName + ' ' + a.detail" :value="a.id" />
          </el-select>
          <el-select
            v-model="coupon"
            placeholder="选择我的优惠券"
            style="width:100%;margin-bottom:10px"
            clearable
            filterable
            @change="previewCoupon"
          >
            <el-option
              v-for="c in usableCoupons"
              :key="c.code"
              :label="`${c.title} · 减¥${c.discountAmount}（满${c.minAmount}）`"
              :value="c.code"
            />
          </el-select>
          <el-input v-model="couponManual" placeholder="或输入券码" style="margin-bottom:10px" @blur="syncManualCoupon" />
          <el-input v-model="remark" placeholder="订单备注（选填）" style="margin-bottom:10px" />

          <div class="settle-block">
            <el-switch v-model="giftMode" active-text="礼盒模式" @change="onGiftToggle" />
            <el-switch
              v-if="giftMode"
              v-model="hidePriceOnReceipt"
              active-text="签收单隐藏价格"
              style="margin-left:8px"
            />
          </div>
          <el-input
            v-if="giftMode"
            v-model="giftMessage"
            type="textarea"
            :rows="2"
            maxlength="120"
            show-word-limit
            placeholder="祝福语（将打印在礼品卡上）"
            style="margin-bottom:10px"
          />

          <div class="settle-block">
            <el-radio-group v-model="deliveryPreference" size="small" @change="scheduleOrderPreview">
              <el-radio-button value="NORMAL">标准配送</el-radio-button>
              <el-radio-button value="FLEX">闲时达 · 减运费</el-radio-button>
            </el-radio-group>
          </div>
          <div class="settle-block">
            <el-checkbox v-model="lateCompensation">开通慢必赔（超时赔 50 积分）</el-checkbox>
          </div>

          <el-alert
            v-if="duplicateResult?.hasDuplicates"
            class="insight-alert"
            type="warning"
            :closable="false"
            show-icon
            :title="duplicateResult.summary"
          >
            <div v-for="h in duplicateResult.hits.slice(0, 3)" :key="`${h.orderId}-${h.skuId}`" class="insight-line">
              <span>{{ h.productName }} · {{ h.skuName }}（{{ h.status }}）</span>
              <el-button link type="primary" size="small" @click="router.push(`/orders/${h.orderId}`)">看原单</el-button>
            </div>
          </el-alert>

          <div class="settle-block">
            <div class="delivery-label">期望送达日（可选）</div>
            <el-date-picker
              v-model="preferredDeliveryDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="不选则按标准/闲时达估算"
              style="width:100%"
              :disabled-date="disablePastDelivery"
            />
          </div>
          <el-alert
            v-if="deliveryConflict"
            class="insight-alert"
            :type="deliveryConflict.conflict ? 'error' : 'success'"
            :closable="false"
            show-icon
            :title="deliveryConflict.summary"
          >
            <div v-if="deliveryConflict.upcoming?.length" class="insight-line muted">
              近期送达：
              <el-tag
                v-for="s in deliveryConflict.upcoming.slice(0, 5)"
                :key="s.orderId"
                size="small"
                :type="s.estimatedDate === deliveryConflict.thisOrderEta ? 'danger' : 'info'"
                effect="plain"
                round
                style="margin:2px"
              >
                {{ s.estimatedDate }}
              </el-tag>
            </div>
            <div v-if="deliveryConflict.conflict && deliveryConflict.suggestedDates?.length" class="insight-line">
              建议改到：
              <el-button
                v-for="d in deliveryConflict.suggestedDates"
                :key="d"
                size="small"
                plain
                @click="preferredDeliveryDate = d"
              >
                {{ d }}
              </el-button>
            </div>
          </el-alert>

          <div class="points-row">
            <span>使用积分</span>
            <el-input-number v-model="pointsToUse" :min="0" :step="100" controls-position="right" size="small" />
          </div>
          <el-input v-model="invoiceTitle" placeholder="发票抬头（选填）" style="margin-bottom:8px" />
          <el-input v-model="invoiceTaxNo" placeholder="税号（选填）" style="margin-bottom:12px" />
          <el-button
            type="primary"
            size="large"
            style="width:100%"
            :disabled="checkoutDisabled"
            @click="checkout"
          >
            结算已选商品
          </el-button>
        </el-card>
      </el-col>
    </el-row>

    <el-card v-if="relatedItems.length" class="related-card" shadow="never" v-loading="relatedLoading">
      <template #header>
        <div class="related-head">
          <div>
            <strong>强相关推荐</strong>
            <span class="related-sub">根据结算商品关联配套，一键加购后可一并结算</span>
          </div>
          <el-button
            type="warning"
            :loading="addingRelated"
            :disabled="!pickedRelatedSkuIds.length"
            @click="oneClickAddRelated"
          >
            一键加购已选（{{ pickedRelatedSkuIds.length }}）
          </el-button>
        </div>
      </template>
      <p v-if="relatedExplanation" class="related-tip">{{ relatedExplanation }}</p>
      <div v-if="relatedSeedTags.length || relatedTags.length" class="why-bar">
        <span class="why-label">为什么推荐</span>
        <el-tag v-for="t in relatedSeedTags" :key="'s'+t" size="small" effect="plain" round>看过/结算：{{ t }}</el-tag>
        <el-tag v-for="t in relatedTags" :key="'r'+t" size="small" type="warning" effect="light" round>关联：{{ t }}</el-tag>
      </div>
      <el-checkbox-group v-model="pickedRelatedSkuIds" class="related-list">
        <div v-for="item in relatedItems" :key="item.skuId" class="related-item">
          <el-checkbox :label="item.skuId" class="related-check">
            <div class="related-body">
              <img
                class="related-cover"
                :src="item.coverUrl || 'https://placehold.co/64x64?text=P'"
                alt=""
              />
              <div class="related-meta">
                <div class="related-name">
                  {{ item.name }}
                  <el-tag size="small" type="info" effect="plain" round>{{ channelLabel(item.channel) }}</el-tag>
                </div>
                <div class="related-reason">{{ item.reason }}</div>
                <div class="related-price">
                  ¥{{ item.price }}
                  <span v-if="item.skuName" class="related-sku">{{ item.skuName }}</span>
                </div>
              </div>
            </div>
          </el-checkbox>
          <el-button link type="primary" size="small" @click="addOneRelated(item)">加购</el-button>
        </div>
      </el-checkbox-group>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'

let previewTimer = null
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const addresses = ref([])
const addressId = ref(null)
const coupon = ref('')
const couponManual = ref('')
const remark = ref('')
const pointsToUse = ref(0)
const invoiceTitle = ref('')
const invoiceTaxNo = ref('')
const myCoupons = ref([])
const couponPreview = ref(null)
const fullReductionRules = ref([])
const tableRef = ref(null)
const selectedRows = ref([])
const selectAllValid = ref(false)
const preview = ref(null)
const previewLoading = ref(false)
const tradeInQuoteId = ref(null)
const tradeInQuotes = ref([])
const relatedItems = ref([])
const relatedExplanation = ref('')
const relatedSeedTags = ref([])
const relatedTags = ref([])
const relatedLoading = ref(false)
const pickedRelatedSkuIds = ref([])
const addingRelated = ref(false)
const giftMode = ref(false)
const hidePriceOnReceipt = ref(true)
const giftMessage = ref('愿你每天都有小确幸')
const deliveryPreference = ref('NORMAL')
const lateCompensation = ref(false)
const preferredDeliveryDate = ref(null)
const duplicateResult = ref(null)
const deliveryConflict = ref(null)
let relatedTimer = null
let duplicateTimer = null
let deliveryTimer = null

const FREE_SHIP = 99

const validRowsAll = computed(() => rows.value.filter((r) => r.valid))
const goodsAmount = computed(() =>
  selectedRows.value.filter((r) => r.valid).reduce((sum, r) => sum + lineAmount(r), 0)
)
const indeterminate = computed(() => {
  const n = selectedRows.value.length
  const total = validRowsAll.value.length
  return n > 0 && n < total
})
const checkoutDisabled = computed(() => {
  if (!selectedRows.value.length) return true
  return selectedRows.value.some((r) => !r.valid)
})
const shippingHint = computed(() => {
  if (preview.value != null) {
    const fee = Number(preview.value.shippingFee || 0)
    return preview.value.freeShipping
      ? `满99包邮 · ¥${fee.toFixed(2)}`
      : `按店铺计费 · ¥${fee.toFixed(2)}`
  }
  return goodsAmount.value >= FREE_SHIP ? '满99包邮 · 试算中' : '未满99 · 试算中'
})
const shipGap = computed(() => {
  if (preview.value?.freeShipping) return 0
  if (preview.value?.freeShippingGap != null) return Number(preview.value.freeShippingGap)
  return Math.max(0, FREE_SHIP - goodsAmount.value)
})
const shipGapHint = computed(() => {
  const cheap = relatedItems.value
    .filter((it) => Number(it.price) > 0 && Number(it.price) <= Math.max(shipGap.value, 1) + 20)
    .slice(0, 2)
    .map((it) => it.name)
  if (cheap.length) return `可一键加购：${cheap.join('、')}`
  return '可在下方「强相关推荐」加购低价配套凑单'
})
const promoGapRule = computed(() => {
  const amount = goodsAmount.value
  const rules = [...(fullReductionRules.value || [])]
    .filter((r) => Number(r.minAmount) > amount)
    .sort((a, b) => Number(a.minAmount) - Number(b.minAmount))
  return rules[0] || null
})
const promoGap = computed(() => {
  if (!promoGapRule.value) return 0
  return Math.max(0, Number(promoGapRule.value.minAmount) - goodsAmount.value)
})
const promoGapRuleTitle = computed(() => promoGapRule.value?.title || '满减')
const activeGap = computed(() => {
  if (shipGap.value > 0) return shipGap.value
  if (promoGap.value > 0) return promoGap.value
  return 0
})
const gapFillItems = computed(() => {
  const gap = activeGap.value
  if (gap <= 0) return []
  const ceiling = gap + 35
  return [...relatedItems.value]
    .filter((it) => Number(it.price) > 0 && Number(it.price) <= ceiling)
    .sort((a, b) => {
      const da = Math.abs(Number(a.price) - gap)
      const db = Math.abs(Number(b.price) - gap)
      return da - db
    })
    .slice(0, 3)
})
const gapAddingId = ref(null)

function gapCoverLabel(it) {
  const gap = activeGap.value
  const price = Number(it.price)
  if (price >= gap) return '可盖差额'
  return `还差 ¥${(gap - price).toFixed(2)}`
}

async function addGapFill(item) {
  gapAddingId.value = item.skuId
  try {
    await addOneRelated(item)
  } finally {
    gapAddingId.value = null
  }
}
const estimatedPay = computed(() => {
  if (preview.value?.payAmount != null) {
    return Number(preview.value.payAmount)
  }
  const discount = Number(couponPreview.value?.discountAmount || 0)
  return Math.max(0, goodsAmount.value - discount)
})
const usableCoupons = computed(() =>
  myCoupons.value.filter((c) => c.claimStatus !== 'USED')
)

function channelLabel(ch) {
  return ({ SAME: '同类兴趣', RELATED: '关联配套', COOCCUR: '常一起买', HOT: '热销' })[ch] || (ch || '推荐')
}

function onGiftToggle(on) {
  if (on && !giftMessage.value) giftMessage.value = '愿你每天都有小确幸'
  if (on) hidePriceOnReceipt.value = true
}

function checkoutExtras() {
  return {
    giftMode: giftMode.value,
    giftMessage: giftMode.value ? (giftMessage.value || null) : null,
    hidePriceOnReceipt: giftMode.value ? hidePriceOnReceipt.value : false,
    deliveryPreference: deliveryPreference.value,
    lateCompensation: lateCompensation.value,
    preferredDeliveryDate: preferredDeliveryDate.value || null
  }
}

function disablePastDelivery(date) {
  const start = new Date()
  start.setHours(0, 0, 0, 0)
  const end = new Date(start)
  end.setDate(end.getDate() + 14)
  return date.getTime() < start.getTime() || date.getTime() > end.getTime()
}

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  await reloadCart()
  if (router.currentRoute.value.query.gift === '1') {
    giftMode.value = true
    hidePriceOnReceipt.value = true
    if (!giftMessage.value) giftMessage.value = '生日快乐，愿你每天都有小确幸'
    ElMessage.success('已为你打开礼盒模式，可填写祝福语后结算')
  }
})

watch(goodsAmount, () => {
  if (coupon.value) previewCoupon()
  scheduleOrderPreview()
})

watch(
  () => [
    selectedRows.value.length,
    coupon.value,
    pointsToUse.value,
    addressId.value,
    tradeInQuoteId.value,
    deliveryPreference.value
  ],
  () => scheduleOrderPreview(),
  { deep: true }
)

watch(
  () => selectedRows.value.map((r) => r.skuId).join(','),
  () => {
    scheduleRelatedLoad()
    scheduleDuplicateCheck()
  },
  { immediate: true }
)

watch(
  () => [deliveryPreference.value, preferredDeliveryDate.value],
  () => scheduleDeliveryConflictCheck(),
  { immediate: true }
)

async function reloadCart() {
  loading.value = true
  try {
    const [cart, addr, mine, rules, quotes] = await Promise.all([
      http.get('/trade/cart/details'),
      http.get('/users/addresses'),
      http.get('/promotions/coupons/mine/detail').catch(() => []),
      http.get('/promotions/full-reduction/rules').catch(() => []),
      http.get('/trade/trade-in/quotes/mine').catch(() => [])
    ])
    tradeInQuotes.value = (quotes || []).filter((q) => q.status === 'QUOTED')
    const saved = localStorage.getItem('trade_in_quote_id')
    if (saved) tradeInQuoteId.value = Number(saved)
    rows.value = cart
    addresses.value = addr
    myCoupons.value = mine || []
    fullReductionRules.value = rules || []
    const def = addresses.value.find((a) => a.isDefault === 1)
    if (def) addressId.value = def.id
    else if (!addresses.value.length) ElMessage.warning('请先添加收货地址')
    await nextTick()
    selectDefaultRows()
    scheduleOrderPreview()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function selectDefaultRows() {
  const table = tableRef.value
  if (!table) return
  table.clearSelection()
  validRowsAll.value.forEach((row) => table.toggleRowSelection(row, true))
}

function onSelectionChange(val) {
  selectedRows.value = val
  const total = validRowsAll.value.length
  selectAllValid.value = total > 0 && val.length === total
}

function toggleSelectAll(checked) {
  const table = tableRef.value
  if (!table) return
  table.clearSelection()
  if (checked) {
    validRowsAll.value.forEach((row) => table.toggleRowSelection(row, true))
  }
}

function lineAmount(row) {
  return Number(row.price || 0) * Number(row.quantity || 0)
}

function syncManualCoupon() {
  if (couponManual.value) {
    coupon.value = couponManual.value.trim()
    previewCoupon()
  }
}

async function previewCoupon() {
  couponPreview.value = null
  if (!coupon.value || goodsAmount.value <= 0) return
  try {
    couponPreview.value = await http.post('/promotions/coupons/apply', {
      code: coupon.value,
      orderAmount: goodsAmount.value
    })
  } catch (e) {
    ElMessage.warning(e.message || '该券不可用')
    coupon.value = ''
  }
  scheduleOrderPreview()
}

function scheduleOrderPreview() {
  if (previewTimer) clearTimeout(previewTimer)
  previewTimer = setTimeout(fetchOrderPreview, 350)
}

async function fetchOrderPreview() {
  const skuIds = selectedRows.value.filter((r) => r.valid).map((r) => r.skuId)
  if (!skuIds.length) {
    preview.value = null
    return
  }
  previewLoading.value = true
  try {
    preview.value = await http.post('/trade/cart/preview', {
      couponCode: coupon.value || null,
      addressId: addressId.value || null,
      pointsToUse: pointsToUse.value || null,
      skuIds,
      tradeInQuoteId: tradeInQuoteId.value || null,
      ...checkoutExtras()
    })
  } catch {
    preview.value = null
  } finally {
    previewLoading.value = false
  }
}

async function updateQty(row, quantity) {
  const q = Number(quantity)
  if (!q || q < 1) return
  try {
    await http.put('/trade/cart', { skuId: row.skuId, quantity: q })
    row.quantity = q
    if (coupon.value) previewCoupon()
  } catch (e) {
    ElMessage.error(e.message)
    await reloadCart()
  }
}

async function removeLine(row) {
  try {
    await http.delete(`/trade/cart/${row.skuId}`)
    ElMessage.success('已移除')
    await reloadCart()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function checkout() {
  const skuIds = selectedRows.value.filter((r) => r.valid).map((r) => r.skuId)
  if (!skuIds.length) {
    ElMessage.warning('请勾选要结算的商品')
    return
  }
  if (!addressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  try {
    if (duplicateResult.value?.hasDuplicates) {
      await ElMessageBox.confirm(
        duplicateResult.value.summary + '，仍要继续下单吗？',
        '重复下单提醒',
        { type: 'warning', confirmButtonText: '仍要下单', cancelButtonText: '再想想' }
      )
    }
    if (deliveryConflict.value?.conflict) {
      await ElMessageBox.confirm(
        deliveryConflict.value.summary + '，仍按该日送达？',
        '到货冲突提醒',
        { type: 'warning', confirmButtonText: '继续结算', cancelButtonText: '改日达' }
      )
    }
  } catch {
    return
  }
  try {
    const body = {
      couponCode: coupon.value || null,
      addressId: addressId.value,
      remark: remark.value || null,
      pointsToUse: pointsToUse.value || null,
      invoiceTitle: invoiceTitle.value || null,
      invoiceTaxNo: invoiceTaxNo.value || null,
      skuIds,
      tradeInQuoteId: tradeInQuoteId.value || null,
      ...checkoutExtras()
    }
    const idem = newIdempotentKey()
    const order = await http.post('/trade/orders', body, { headers: { 'X-Idempotent-Key': idem } })
    ElMessage.success(`订单已创建：${order.order.orderNo}，未勾选商品仍保留在购物车`)
    router.push(`/orders/${order.order.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function scheduleDuplicateCheck() {
  if (duplicateTimer) clearTimeout(duplicateTimer)
  duplicateTimer = setTimeout(loadDuplicateCheck, 320)
}

async function loadDuplicateCheck() {
  const skuIds = selectedRows.value.filter((r) => r.valid).map((r) => r.skuId)
  if (!skuIds.length) {
    duplicateResult.value = null
    return
  }
  try {
    duplicateResult.value = await http.post('/trade/checkout/duplicate-check', { skuIds })
  } catch {
    duplicateResult.value = null
  }
}

function scheduleDeliveryConflictCheck() {
  if (deliveryTimer) clearTimeout(deliveryTimer)
  deliveryTimer = setTimeout(loadDeliveryConflicts, 280)
}

async function loadDeliveryConflicts() {
  try {
    deliveryConflict.value = await http.post('/trade/checkout/delivery-conflicts', {
      deliveryPreference: deliveryPreference.value,
      preferredDeliveryDate: preferredDeliveryDate.value || null
    })
  } catch {
    deliveryConflict.value = null
  }
}

function scheduleRelatedLoad() {
  if (relatedTimer) clearTimeout(relatedTimer)
  relatedTimer = setTimeout(loadCheckoutRelated, 280)
}

async function loadCheckoutRelated() {
  const skuIds = selectedRows.value.filter((r) => r.valid).map((r) => r.skuId)
  if (!skuIds.length) {
    relatedItems.value = []
    relatedExplanation.value = ''
    pickedRelatedSkuIds.value = []
    return
  }
  relatedLoading.value = true
  try {
    const res = await http.get('/search/recommend/checkout-related', {
      params: { skuIds: skuIds.join(','), limit: 4 }
    })
    const inCart = new Set(rows.value.map((r) => r.skuId))
    relatedItems.value = (res?.items || []).filter((it) => it.skuId && !inCart.has(it.skuId))
    relatedExplanation.value = res?.explanation || ''
    relatedSeedTags.value = res?.seedTags || []
    relatedTags.value = res?.relatedTags || []
    pickedRelatedSkuIds.value = relatedItems.value.map((it) => it.skuId)
  } catch {
    relatedItems.value = []
    relatedExplanation.value = ''
    relatedSeedTags.value = []
    relatedTags.value = []
    pickedRelatedSkuIds.value = []
  } finally {
    relatedLoading.value = false
  }
}

async function addOneRelated(item) {
  try {
    await http.post('/trade/cart', { skuId: item.skuId, quantity: 1 })
    ElMessage.success(`已加购：${item.name}`)
    await reloadCart()
    scheduleRelatedLoad()
  } catch (e) {
    ElMessage.error(e.message || '加购失败')
  }
}

async function oneClickAddRelated() {
  const targets = relatedItems.value.filter((it) => pickedRelatedSkuIds.value.includes(it.skuId))
  if (!targets.length) {
    ElMessage.warning('请先勾选要加购的相关商品')
    return
  }
  addingRelated.value = true
  let ok = 0
  try {
    for (const item of targets) {
      await http.post('/trade/cart', { skuId: item.skuId, quantity: 1 })
      ok += 1
    }
    ElMessage.success(`已一键加购 ${ok} 件强相关商品，可勾选后一起结算`)
    await reloadCart()
    scheduleRelatedLoad()
  } catch (e) {
    ElMessage.error(ok ? `已加购 ${ok} 件，后续失败：${e.message}` : e.message || '一键加购失败')
    await reloadCart()
  } finally {
    addingRelated.value = false
  }
}
</script>

<style scoped>
.cart-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.picked-hint {
  font-size: 13px;
  color: var(--hc-muted);
}
.settle-card {
  position: sticky;
  top: calc(var(--hc-header-h) + 12px);
}
.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 14px;
}
.summary-row.discount {
  color: #dc2626;
}
.summary-row.total {
  font-weight: 700;
  font-size: 16px;
}
.pay {
  color: #dc2626;
}
.hint-row .tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  justify-content: flex-end;
}
.points-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 14px;
}
.preview-hint {
  font-size: 12px;
  color: var(--hc-muted);
  margin: -4px 0 8px;
}
.ship-gap {
  margin-bottom: 10px;
}
.gap-fill {
  margin: 0 0 12px;
  padding: 10px;
  border-radius: 10px;
  background: #fff7ed;
  border: 1px solid #fed7aa;
}
.gap-fill__label {
  font-size: 12px;
  color: #9a3412;
  margin-bottom: 8px;
  font-weight: 600;
}
.gap-fill__row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 6px;
}
.gap-fill__row:last-child { margin-bottom: 0; }
.gap-fill__meta {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  min-width: 0;
}
.gap-fill__name {
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 140px;
}
.gap-fill__price {
  color: #dc2626;
  font-weight: 700;
  font-size: 13px;
}
.settle-block {
  margin-bottom: 10px;
}
.delivery-label {
  font-size: 13px;
  color: var(--hc-muted);
  margin-bottom: 6px;
}
.insight-alert {
  margin-bottom: 10px;
}
.insight-line {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 4px;
  font-size: 12px;
}
.insight-line.muted {
  color: var(--hc-muted);
  justify-content: flex-start;
  flex-wrap: wrap;
}
.why-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;
  margin-bottom: 12px;
}
.why-label {
  font-size: 12px;
  color: var(--hc-muted);
  margin-right: 4px;
}
.related-card {
  margin-top: 16px;
}
.related-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}
.related-sub {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  font-weight: 400;
  color: var(--hc-muted);
}
.related-tip {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--hc-muted);
}
.related-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}
.related-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 8px 10px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 10px;
}
.related-check {
  flex: 1;
  height: auto;
  align-items: flex-start;
}
.related-check :deep(.el-checkbox__label) {
  width: 100%;
  white-space: normal;
}
.related-body {
  display: flex;
  gap: 10px;
  align-items: center;
}
.related-cover {
  width: 56px;
  height: 56px;
  object-fit: cover;
  border-radius: 8px;
  background: #f3f4f6;
}
.related-meta {
  min-width: 0;
}
.related-name {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.3;
}
.related-reason {
  margin-top: 2px;
  font-size: 12px;
  color: var(--hc-muted);
}
.related-price {
  margin-top: 4px;
  color: #dc2626;
  font-weight: 600;
  font-size: 14px;
}
.related-sku {
  margin-left: 8px;
  color: var(--hc-muted);
  font-weight: 400;
  font-size: 12px;
}
</style>