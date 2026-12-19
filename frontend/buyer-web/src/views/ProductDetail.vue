<template>
  <div class="product-page">
    <el-skeleton v-if="loading" :rows="10" animated />
    <el-empty v-else-if="!detail" description="商品暂时无法加载"
      ><el-button @click="load">重试</el-button
      ><el-button @click="router.push('/categories')"
        >浏览其他商品</el-button
      ></el-empty
    >
    <template v-else>
      <el-breadcrumb separator="/" class="crumb">
        <el-breadcrumb-item to="/">首页</el-breadcrumb-item>
        <el-breadcrumb-item
          :to="{
            path: '/categories',
            query: { categoryId: detail.categoryId },
          }"
          >商品分类</el-breadcrumb-item
        >
        <el-breadcrumb-item>{{ detail.name }}</el-breadcrumb-item>
      </el-breadcrumb>
      <section class="purchase panel">
        <ProductGallery :product="detail">
          <div class="tools">
            <button
              :aria-pressed="favorite"
              :disabled="busy.favorite"
              @click="toggleFavorite"
            >
              <Heart :size="17" :fill="favorite ? 'currentColor' : 'none'" />{{
                favorite ? '已收藏' : '收藏商品'
              }}
            </button>
            <button :aria-pressed="inCompare" @click="addCompare">
              <Scale :size="17" />{{ inCompare ? '移出对比' : '加入对比' }}
            </button>
            <router-link v-if="inCompare" to="/compare">查看对比 →</router-link>
          </div>
        </ProductGallery>
        <div class="offer">
          <h1>{{ detail.name }}</h1>
          <p class="subtitle">{{ detail.subtitle }}</p>
          <div class="pricing">
            <div class="line">
              <span>售价</span
              ><strong
                ><small>¥</small
                >{{ money(picked?.price ?? detail.minPrice) }}</strong
              ><span class="sold">已售 {{ detail.salesCount ?? 0 }} 件</span>
            </div>
            <router-link v-for="a in deals" :key="a.id" to="/group-buy"
              ><Users :size="15" />{{ a.requiredMembers }} 人拼团 ¥{{
                money(a.groupPrice)
              }}
              · {{ detail.skus.find((s) => s.id === a.skuId)?.skuName }}　去拼团
              →</router-link
            >
          </div>
          <div class="spec-head">
            <h2>选择规格</h2>
            <span v-if="skuStats.length">别人怎么选 · 近 30 天购买占比</span>
          </div>
          <div class="options">
            <button
              v-for="s in detail.skus"
              :key="s.id"
              class="option"
              :aria-pressed="s.id === pickedSkuId"
              :disabled="stocks[s.id] === 0"
              @click="pickedSkuId = s.id"
            >
              <span
                >{{ s.skuName }} <b>¥{{ money(s.price) }}</b></span
              >
              <small v-if="stocks[s.id] === 0">暂时缺货</small>
              <small v-else-if="statOf(s.id)"
                ><em v-if="statOf(s.id).hotPick">热选</em
                >{{ statOf(s.id).orderSharePercent }}% 的买家选择</small
              >
              <Check v-if="s.id === pickedSkuId" :size="14" />
            </button>
          </div>
          <div class="quantity">
            <span>数量</span
            ><el-input-number
              v-model="qty"
              :min="1"
              :max="qtyMax"
              :precision="0"
              :disabled="!available"
              aria-label="购买数量"
              @change="onQtyChange"
            />
            <span aria-live="polite">{{
              !picked
                ? '暂无可选规格'
                : pickedStock == null
                  ? '库存以提交时为准'
                  : pickedStock > 0
                    ? '库存 ' + pickedStock + ' 件'
                    : '暂时缺货'
            }}</span>
          </div>
          <div class="actions">
            <el-button
              class="cart"
              :loading="busy.cart"
              :disabled="!available"
              @click="addCartPicked"
              ><ShoppingCart :size="19" />加入购物车</el-button
            >
            <el-button
              type="primary"
              :loading="busy.address"
              :disabled="!available"
              @click="openBuy"
              >立即购买</el-button
            >
            <router-link v-if="!deals.length" to="/group-buy"
              ><Users :size="16" />拼团专区</router-link
            >
          </div>
          <div class="tools alerts">
            <button
              :aria-pressed="alertOn.ARRIVAL"
              :disabled="busy.ARRIVAL"
              @click="toggleAlert('ARRIVAL')"
            >
              <Bell :size="16" />{{
                alertOn.ARRIVAL ? '已设到货提醒' : '到货提醒'
              }}
            </button>
            <button
              :aria-pressed="alertOn.PRICE_DROP"
              :disabled="busy.PRICE_DROP"
              @click="openPriceAlert"
            >
              <TrendingDown :size="16" />{{
                alertOn.PRICE_DROP ? '已设降价提醒' : '降价提醒'
              }}
            </button>
            <router-link to="/product-alerts">我的提醒 →</router-link>
          </div>
        </div>
      </section>
      <div class="below">
        <aside v-if="detail.shopId" class="panel merchant">
          <h2>
            <Store :size="20" />{{
              shopHealth?.shopName || shopName || '商品店铺'
            }}
          </h2>
          <template v-if="shopHealth">
            <div class="health">
              店铺健康分<b>{{ shopHealth.overall }}</b>
            </div>
            <div class="metric" v-for="(label, key) in metrics" :key="key">
              {{ label
              }}<el-progress
                :percentage="shopHealth[key]"
                :stroke-width="6"
                :show-text="false"
              /><span>{{ shopHealth[key] }}</span>
            </div>
            <p>{{ shopHealth.summary }}</p>
          </template>
          <el-button
            round
            plain
            type="primary"
            @click="router.push('/shops/' + detail.shopId)"
            >进店逛逛 →</el-button
          >
        </aside>
        <div class="content">
          <section class="panel facts">
            <h2>商品详情</h2>
            <dl>
              <div>
                <dt>商品名称</dt>
                <dd>{{ detail.name }}</dd>
              </div>
              <div>
                <dt>商品编号</dt>
                <dd>{{ detail.id }}</dd>
              </div>
              <div>
                <dt>商品卖点</dt>
                <dd>{{ detail.subtitle || '—' }}</dd>
              </div>
              <div>
                <dt>已选规格</dt>
                <dd>{{ picked?.skuName || '—' }}</dd>
              </div>
              <div v-for="(value, key) in attributes" :key="key">
                <dt>{{ labels[key] || key }}</dt>
                <dd>{{ value }}</dd>
              </div>
            </dl>
          </section>
          <ProductReviews :product-id="detail.id" />
        </div>
      </div>
      <section v-if="alsoLike.length" class="recommend">
        <h2>猜你喜欢</h2>
        <div class="related">
          <ProductCard
            v-for="p in alsoLike"
            :key="p.id"
            :name="p.name"
            :cover-url="p.coverUrl"
            :subtitle="p.subtitle"
            :price="p.minPrice"
            :sales="p.salesCount"
            @click="router.push('/products/' + p.id)"
          />
        </div>
      </section>
      <el-dialog
        v-model="buyVisible"
        title="确认购买"
        width="440px"
        align-center
      >
        <div class="order-summary">
          <StorePhoto :name="detail.name" :url="detail.coverUrl" />
          <div>
            {{ detail.name }}
            <p>{{ picked?.skuName }}</p>
          </div>
          <strong>小计 ¥{{ money((picked?.price ?? 0) * qty) }}</strong>
        </div>
        <el-select
          v-model="addressId"
          placeholder="收货地址"
          style="width: 100%; margin-bottom: 12px"
        >
          <el-option
            v-for="a in addresses"
            :key="a.id"
            :label="`${a.receiverName} ${a.detail}`"
            :value="a.id"
          />
        </el-select>
        <div class="buy-dialog-qty">
          <span>购买数量</span>
          <el-input-number
            v-model="qty"
            :min="1"
            :precision="0"
            :max="qtyMax"
            @change="onQtyChange"
          />
          <span v-if="pickedStock != null" class="stock-hint"
            >库存 {{ pickedStock }}</span
          >
        </div>
        <p v-if="!addresses.length" class="hint">
          暂无地址，请先 <router-link to="/addresses">添加地址</router-link>
        </p>
        <template #footer>
          <el-button @click="buyVisible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="busy.buy"
            :disabled="!addressId || !available"
            @click="buyNow"
            >提交订单</el-button
          >
        </template>
      </el-dialog>

      <el-dialog v-model="priceAlertVisible" title="降价提醒" width="360px">
        <p class="hint">
          商品最低价 ¥{{ detail?.minPrice }}，降到目标价以下时通知您。
        </p>
        <el-input-number
          v-model="priceTarget"
          :min="0.01"
          :max="999999"
          :precision="2"
          style="width: 100%"
        />
        <template #footer>
          <el-button @click="priceAlertVisible = false">取消</el-button>
          <el-button
            type="primary"
            :loading="busy.PRICE_DROP"
            :disabled="!priceTarget"
            @click="confirmPriceAlert"
            >确定</el-button
          >
        </template>
      </el-dialog>
    </template>
  </div>
</template>
<script setup>
import {
  Heart,
  Scale,
  Users,
  ShoppingCart,
  Check,
  Bell,
  TrendingDown,
  Store,
} from '@lucide/vue'
import ProductGallery from '../components/ProductGallery.vue'
import ProductReviews from '../components/ProductReviews.vue'
import StorePhoto from '../components/StorePhoto.vue'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'
import ProductCard from '../components/ProductCard.vue'
import { isInCompare, toggleCompare } from '../utils/compare'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const detail = ref(null)
const stocks = ref({})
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

const productId = route.params.id
const favorite = ref(false)
const shopName = ref('')
const deals = ref([])
const busy = reactive({})
const metrics = {
  ratingScore: '口碑',
  replyScore: '回复',
  serviceScore: '服务',
}
const labels = {
  color: '颜色',
  storage: '存储容量',
  size: '尺寸',
  capacity: '容量',
  material: '材质',
  version: '版本',
  model: '型号',
}
const picked = computed(() =>
  detail.value?.skus?.find((s) => s.id === pickedSkuId.value),
)
const attributes = computed(() => {
  try {
    return JSON.parse(picked.value?.attrsJson || '{}') || {}
  } catch {
    return {}
  }
})
const money = (value) => Number(value).toFixed(2)
const available = computed(
  () => !!picked.value && (pickedStock.value === null || pickedStock.value > 0),
)
async function run(key, action) {
  if (busy[key]) return
  busy[key] = true
  try {
    await action()
  } catch (e) {
    ElMessage.error(e.message || '操作失败，请重试')
  } finally {
    busy[key] = false
  }
}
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

watch(qtyMax, () => onQtyChange(qty.value))
function onQtyChange(val) {
  qty.value = Math.min(qtyMax.value, Math.max(1, Math.round(Number(val) || 1)))
}
function assertStockOk() {
  if (!available.value) {
    ElMessage.warning('请先选择有库存的规格')
    return false
  }
  if (
    !Number.isInteger(qty.value) ||
    qty.value < 1 ||
    qty.value > qtyMax.value
  ) {
    onQtyChange(qty.value)
    ElMessage.warning('请确认购买数量')
    return false
  }
  return true
}
onMounted(() => {
  window.scrollTo(0, 0)
  load()
})
async function loadStocks(skus) {
  const map = {}
  await Promise.all(
    (skus || []).map(async (s) => {
      try {
        const st = await http.get(`/inventory/${s.id}`)
        map[s.id] =
          st?.available == null ? null : Math.max(0, Number(st.available))
      } catch {
        map[s.id] = null
      }
    }),
  )
  stocks.value = map
}

async function loadSkuStats() {
  skuStats.value = []
  try {
    skuStats.value =
      (await http.get(`/products/${productId}/sku-choice-stats`)) || []
  } catch {
    skuStats.value = []
  }
}

async function load() {
  loading.value = true
  try {
    const data = await http.get('/products/' + productId)
    if (!data) return
    detail.value = data
    const skus = data.skus || []
    loadShopHealth()
    loadAlsoLike()
    http
      .get('/promotions/group-buy/ongoing')
      .then((list) => {
        deals.value = list.filter(
          (a) => a.productId === data.id && skus.some((s) => s.id === a.skuId),
        )
      })
      .catch(() => {})
    if (localStorage.getItem('token')) {
      refreshAlerts()
      http
        .get('/users/favorites')
        .then(
          (list) =>
            (favorite.value = list.some((f) => f.productId === data.id)),
        )
        .catch(() => {})
      http.post('/users/growth/tasks/BROWSE/complete').catch(() => {})
    }
    await Promise.all([loadSkuStats(), loadStocks(skus)])
    const choices = skus.filter((s) => stocks.value[s.id] !== 0)
    const best = choices.find(
      (s) => statOf(s.id)?.hotPick && stocks.value[s.id] > 0,
    )
    pickedSkuId.value =
      (best || choices.find((s) => stocks.value[s.id] > 0) || choices[0])?.id ??
      null
  } catch (e) {
    ElMessage.error(e.message || '加载失败')
  } finally {
    loading.value = false
  }
}
function openBuy() {
  if (!localStorage.getItem('token')) return router.push('/login')
  if (!assertStockOk()) return
  return run('address', async () => {
    addresses.value = await http.get('/users/addresses')
    addressId.value =
      (addresses.value.find((a) => a.isDefault === 1) || addresses.value[0])
        ?.id ?? null
    buyVisible.value = true
  })
}
function buyNow() {
  if (!addressId.value || !assertStockOk()) return
  return run('buy', async () => {
    const body = {
      skuId: pickedSkuId.value,
      quantity: qty.value,
      addressId: addressId.value,
    }
    const order = await http.post('/trade/orders/direct', body, {
      headers: { 'X-Idempotent-Key': newIdempotentKey() },
    })
    buyVisible.value = false
    router.push('/orders/' + order.order.id)
  })
}
function pushOfflineCart(skuId, quantity) {
  const capped =
    pickedStock.value != null
      ? Math.min(quantity, Math.max(1, pickedStock.value))
      : quantity
  const raw = JSON.parse(localStorage.getItem('offline_cart') || '[]')
  const existing = raw.find((l) => l.skuId === skuId)
  if (existing)
    existing.quantity = Math.min(qtyMax.value, existing.quantity + capped)
  else raw.push({ skuId, quantity: capped })
  localStorage.setItem('offline_cart', JSON.stringify(raw))
}

function addCartPicked() {
  if (!assertStockOk()) return
  return run('cart', async () => {
    if (!localStorage.getItem('token')) {
      pushOfflineCart(pickedSkuId.value, qty.value)
      ElMessage.success('已暂存购物车，登录后自动合并')
      return
    }
    await http.post('/trade/cart', {
      skuId: pickedSkuId.value,
      quantity: qty.value,
    })
    window.dispatchEvent(new Event('mall-cart-updated'))
    ElMessage.success('已加入购物车')
  })
}
function toggleFavorite() {
  if (!localStorage.getItem('token')) return router.push('/login')
  return run('favorite', async () => {
    const path = '/users/favorites/' + productId
    if (favorite.value) await http.delete(path)
    else await http.post(path)
    favorite.value = !favorite.value
    ElMessage.success(favorite.value ? '已收藏' : '已取消收藏')
  })
}
async function refreshAlerts() {
  try {
    const mine = await http.get('/products/alerts/mine')
    const pid = Number(productId)
    alertOn.ARRIVAL = mine.some(
      (a) => a.productId === pid && a.alertType === 'ARRIVAL',
    )
    alertOn.PRICE_DROP = mine.some(
      (a) => a.productId === pid && a.alertType === 'PRICE_DROP',
    )
  } catch {
    /* ignore */
  }
}

function toggleAlert(type) {
  if (!localStorage.getItem('token')) return router.push('/login')
  return run(type, async () => {
    const path = '/products/alerts/' + productId
    if (alertOn[type]) await http.delete(path + '/' + type)
    else
      await http.post(path, {
        alertType: type,
        targetPrice: type === 'PRICE_DROP' ? priceTarget.value : null,
      })
    alertOn[type] = !alertOn[type]
    priceAlertVisible.value = false
    ElMessage.success(alertOn[type] ? '已设置提醒' : '已取消提醒')
  })
}
function openPriceAlert() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  if (alertOn.PRICE_DROP) {
    toggleAlert('PRICE_DROP')
    return
  }
  const base = Number(detail.value?.minPrice || 0)
  priceTarget.value = base > 1 ? Math.floor(base * 0.9 * 100) / 100 : base
  priceAlertVisible.value = true
}

function confirmPriceAlert() {
  if (priceTarget.value > 0) toggleAlert('PRICE_DROP')
}
async function loadAlsoLike() {
  alsoLike.value = []
  const cat = detail.value?.categoryId
  try {
    if (cat) {
      const page = await http.get('/products', {
        params: { page: 1, size: 8, categoryId: cat, sort: 'sales' },
      })
      alsoLike.value = (page.records || [])
        .filter((p) => p.id !== detail.value.id)
        .slice(0, 4)
    }
    if (!alsoLike.value.length) {
      const rec = await http.get('/home/recommend-products', {
        params: { size: 4 },
      })
      alsoLike.value = (rec || [])
        .filter((p) => p.id !== detail.value.id)
        .slice(0, 4)
    }
  } catch {
    /* ignore */
  }
}

async function loadShopHealth() {
  shopHealth.value = null
  const shopId = detail.value?.shopId
  if (!shopId) return
  try {
    shopHealth.value = await http.get(`/products/shops/${shopId}/health`)
  } catch {
    shopName.value = await http
      .get('/products/shops/' + shopId)
      .then((s) => s.name)
      .catch(() => '')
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

<style scoped src="../styles/product-detail.css"></style>
