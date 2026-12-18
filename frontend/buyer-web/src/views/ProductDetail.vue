<template>
  <el-card v-loading="loading" class="detail" shadow="never">
    <el-breadcrumb v-if="detail" separator="/" class="crumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item v-if="detail.categoryId" :to="{ path: '/categories', query: { categoryId: detail.categoryId } }">
        分类
      </el-breadcrumb-item>
      <el-breadcrumb-item>{{ detail.name }}</el-breadcrumb-item>
    </el-breadcrumb>
    <div v-if="detail" class="detail-grid">
      <div class="detail-media">
        <img :src="detail.coverUrl" class="cover" alt="" />
      </div>
      <div class="detail-info">
        <h1 class="title">{{ detail.name }}</h1>
        <p class="sub">{{ detail.subtitle }}</p>
        <p class="meta">售价 ¥{{ detail.minPrice }} · 销量 {{ detail.salesCount ?? 0 }}</p>
        <p v-if="detail.shopId" class="meta shop-link">
          店铺：
          <el-link type="primary" @click="router.push(`/shops/${detail.shopId}`)">进店逛逛</el-link>
        </p>
        <div v-if="shopHealth" class="shop-health">
          <div class="shop-health__head">
            <strong>店铺健康分</strong>
            <el-tag size="small" :type="shopHealth.overall >= 85 ? 'success' : 'warning'" effect="light" round>
              综合 {{ shopHealth.overall }}
            </el-tag>
          </div>
          <p class="shop-health__summary">{{ shopHealth.summary }}</p>
          <div class="radar">
            <div class="radar-item">
              <span>口碑</span>
              <el-progress :percentage="shopHealth.ratingScore" :stroke-width="10" :show-text="false" />
              <em>{{ shopHealth.ratingScore }}</em>
            </div>
            <div class="radar-item">
              <span>回复</span>
              <el-progress :percentage="shopHealth.replyScore" :stroke-width="10" status="warning" :show-text="false" />
              <em>{{ shopHealth.replyScore }}</em>
            </div>
            <div class="radar-item">
              <span>服务</span>
              <el-progress :percentage="shopHealth.serviceScore" :stroke-width="10" status="success" :show-text="false" />
              <em>{{ shopHealth.serviceScore }}</em>
            </div>
          </div>
        </div>
        <el-button round @click="toggleFavorite">♥ 收藏商品</el-button>
        <el-button round :type="inCompare ? 'warning' : 'default'" @click="addCompare">⇄ {{ inCompare ? '已在对比' : '加入对比' }}</el-button>
        <el-button round plain type="info" @click="router.push('/group-buy')">拼团特惠</el-button>
        <div class="alert-row">
          <el-button
            round
            size="small"
            :type="alertOn.ARRIVAL ? 'success' : 'default'"
            @click="toggleAlert('ARRIVAL')"
          >
            {{ alertOn.ARRIVAL ? '已设到货提醒' : '到货提醒' }}
          </el-button>
          <el-button
            round
            size="small"
            :type="alertOn.PRICE_DROP ? 'success' : 'default'"
            @click="openPriceAlert"
          >
            {{ alertOn.PRICE_DROP ? '已设降价提醒' : '降价提醒' }}
          </el-button>
          <el-link type="primary" class="alert-link" @click="router.push('/product-alerts')">我的提醒</el-link>
        </div>
        <el-divider />
        <h3 class="section">选择规格</h3>
        <p v-if="skuStats.length" class="sku-stats-hint">别人怎么选 · 近 30 天购买占比</p>
        <div v-if="detail.skus?.length" class="sku-pick">
          <el-radio-group v-model="pickedSkuId" size="large">
            <el-radio-button v-for="s in detail.skus" :key="s.id" :value="s.id">
              {{ s.skuName }} ¥{{ s.price }}
              <span v-if="statOf(s.id)" class="sku-share" :class="{ hot: statOf(s.id).hotPick }">
                {{ statOf(s.id).orderSharePercent }}%
                <em v-if="statOf(s.id).hotPick">热选</em>
              </span>
              <span v-if="stocks[s.id] != null" class="stock">库存 {{ stocks[s.id] }}</span>
            </el-radio-button>
          </el-radio-group>
          <div v-if="hotStat" class="hot-tip">{{ hotStat.hint }} · 已默认勾选热选规格</div>
        </div>
        <div class="buy-row">
          <el-input-number
            v-model="qty"
            :min="1"
            :max="qtyMax"
            size="large"
            @change="onQtyChange"
          />
          <span v-if="pickedStock != null" class="stock-hint">库存 {{ pickedStock }}</span>
          <el-button type="primary" size="large" @click="addCartPicked">加入购物车</el-button>
          <el-button type="warning" size="large" plain @click="openBuy">立即购买</el-button>
        </div>
      </div>
    </div>

    <el-divider />
    <h3 class="section">商品评价 <small class="hint">（须已购买）</small></h3>
    <el-form v-if="detail" :model="review" class="review-form" @submit.prevent>
      <el-rate v-model="review.rating" />
      <el-input v-model="review.content" placeholder="写下评价" style="width:220px" />
      <el-upload
        v-model:file-list="reviewFiles"
        list-type="picture-card"
        :http-request="uploadReviewImage"
        accept="image/*"
        :limit="6"
      >
        <span class="upload-plus">+</span>
      </el-upload>
      <el-button type="primary" @click="submitReview">提交</el-button>
    </el-form>
    <el-timeline class="timeline">
      <el-timeline-item v-for="r in reviews" :key="r.id">
        <div><b>{{ r.username }}</b> · {{ r.rating }} 星 · {{ r.createdAt }}</div>
        <div>{{ r.content }}</div>
        <div v-if="r.imageUrls" class="pics">
          <img v-for="(url, i) in splitUrls(r.imageUrls)" :key="i" :src="url.trim()" alt="" />
        </div>
        <div v-if="r.merchantReply" class="reply">商家回复：{{ r.merchantReply }}</div>
      </el-timeline-item>
    </el-timeline>

    <el-dialog v-model="buyVisible" title="确认购买" width="440px" align-center>
      <el-select v-model="addressId" placeholder="收货地址" style="width:100%;margin-bottom:12px">
        <el-option v-for="a in addresses" :key="a.id" :label="`${a.receiverName} ${a.detail}`" :value="a.id" />
      </el-select>
      <div class="buy-dialog-qty">
        <span>购买数量</span>
        <el-input-number v-model="qty" :min="1" :max="qtyMax" @change="onQtyChange" />
        <span v-if="pickedStock != null" class="stock-hint">库存 {{ pickedStock }}</span>
      </div>
      <p v-if="!addresses.length" class="hint">暂无地址，请先 <router-link to="/addresses">添加地址</router-link></p>
      <template #footer>
        <el-button @click="buyVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!addressId" @click="buyNow">提交订单</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="priceAlertVisible" title="降价提醒" width="360px">
      <p class="hint">当前售价 ¥{{ detail?.minPrice }}，降到目标价以下时通知您。</p>
      <el-input-number v-model="priceTarget" :min="0.01" :max="999999" :precision="2" style="width:100%" />
      <template #footer>
        <el-button @click="priceAlertVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPriceAlert">确定</el-button>
      </template>
    </el-dialog>

    <el-divider v-if="alsoLike.length" />
    <section v-if="alsoLike.length" class="also-like">
      <h3 class="section">猜你喜欢</h3>
      <el-row :gutter="12">
        <el-col v-for="p in alsoLike" :key="p.id" :xs="12" :sm="8" :md="6">
          <ProductCard
            :cover-url="p.coverUrl"
            :name="p.name"
            :subtitle="p.subtitle"
            :price="p.minPrice"
            :sales="p.salesCount"
            @click="router.push(`/products/${p.id}`)"
          />
        </el-col>
      </el-row>
    </section>
  </el-card>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import ProductCard from '../components/ProductCard.vue'
import { isInCompare, toggleCompare } from '../utils/compare'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)
const reviews = ref([])
const stocks = ref({})
const review = reactive({ rating: 5, content: '', imageUrls: '' })
const reviewFiles = ref([])
const reviewUploadedUrls = ref([])
const alertOn = reactive({ ARRIVAL: false, PRICE_DROP: false })
const priceAlertVisible = ref(false)
const priceTarget = ref(0)
const pickedSkuId = ref(null)
const qty = ref(1)
const buyVisible = ref(false)
const addresses = ref([])
const addressId = ref(null)
const alsoLike = ref([])
const shopHealth = ref(null)
const compareTick = ref(0)
const skuStats = ref([])

const hotStat = computed(() => skuStats.value.find((s) => s.hotPick) || null)

function statOf(skuId) {
  return skuStats.value.find((s) => s.skuId === skuId) || null
}

const inCompare = computed(() => {
  compareTick.value
  return detail.value ? isInCompare(detail.value.id) : false
})

const pickedStock = computed(() => {
  if (!pickedSkuId.value) return null
  const s = stocks.value[pickedSkuId.value]
  return s == null ? null : Number(s)
})

const qtyMax = computed(() => {
  if (pickedStock.value == null) return 99
  return Math.max(1, Math.min(99, pickedStock.value))
})

watch(pickedSkuId, () => {
  if (pickedStock.value != null && qty.value > pickedStock.value) {
    qty.value = Math.max(1, pickedStock.value)
  }
})

function onQtyChange(val) {
  const n = Number(val)
  if (pickedStock.value == null) return
  if (Number.isFinite(n) && n > pickedStock.value) {
    qty.value = Math.max(1, pickedStock.value)
    ElMessage.warning(`购买数量不能超过库存（当前库存 ${pickedStock.value}）`)
  }
}

function assertStockOk() {
  if (pickedStock.value == null) return true
  if (pickedStock.value <= 0) {
    ElMessage.warning('该规格暂无库存')
    return false
  }
  if (qty.value > pickedStock.value) {
    ElMessage.warning(`购买数量不能超过库存（当前库存 ${pickedStock.value}）`)
    qty.value = pickedStock.value
    return false
  }
  return true
}

onMounted(load)

function splitUrls(s) {
  return s.split(',').filter(Boolean)
}

async function loadStocks(skus) {
  const map = {}
  await Promise.all((skus || []).map(async (s) => {
    try {
      const st = await http.get(`/inventory/${s.id}`)
      map[s.id] = st?.available ?? 0
    } catch {
      map[s.id] = null
    }
  }))
  stocks.value = map
}

async function loadSkuStats() {
  skuStats.value = []
  try {
    skuStats.value = await http.get(`/products/${route.params.id}/sku-choice-stats`) || []
  } catch {
    skuStats.value = []
  }
}

async function load() {
  const productId = route.params.id
  if (!productId) return
  loading.value = true
  try {
    detail.value = await http.get(`/products/${route.params.id}`)
    if (route.params.id !== productId) return
    await loadSkuStats()
    if (route.params.id !== productId) return
    const hot = skuStats.value.find((s) => s.hotPick)
    const hotExists = hot && detail.value.skus?.some((s) => s.id === hot.skuId)
    pickedSkuId.value = hotExists ? hot.skuId : (detail.value.skus?.[0]?.id ?? null)
    reviews.value = await http.get(`/products/${route.params.id}/reviews`)
    await loadStocks(detail.value.skus)
    await Promise.all([loadAlsoLike(), loadShopHealth()])
    if (localStorage.getItem('token')) {
      await refreshAlerts()
      http.post('/users/growth/tasks/BROWSE/complete').catch(() => {})
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function openBuy() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  if (!pickedSkuId.value) { ElMessage.warning('请选择规格'); return }
  if (!assertStockOk()) return
  addresses.value = await http.get('/users/addresses')
  const def = addresses.value.find((a) => a.isDefault === 1)
  addressId.value = def?.id ?? addresses.value[0]?.id ?? null
  buyVisible.value = true
}

async function buyNow() {
  if (!assertStockOk()) return
  try {
    const body = { skuId: pickedSkuId.value, quantity: qty.value, addressId: addressId.value }
    const order = await http.post('/trade/orders/direct', body, { headers: { 'X-Idempotent-Key': newIdempotentKey() } })
    buyVisible.value = false
    router.push(`/orders/${order.order.id}`)
  } catch (e) {
    ElMessage.error(e.message || '下单失败，请检查库存后重试')
  }
}

function pushOfflineCart(skuId, quantity) {
  const capped = pickedStock.value != null ? Math.min(quantity, Math.max(1, pickedStock.value)) : quantity
  const raw = JSON.parse(localStorage.getItem('offline_cart') || '[]')
  const existing = raw.find((l) => l.skuId === skuId)
  if (existing) existing.quantity = Math.min(99, existing.quantity + capped)
  else raw.push({ skuId, quantity: capped })
  localStorage.setItem('offline_cart', JSON.stringify(raw))
}

async function addCartPicked() {
  if (!pickedSkuId.value) { ElMessage.warning('请选择规格'); return }
  if (!assertStockOk()) return
  try {
    if (!localStorage.getItem('token')) {
      pushOfflineCart(pickedSkuId.value, qty.value)
      ElMessage.success('已暂存购物车，登录后自动合并')
      return
    }
    await http.post('/trade/cart', { skuId: pickedSkuId.value, quantity: qty.value })
    ElMessage.success('已加入购物车')
  } catch (e) {
    ElMessage.error(e.message || '加购失败，请检查库存')
  }
}

async function toggleFavorite() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await http.post(`/users/favorites/${detail.value.id}`)
  ElMessage.success('已收藏')
}

async function uploadReviewImage({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  const path = await http.post('/products/upload', fd, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
  const url = path.startsWith('http') ? path : `${window.location.origin}${path}`
  reviewUploadedUrls.value.push(url)
}

async function submitReview() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  const payload = {
    rating: review.rating,
    content: review.content,
    imageUrls: reviewUploadedUrls.value.join(',')
  }
  await http.post(`/products/${route.params.id}/reviews`, payload)
  ElMessage.success('评价已提交')
  reviews.value = await http.get(`/products/${route.params.id}/reviews`)
  review.content = ''
  review.imageUrls = ''
  reviewFiles.value = []
  reviewUploadedUrls.value = []
}

async function refreshAlerts() {
  try {
    const mine = await http.get('/products/alerts/mine')
    const pid = Number(route.params.id)
    alertOn.ARRIVAL = mine.some((a) => a.productId === pid && a.alertType === 'ARRIVAL')
    alertOn.PRICE_DROP = mine.some((a) => a.productId === pid && a.alertType === 'PRICE_DROP')
  } catch { /* ignore */ }
}

async function toggleAlert(type) {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  const pid = route.params.id
  if (alertOn[type]) {
    await http.delete(`/products/alerts/${pid}/${type}`)
    alertOn[type] = false
    ElMessage.success('已取消提醒')
    return
  }
  await http.post(`/products/alerts/${pid}`, { alertType: type, targetPrice: null })
  alertOn[type] = true
  ElMessage.success('订阅成功')
}

function openPriceAlert() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  if (alertOn.PRICE_DROP) {
    toggleAlert('PRICE_DROP')
    return
  }
  const base = Number(detail.value?.minPrice || 0)
  priceTarget.value = base > 1 ? Math.floor(base * 0.9 * 100) / 100 : base
  priceAlertVisible.value = true
}

async function confirmPriceAlert() {
  const pid = route.params.id
  await http.post(`/products/alerts/${pid}`, {
    alertType: 'PRICE_DROP',
    targetPrice: priceTarget.value
  })
  alertOn.PRICE_DROP = true
  priceAlertVisible.value = false
  ElMessage.success('降价提醒已设置')
}

async function loadAlsoLike() {
  alsoLike.value = []
  const cat = detail.value?.categoryId
  try {
    if (cat) {
      const page = await http.get('/products', {
        params: { page: 1, size: 8, categoryId: cat, sort: 'sales' }
      })
      alsoLike.value = (page.records || []).filter((p) => p.id !== detail.value.id).slice(0, 4)
    }
    if (!alsoLike.value.length) {
      const rec = await http.get('/home/recommend-products', { params: { size: 4 } })
      alsoLike.value = (rec || []).filter((p) => p.id !== detail.value.id).slice(0, 4)
    }
  } catch { /* ignore */ }
}

async function loadShopHealth() {
  shopHealth.value = null
  const shopId = detail.value?.shopId
  if (!shopId) return
  try {
    shopHealth.value = await http.get(`/products/shops/${shopId}/health`)
  } catch {
    shopHealth.value = null
  }
}

function addCompare() {
  const r = toggleCompare(detail.value.id)
  compareTick.value++
  if (r === 'full') {
    ElMessage.warning('对比栏已满（最多 4 款）')
    return
  }
  if (r === 'added') ElMessage.success('已加入对比栏')
  else ElMessage.info('已移出对比栏')
}
</script>

<style scoped>
.detail {
  max-width: 1000px;
  margin: 0 auto;
}

.crumb {
  margin-bottom: 16px;
}

.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 32px;
}

@media (max-width: 768px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}

.cover {
  width: 100%;
  max-height: 400px;
  object-fit: cover;
  border-radius: var(--hc-radius);
  background: #f1f5f9;
}

.title {
  margin: 0 0 8px;
  font-size: 26px;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.sub {
  margin: 0 0 8px;
  color: var(--hc-muted);
}

.meta {
  margin: 0 0 16px;
  font-size: 13px;
  color: var(--hc-muted);
}

.section {
  margin: 0 0 12px;
  font-size: 16px;
}

.sku-pick {
  margin-bottom: 16px;
}

.sku-stats-hint {
  margin: -4px 0 8px;
  font-size: 12px;
  color: var(--hc-muted);
}

.sku-share {
  margin-left: 6px;
  font-size: 11px;
  color: #64748b;
}
.sku-share.hot {
  color: #dc2626;
  font-weight: 700;
}
.sku-share em {
  font-style: normal;
  margin-left: 2px;
  padding: 0 4px;
  border-radius: 4px;
  background: #fee2e2;
  font-size: 10px;
}

.hot-tip {
  margin-top: 8px;
  font-size: 12px;
  color: #b45309;
}

.stock {
  font-size: 11px;
  color: #10b981;
  margin-left: 4px;
}

.stock-hint {
  font-size: 13px;
  color: var(--hc-muted);
}

.buy-dialog-qty {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 8px;
}

.buy-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.review-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
  margin-bottom: 16px;
}

.timeline {
  margin-top: 8px;
}

.pics {
  display: flex;
  gap: 8px;
  margin-top: 6px;
  flex-wrap: wrap;
}

.pics img {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 8px;
}

.reply {
  color: var(--hc-muted);
  font-size: 13px;
  margin-top: 4px;
  padding: 8px 12px;
  background: #f8fafc;
  border-radius: 8px;
}

.hint {
  color: var(--hc-muted);
  font-size: 13px;
}

.shop-link {
  margin-top: -8px;
}

.shop-health {
  margin: 0 0 14px;
  padding: 12px;
  border-radius: 10px;
  background: #f8fafc;
  border: 1px solid var(--el-border-color-lighter);
}
.shop-health__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.shop-health__summary {
  margin: 6px 0 10px;
  font-size: 12px;
  color: var(--hc-muted);
}
.radar-item {
  display: grid;
  grid-template-columns: 36px 1fr 36px;
  gap: 8px;
  align-items: center;
  margin-bottom: 6px;
  font-size: 12px;
}
.radar-item em {
  font-style: normal;
  text-align: right;
  color: var(--hc-muted);
}

.also-like {
  margin-top: 8px;
}

.alert-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  margin-top: 12px;
}

.alert-link {
  font-size: 13px;
  margin-left: 4px;
}

.upload-plus {
  font-size: 24px;
  color: var(--hc-muted);
}
</style>