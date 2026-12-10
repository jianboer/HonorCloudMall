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
          <el-select v-model="tradeInQuoteId" placeholder="以旧换新估价（可选）" clearable style="width:100%;margin-bottom:10px" @change="scheduleOrderPreview">
            <el-option v-for="q in tradeInQuotes" :key="q.id" :label="`${q.deviceModel} · ¥${q.quoteAmount}`" :value="q.id" />
          </el-select>
          <div v-else-if="couponPreview && !preview" class="summary-row discount">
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
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'

let previewTimer = null
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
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

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  await reloadCart()
})

watch(goodsAmount, () => {
  if (coupon.value) previewCoupon()
  scheduleOrderPreview()
})

watch(
  () => [selectedRows.value.length, coupon.value, pointsToUse.value, addressId.value, tradeInQuoteId.value],
  () => scheduleOrderPreview(),
  { deep: true }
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
      tradeInQuoteId: tradeInQuoteId.value || null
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
    const body = {
      couponCode: coupon.value || null,
      addressId: addressId.value,
      remark: remark.value || null,
      pointsToUse: pointsToUse.value || null,
      invoiceTitle: invoiceTitle.value || null,
      invoiceTaxNo: invoiceTaxNo.value || null,
      skuIds,
      tradeInQuoteId: tradeInQuoteId.value || null
    }
    const idem = newIdempotentKey()
    const order = await http.post('/trade/orders', body, { headers: { 'X-Idempotent-Key': idem } })
    ElMessage.success(`订单已创建：${order.order.orderNo}，未勾选商品仍保留在购物车`)
    router.push(`/orders/${order.order.id}`)
  } catch (e) {
    ElMessage.error(e.message)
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
</style>