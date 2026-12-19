<template>
  <section class="basket-page">
    <header class="basket-title">
      <h1>确认订单</h1>
      <router-link :to="cartRoute">← 返回购物车修改</router-link>
    </header>
    <el-skeleton v-if="loading" animated :rows="10" />
    <el-empty v-else-if="failed" class="sheet" :description="failed"
      ><el-button @click="router.replace(cartRoute)"
        >返回购物车</el-button
      ></el-empty
    >
    <div v-else class="checkout-grid">
      <div class="checkout-form">
        <section class="sheet">
          <header>
            <MapPin />
            <h2>收货地址</h2>
            <router-link to="/addresses">管理地址 →</router-link>
          </header>
          <div class="address-list">
            <button
              v-for="a in addresses"
              :key="a.id"
              :aria-pressed="addressId === a.id"
              @click="addressId = a.id"
            >
              <strong>{{ a.receiverName }}</strong>　{{ a.receiverPhone }}
              <small v-if="a.isDefault">默认</small>
              <p>
                {{
                  [a.province, a.city, a.district, a.detail]
                    .filter(Boolean)
                    .join(' ')
                }}
              </p>
              <Check v-if="addressId === a.id" :size="16" />
            </button>
          </div>
          <el-button
            v-if="!addresses.length"
            type="primary"
            plain
            @click="router.push('/addresses')"
            >添加收货地址</el-button
          >
        </section>
        <section class="sheet">
          <header>
            <Package />
            <h2>商品清单</h2>
            <span>{{ count }} 件</span>
          </header>
          <article v-for="group in groups" :key="group.key">
            <h3>{{ group.name }}</h3>
            <div v-for="r in group.rows" :key="r.skuId" class="order-item">
              <div class="item-info">
                <StorePhoto :name="r.productName" :url="r.coverUrl" />
                <div>
                  <b>{{ r.productName }}</b>
                  <p>{{ r.skuName }}</p>
                </div>
              </div>
              <span>{{ money(r.price) }} × {{ r.quantity }}</span
              ><b>{{ money(lineAmount(r)) }}</b>
            </div>
          </article>
          <el-alert
            v-if="duplicateResult?.hasDuplicates"
            class="insight-alert"
            type="warning"
            :closable="false"
            show-icon
            :title="duplicateResult.summary"
          >
            <div
              v-for="h in duplicateResult.hits.slice(0, 3)"
              :key="`${h.orderId}-${h.skuId}`"
              class="insight-line"
            >
              <span
                >{{ h.productName }} · {{ h.skuName }}（{{ h.status }}）</span
              >
              <el-button
                link
                type="primary"
                size="small"
                @click="router.push(`/orders/${h.orderId}`)"
                >看原单</el-button
              >
            </div>
          </el-alert>

          <el-input
            v-model="remark"
            placeholder="订单备注（选填）"
            aria-label="订单备注"
          />
        </section>
        <section class="sheet">
          <header>
            <Truck />
            <h2>配送与送达</h2>
          </header>
          <div class="settle-block">
            <el-radio-group v-model="deliveryPreference" size="small">
              <el-radio-button value="NORMAL">标准配送</el-radio-button>
              <el-radio-button value="FLEX">闲时达 · 减运费</el-radio-button>
            </el-radio-group>
          </div>
          <div class="settle-block">
            <el-checkbox v-model="lateCompensation"
              >开通慢必赔（超时赔 50 积分）</el-checkbox
            >
          </div>

          <div class="settle-block">
            <div class="delivery-label">期望送达日（可选）</div>
            <el-date-picker
              v-model="preferredDeliveryDate"
              type="date"
              value-format="YYYY-MM-DD"
              placeholder="不选则按标准/闲时达估算"
              style="width: 260px"
              :disabled-date="disablePastDelivery"
            >
              <template #default="{ text, dayjs }"
                ><span
                  :class="{
                    occupied: occupied.has(dayjs.format('YYYY-MM-DD')),
                  }"
                  >{{ text }}</span
                ></template
              > </el-date-picker
            ><small v-if="occupied.size">橙点表示已有订单预计送达</small>
          </div>
          <el-alert
            v-if="deliveryConflict"
            class="insight-alert"
            :type="deliveryConflict.conflict ? 'error' : 'success'"
            :closable="false"
            show-icon
            :title="deliveryConflict.summary"
          >
            <div
              v-if="deliveryConflict.upcoming?.length"
              class="insight-line muted"
            >
              近期送达：
              <el-tag
                v-for="s in deliveryConflict.upcoming.slice(0, 5)"
                :key="s.orderId"
                size="small"
                :type="
                  s.estimatedDate === deliveryConflict.thisOrderEta
                    ? 'danger'
                    : 'info'
                "
                effect="plain"
                round
                style="margin: 2px"
              >
                {{ s.estimatedDate }}
              </el-tag>
            </div>
            <div
              v-if="
                deliveryConflict.conflict &&
                deliveryConflict.suggestedDates?.length
              "
              class="insight-line"
            >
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
        </section>
        <section class="sheet">
          <header>
            <Gift />
            <h2>礼盒与发票</h2>
          </header>
          <div class="settle-block">
            <el-switch
              v-model="giftMode"
              active-text="礼盒模式"
              @change="onGiftToggle"
            />
            <el-switch
              v-if="giftMode"
              v-model="hidePriceOnReceipt"
              active-text="签收单隐藏价格"
              style="margin-left: 8px"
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
            style="margin-bottom: 10px"
          />

          <div class="pair">
            <el-input
              v-model="invoiceTitle"
              placeholder="发票抬头（选填）"
            /><el-input v-model="invoiceTaxNo" placeholder="税号（选填）" />
          </div>
        </section>
      </div>
      <aside class="sheet bill">
        <header>
          <TicketPercent />
          <h2>优惠与结算</h2>
        </header>
        <label>优惠券</label>
        <el-select
          :model-value="coupon || undefined"
          clearable
          filterable
          allow-create
          default-first-option
          placeholder="选择优惠券或输入券码后回车"
          @change="coupon = $event || ''"
        >
          <el-option
            v-for="c in usableCoupons"
            :key="c.code"
            :value="c.code"
            :label="c.title + ' · ' + c.code"
            :disabled="goodsAmount < Number(c.minAmount)"
          />
        </el-select>
        <div
          v-if="
            preview &&
            withoutCoupon &&
            Number(preview.payAmount) > Number(withoutCoupon.payAmount)
          "
          class="coupon-warning"
        >
          不用券仅需 {{ money(withoutCoupon.payAmount) }}，可少付
          {{
            money(preview.payAmount - withoutCoupon.payAmount)
          }}。用券可能影响满减或包邮。
          <el-button link type="primary" @click="coupon = ''"
            >取消用券</el-button
          >
        </div>
        <label>以旧换新</label>
        <el-select
          v-model="tradeInQuoteId"
          clearable
          placeholder="选择估价单（可选）"
        >
          <el-option
            v-for="q in tradeInQuotes"
            :key="q.id"
            :label="q.deviceModel + ' · ' + money(q.quoteAmount)"
            :value="q.id"
          />
        </el-select>
        <div class="points-row">
          使用积分<el-input-number
            v-model="pointsToUse"
            :min="0"
            :step="100"
            :precision="0"
            controls-position="right"
            aria-label="使用积分"
          />
        </div>
        <div class="bill-line">
          商品金额<span>{{ money(goodsAmount) }}</span>
        </div>
        <template v-if="preview">
          <div class="bill-line">
            运费{{ preview.freeShipping ? '（包邮）' : ''
            }}<span>{{
              money(
                Number(preview.shippingFee) +
                  Number(preview.flexDeliveryDiscount || 0),
              )
            }}</span>
          </div>
          <template v-for="(name, key) in discounts" :key="key"
            ><div v-if="Number(preview[key]) > 0" class="bill-line amount">
              {{ name }}<span>−{{ money(preview[key]) }}</span>
            </div></template
          >
        </template>
        <p v-if="previewError" class="amount">
          {{ previewError }}
          <el-button link type="primary" @click="retry++">重试</el-button>
        </p>
        <p v-if="checkError" class="amount">
          送达或重复订单检查失败
          <el-button link @click="retry++">重试</el-button>
        </p>
        <div class="bill-total">
          应付金额<strong>{{
            preview
              ? money(preview.payAmount)
              : previewLoading
                ? '试算中…'
                : '—'
          }}</strong>
        </div>
        <el-button
          class="submit-order"
          type="primary"
          round
          :loading="submitting"
          :disabled="!ready"
          @click="checkout"
          >{{ addressId ? '提交订单' : '请选择收货地址' }}</el-button
        >
      </aside>
    </div>
  </section>
</template>
<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Truck, MapPin, Package, Gift, Check, TicketPercent } from '@lucide/vue'
import StorePhoto from '../components/StorePhoto.vue'
import http, { newIdempotentKey } from '../api'
import {
  useCartLines,
  money,
  lineAmount,
  selectionKey,
} from '../utils/cartLines'
import '../styles/checkout.css'
const route = useRoute(),
  router = useRouter()
const { rows, groups, loadLines } = useCartLines()
const cartRoute = { path: '/cart', query: { gift: route.query.gift } }
const skuIds = [
  ...new Set(
    String(route.query.skuIds || '')
      .split(',')
      .map(Number)
      .filter((n) => Number.isSafeInteger(n) && n > 0),
  ),
]
const loading = ref(true),
  failed = ref(''),
  submitting = ref(false)
const addresses = ref([])
const addressId = ref(null)
const coupon = ref('')

const remark = ref('')
const pointsToUse = ref(0)
const invoiceTitle = ref('')
const invoiceTaxNo = ref('')
const myCoupons = ref([])

const preview = ref(null)
const previewLoading = ref(false)
const tradeInQuoteId = ref(null)
const tradeInQuotes = ref([])

const giftMode = ref(route.query.gift === '1')
const hidePriceOnReceipt = ref(true)
const giftMessage = ref('愿你每天都有小确幸')
const deliveryPreference = ref('NORMAL')
const lateCompensation = ref(false)
const preferredDeliveryDate = ref(null)
const duplicateResult = ref(null)
const deliveryConflict = ref(null)

const retry = ref(0),
  previewError = ref(''),
  checkError = ref(false)
const discounts = {
  couponDiscount: '优惠券',
  fullReductionDiscount: '满减',
  pointsDiscount: '积分抵现',
  tradeInDiscount: '以旧换新',
  flexDeliveryDiscount: '闲时达减免',
}
const count = computed(() => rows.value.reduce((s, r) => s + r.quantity, 0))
const goodsAmount = computed(() =>
  rows.value.reduce((s, r) => s + lineAmount(r), 0),
)
const occupied = computed(
  () =>
    new Set(
      (deliveryConflict.value?.upcoming || []).map((s) => s.estimatedDate),
    ),
)
const usableCoupons = computed(() =>
  myCoupons.value.filter((c) => c.claimStatus !== 'USED'),
)

function onGiftToggle(on) {
  if (on && !giftMessage.value) giftMessage.value = '愿你每天都有小确幸'
  if (on) hidePriceOnReceipt.value = true
}

function checkoutExtras() {
  return {
    giftMode: giftMode.value,
    giftMessage: giftMode.value ? giftMessage.value || null : null,
    hidePriceOnReceipt: giftMode.value ? hidePriceOnReceipt.value : false,
    deliveryPreference: deliveryPreference.value,
    lateCompensation: lateCompensation.value,
    preferredDeliveryDate: preferredDeliveryDate.value || null,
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
  if (!localStorage.getItem('token')) return router.replace('/login')
  window.scrollTo(0, 0)
  try {
    if (!skuIds.length) {
      failed.value = '请先在购物车选择商品'
      return
    }
    const [, addr, mine, quotes] = await Promise.all([
      loadLines(skuIds),
      http.get('/users/addresses'),
      http.get('/promotions/coupons/mine/detail').catch(() => []),
      http.get('/trade/trade-in/quotes/mine').catch(() => []),
    ])
    if (
      rows.value.length !== skuIds.length ||
      rows.value.some((r) => !r.valid)
    ) {
      failed.value = '购物车商品已变动，请重新选择'
      return
    }
    addresses.value = addr || []
    addressId.value =
      (addresses.value.find((a) => a.isDefault === 1) || addresses.value[0])
        ?.id ?? null
    myCoupons.value = mine || []
    tradeInQuotes.value = (quotes || []).filter((q) => q.status === 'QUOTED')
    const saved = Number(localStorage.getItem('trade_in_quote_id'))
    if (tradeInQuotes.value.some((q) => q.id === saved))
      tradeInQuoteId.value = saved
  } catch (e) {
    failed.value = e.message || '加载订单失败'
  } finally {
    loading.value = false
  }
})
const payload = computed(() => ({
  skuIds,
  addressId: addressId.value,
  couponCode: coupon.value?.trim() || null,
  pointsToUse: pointsToUse.value || null,
  tradeInQuoteId: tradeInQuoteId.value || null,
  ...checkoutExtras(),
}))
const withoutCoupon = ref(null)
const initialized = computed(() => !loading.value && !failed.value)
watch([initialized, payload, retry], ([init, body], _, cleanup) => {
  if (!init) return
  preview.value = null
  withoutCoupon.value = null
  previewLoading.value = true
  previewError.value = ''
  let stale = false
  const timer = setTimeout(async () => {
    try {
      const [result, baseline] = await Promise.all([
        http.post('/trade/cart/preview', body),
        body.couponCode
          ? http
              .post('/trade/cart/preview', { ...body, couponCode: null })
              .catch(() => null)
          : null,
      ])
      if (stale) return
      if (
        Math.round(result.goodsTotal * 100) !==
        Math.round(goodsAmount.value * 100)
      )
        throw new Error('商品金额已变化，请返回购物车核对')
      preview.value = result
      withoutCoupon.value = baseline
    } catch (e) {
      if (!stale) previewError.value = e.message || '试算失败'
    } finally {
      if (!stale) previewLoading.value = false
    }
  }, 250)
  cleanup(() => {
    stale = true
    clearTimeout(timer)
  })
})
watch(
  [initialized, deliveryPreference, preferredDeliveryDate, retry],
  async ([init, mode, date], _, cleanup) => {
    if (!init) return
    let stale = false
    cleanup(() => {
      stale = true
    })
    checkError.value = false
    duplicateResult.value = null
    deliveryConflict.value = null
    try {
      const [duplicates, delivery] = await Promise.all([
        http.post('/trade/checkout/duplicate-check', { skuIds }),
        http.post('/trade/checkout/delivery-conflicts', {
          deliveryPreference: mode,
          preferredDeliveryDate: date || null,
        }),
      ])
      if (!stale) {
        duplicateResult.value = duplicates
        deliveryConflict.value = delivery
      }
    } catch {
      if (!stale) checkError.value = true
    }
  },
)
const ready = computed(
  () =>
    !!(
      addressId.value &&
      preview.value &&
      duplicateResult.value &&
      deliveryConflict.value &&
      !submitting.value
    ),
)
async function checkout() {
  if (!ready.value) return
  submitting.value = true
  try {
    if (duplicateResult.value?.hasDuplicates) {
      await ElMessageBox.confirm(
        duplicateResult.value.summary + '，仍要继续下单吗？',
        '重复下单提醒',
        {
          type: 'warning',
          confirmButtonText: '仍要下单',
          cancelButtonText: '再想想',
        },
      )
    }
    if (deliveryConflict.value?.conflict) {
      await ElMessageBox.confirm(
        deliveryConflict.value.summary + '，仍按该日送达？',
        '到货冲突提醒',
        {
          type: 'warning',
          confirmButtonText: '继续结算',
          cancelButtonText: '改日达',
        },
      )
    }

    const body = {
      ...payload.value,
      remark: remark.value || null,
      invoiceTitle: invoiceTitle.value || null,
      invoiceTaxNo: invoiceTaxNo.value || null,
    }
    const live = await http.get('/trade/cart/details')
    if (
      rows.value.some(
        (r) =>
          !live.some(
            (s) =>
              s.skuId === r.skuId &&
              s.valid &&
              s.quantity === r.quantity &&
              Number(s.price) === Number(r.price),
          ),
      )
    ) {
      failed.value = '购物车商品已变动，请返回重新确认'
      return
    }
    const order = await http.post('/trade/orders', body, {
      headers: { 'X-Idempotent-Key': newIdempotentKey() },
    })
    sessionStorage.removeItem(selectionKey())
    ElMessage.success('订单已创建，未勾选商品仍保留在购物车')
    await router.replace('/orders/' + order.order.id)
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '下单失败')
  } finally {
    submitting.value = false
  }
}
</script>
