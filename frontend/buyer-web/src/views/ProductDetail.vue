<template>
  <el-card v-loading="loading" class="detail">
    <img v-if="detail" :src="detail.coverUrl" class="cover" alt="" />
    <h2 v-if="detail">{{ detail.name }}</h2>
    <p v-if="detail">{{ detail.subtitle }}</p>
    <el-button v-if="detail" @click="toggleFavorite">收藏商品</el-button>
    <h3 style="margin-top:16px">选择规格</h3>
    <div v-if="detail?.skus?.length" class="sku-pick">
      <span class="label">规格</span>
      <el-radio-group v-model="pickedSkuId">
        <el-radio-button v-for="s in detail.skus" :key="s.id" :value="s.id">
          {{ s.skuName }} ¥{{ s.price }}
        </el-radio-button>
      </el-radio-group>
      <el-input-number v-model="qty" :min="1" :max="99" style="margin-left:16px" />
      <el-button type="primary" style="margin-left:12px" @click="addCartPicked">加入购物车</el-button>
      <el-button type="warning" style="margin-left:8px" @click="buyNow">立即购买</el-button>
    </div>
    <el-divider />
    <h3>商品评价</h3>
    <el-form v-if="detail" :model="review" inline @submit.prevent>
      <el-rate v-model="review.rating" />
      <el-input v-model="review.content" placeholder="写下评价" style="width:280px" />
      <el-button type="primary" @click="submitReview">提交</el-button>
    </el-form>
    <el-timeline style="margin-top:12px">
      <el-timeline-item v-for="r in reviews" :key="r.id">
        {{ r.username }} · {{ r.rating }}星 — {{ r.content }}
      </el-timeline-item>
    </el-timeline>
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
const review = reactive({ rating: 5, content: '' })
const pickedSkuId = ref(null)
const qty = ref(1)

onMounted(load)

async function load() {
  loading.value = true
  try {
    detail.value = await http.get(`/products/${route.params.id}`)
    pickedSkuId.value = detail.value.skus?.[0]?.id ?? null
    reviews.value = await http.get(`/products/${route.params.id}/reviews`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function buyNow() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  if (!pickedSkuId.value) { ElMessage.warning('请选择规格'); return }
  const body = { skuId: pickedSkuId.value, quantity: qty.value }
  const order = await http.post('/trade/orders/direct', body, { headers: { 'X-Idempotent-Key': newIdempotentKey() } })
  router.push(`/orders/${order.order.id}`)
}

async function addCartPicked() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  if (!pickedSkuId.value) { ElMessage.warning('请选择规格'); return }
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
}
</script>

<style scoped>
.detail { max-width: 900px; margin: 0 auto; }
.cover { width: 100%; max-height: 320px; object-fit: cover; border-radius: 12px; }
.sku-pick { display: flex; flex-wrap: wrap; align-items: center; gap: 8px; margin-top: 8px; }
.label { font-weight: 600; margin-right: 8px; }
</style>