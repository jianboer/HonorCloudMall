<template>
  <div>
    <el-carousel v-if="banners.length" height="220px" class="banner">
      <el-carousel-item v-for="b in banners" :key="b.id">
        <img :src="b.imageUrl" :alt="b.title" />
      </el-carousel-item>
    </el-carousel>
    <div v-if="nav.length" class="nav-grid">
      <div v-for="n in nav" :key="n.id" class="nav-item" @click="goNav(n.linkPath)">
        <span>{{ n.title }}</span>
      </div>
    </div>
    <div class="hot" v-if="hotKeywords.length">
      热搜：
      <el-tag v-for="h in hotKeywords" :key="h.id" class="hot-tag" @click="searchKw(h.keyword)">{{ h.keyword }}</el-tag>
    </div>
    <div v-if="searchHistory.length" class="history">
      最近搜索：
      <el-tag v-for="h in searchHistory" :key="h.id" class="hot-tag" @click="searchKw(h.keyword)">{{ h.keyword }}</el-tag>
    </div>
    <div v-if="fullReductionRules.length" class="promo">
      满减：
      <el-tag v-for="r in fullReductionRules" :key="r.id" type="danger" class="hot-tag">{{ r.title }}</el-tag>
      <el-tag type="success">满99包邮</el-tag>
    </div>
    <el-input v-model="keyword" placeholder="搜索商品" clearable style="max-width:360px;margin:16px 0" @keyup.enter="search" />
    <el-button type="primary" @click="search">搜索</el-button>
    <el-row :gutter="16" v-loading="loading" style="margin-top:16px">
      <el-col v-for="p in products" :key="p.id" :span="6">
        <el-card shadow="hover" class="product" @click="$router.push(`/products/${p.id}`)">
          <img :src="p.coverUrl" alt="" />
          <h3>{{ p.name }}</h3>
          <p>{{ p.subtitle }}</p>
          <p class="price">¥{{ p.minPrice }}</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const products = ref([])
const banners = ref([])
const nav = ref([])
const hotKeywords = ref([])
const keyword = ref('')
const searchHistory = ref([])
const fullReductionRules = ref([])

onMounted(async () => {
  await Promise.all([loadProducts(), loadBanners(), loadNav(), loadHot(), loadPromos()])
  if (localStorage.getItem('token')) loadSearchHistory()
})

async function loadSearchHistory() {
  try {
    searchHistory.value = await http.get('/products/search/history')
  } catch { /* ignore */ }
}

async function loadPromos() {
  try {
    fullReductionRules.value = await http.get('/promotions/full-reduction/rules')
  } catch { /* ignore */ }
}

async function loadBanners() {
  try {
    banners.value = await http.get('/products/banners')
  } catch { /* ignore */ }
}

async function loadNav() {
  try {
    nav.value = await http.get('/home/nav')
  } catch { /* ignore */ }
}

async function loadHot() {
  try {
    hotKeywords.value = await http.get('/home/hot-keywords')
  } catch { /* ignore */ }
}

async function loadProducts() {
  loading.value = true
  try {
    const page = await http.get('/products', { params: { page: 1, size: 12, keyword: keyword.value || undefined } })
    products.value = page.records || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function search() {
  await loadProducts()
  if (localStorage.getItem('token')) loadSearchHistory()
}

function searchKw(kw) {
  keyword.value = kw
  search()
}

function goNav(path) {
  if (!path || path === '/') router.push('/')
  else router.push(path)
}
</script>

<style scoped>
.banner img { width: 100%; height: 220px; object-fit: cover; border-radius: 12px; }
.nav-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8px; margin: 16px 0; }
.nav-item {
  background: #fff; border-radius: 10px; text-align: center; padding: 12px; cursor: pointer;
  box-shadow: 0 1px 4px rgba(0,0,0,.06);
}
.hot, .history, .promo { margin: 8px 0; }
.hot-tag { margin-right: 8px; cursor: pointer; }
.product { cursor: pointer; margin-bottom: 16px; }
.product img { width: 100%; height: 160px; object-fit: cover; border-radius: 8px; }
.price { color: #f56c6c; font-weight: 600; }
</style>