<template>
  <el-card v-loading="loading" class="detail">
    <img v-if="detail" :src="detail.coverUrl" class="cover" alt="" />
    <h2 v-if="detail">{{ detail.name }}</h2>
    <p v-if="detail">{{ detail.subtitle }}</p>
    <el-button v-if="detail" @click="toggleFavorite">收藏商品</el-button>
    <el-table :data="detail?.skus || []" style="margin-top: 16px">
      <el-table-column prop="skuName" label="规格" />
      <el-table-column prop="price" label="价格" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="addCart(row.id)">加入购物车</el-button>
        </template>
      </el-table-column>
    </el-table>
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
import http from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)
const reviews = ref([])
const review = reactive({ rating: 5, content: '' })

onMounted(load)

async function load() {
  loading.value = true
  try {
    detail.value = await http.get(`/products/${route.params.id}`)
    reviews.value = await http.get(`/products/${route.params.id}/reviews`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function addCart(skuId) {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await http.post('/trade/cart', { skuId, quantity: 1 })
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
</style>