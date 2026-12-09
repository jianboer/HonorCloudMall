<template>
  <el-card v-loading="loading" class="detail">
    <img v-if="detail" :src="detail.coverUrl" class="cover" alt="" />
    <h2 v-if="detail">{{ detail.name }}</h2>
    <p v-if="detail">{{ detail.subtitle }} · 销量 {{ detail.salesCount ?? 0 }}</p>
    <el-button v-if="detail" @click="toggleFavorite">收藏商品</el-button>
    <h3 style="margin-top:16px">选择规格</h3>
    <div v-if="detail?.skus?.length" class="sku-pick">
      <span class="label">规格</span>
      <el-radio-group v-model="pickedSkuId">
        <el-radio-button v-for="s in detail.skus" :key="s.id" :value="s.id">
          {{ s.skuName }} ¥{{ s.price }}
          <span v-if="stocks[s.id] != null" class="stock">库存 {{ stocks[s.id] }}</span>
        </el-radio-button>
      </el-radio-group>
      <el-input-number v-model="qty" :min="1" :max="99" style="margin-left:16px" />
      <el-button type="primary" style="margin-left:12px" @click="addCartPicked">加入购物车</el-button>
      <el-button type="warning" style="margin-left:8px" @click="openBuy">立即购买</el-button>
    </div>
    <el-divider />
    <h3>商品评价 <small class="hint">（须已购买）</small></h3>
    <el-form v-if="detail" :model="review" inline @submit.prevent>
      <el-rate v-model="review.rating" />
      <el-input v-model="review.content" placeholder="写下评价" style="width:220px" />
      <el-input v-model="review.imageUrls" placeholder="晒图 URL，逗号分隔" style="width:240px" />
      <el-button type="primary" @click="submitReview">提交</el-button>
    </el-form>
    <el-timeline style="margin-top:12px">
      <el-timeline-item v-for="r in reviews" :key="r.id">
        <div><b>{{ r.username }}</b> · {{ r.rating }}星 · {{ r.createdAt }}</div>
        <div>{{ r.content }}</div>
        <div v-if="r.imageUrls" class="pics">
          <img v-for="(url, i) in splitUrls(r.imageUrls)" :key="i" :src="url.trim()" alt="" />
        </div>
        <div v-if="r.merchantReply" class="reply">商家回复：{{ r.merchantReply }}</div>
      </el-timeline-item>
    </el-timeline>
    <el-dialog v-model="buyVisible" title="确认购买" width="440px">
      <el-select v-model="addressId" placeholder="收货地址" style="width:100%">
        <el-option v-for="a in addresses" :key="a.id" :label="`${a.receiverName} ${a.detail}`" :value="a.id" />
      </el-select>
      <p v-if="!addresses.length" class="hint">暂无地址，请先 <router-link to="/addresses">添加地址</router-link></p>
      <template #footer>
        <el-button @click="buyVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!addressId" @click="buyNow">提交订单</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)
const reviews = ref([])
const stocks = ref({})
const review = reactive({ rating: 5, content: '', imageUrls: '' })
const pickedSkuId = ref(null)
const qty = ref(1)
const buyVisible = ref(false)
const addresses = ref([])
const addressId = ref(null)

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

async function load() {
  loading.value = true
  try {
    detail.value = await http.get(`/products/${route.params.id}`)
    pickedSkuId.value = detail.value.skus?.[0]?.id ?? null
    reviews.value = await http.get(`/products/${route.params.id}/reviews`)
    await loadStocks(detail.value.skus)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function openBuy() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  if (!pickedSkuId.value) { ElMessage.warning('请选择规格'); return }
  addresses.value = await http.get('/users/addresses')
  const def = addresses.value.find((a) => a.isDefault === 1)
  addressId.value = def?.id ?? addresses.value[0]?.id ?? null
  buyVisible.value = true
}

async function buyNow() {
  const body = { skuId: pickedSkuId.value, quantity: qty.value, addressId: addressId.value }
  const order = await http.post('/trade/orders/direct', body, { headers: { 'X-Idempotent-Key': newIdempotentKey() } })
  buyVisible.value = false
  router.push(`/orders/${order.order.id}`)
}

function pushOfflineCart(skuId, quantity) {
  const raw = JSON.parse(localStorage.getItem('offline_cart') || '[]')
  const existing = raw.find((l) => l.skuId === skuId)
  if (existing) existing.quantity = Math.min(99, existing.quantity + quantity)
  else raw.push({ skuId, quantity })
  localStorage.setItem('offline_cart', JSON.stringify(raw))
}

async function addCartPicked() {
  if (!pickedSkuId.value) { ElMessage.warning('请选择规格'); return }
  if (!localStorage.getItem('token')) {
    pushOfflineCart(pickedSkuId.value, qty.value)
    ElMessage.success('已暂存购物车，登录后自动合并')
    return
  }
  await http.post('/trade/cart', { skuId: pickedSkuId.value, quantity: qty.value })
  ElMessage.success('已加入购物车')
}

async function toggleFavorite() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await http.post(`/users/favorites/${detail.value.id}`)
  ElMessage.success('已收藏')
}

async function submitReview() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await http.post(`/products/${route.params.id}/reviews`, review)
  ElMessage.success('评价已提交')
  reviews.value = await http.get(`/products/${route.params.id}/reviews`)
  review.content = ''
  review.imageUrls = ''
}
</script>

<style scoped>
.detail { max-width: 900px; margin: 0 auto; }
.cover { width: 100%; max-height: 320px; object-fit: cover; border-radius: 12px; }
.sku-pick { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 8px; }
.label { font-weight: 600; margin-right: 8px; }
.stock { font-size: 12px; color: #67c23a; margin-left: 4px; }
.pics { display: flex; gap: 8px; margin-top: 6px; flex-wrap: wrap; }
.pics img { width: 72px; height: 72px; object-fit: cover; border-radius: 6px; }
.reply { color: #909399; font-size: 13px; margin-top: 4px; }
.hint { color: #909399; font-size: 13px; }
</style>