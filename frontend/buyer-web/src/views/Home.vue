<template>
  <div class="home">
    <el-carousel v-if="banners.length" height="280px" class="banner" indicator-position="outside">
      <el-carousel-item v-for="b in banners" :key="b.id">
        <div class="banner-slide">
          <img :src="b.imageUrl" :alt="b.title" />
        </div>
      </el-carousel-item>
    </el-carousel>

    <div v-if="nav.length" class="nav-grid">
      <div v-for="n in nav" :key="n.id" class="nav-item" @click="goNav(n.linkPath)">
        <span class="nav-ico">{{ (n.title || '?').slice(0, 1) }}</span>
        <span class="nav-label">{{ n.title }}</span>
      </div>
    </div>

    <el-card class="search-card" shadow="never">
      <div class="search-row">
        <el-input
          v-model="keyword"
          placeholder="搜索商品名称、关键词"
          clearable
          size="large"
          class="search-input"
          @keyup.enter="search"
        >
          <template #prefix>
            <span class="search-prefix">🔍</span>
          </template>
        </el-input>
        <el-button type="primary" size="large" @click="search">搜索</el-button>
      </div>
      <div v-if="hotKeywords.length" class="chip-row">
        <span class="chip-label">热搜</span>
        <el-tag
          v-for="h in hotKeywords"
          :key="h.id"
          class="chip"
          effect="plain"
          round
          @click="searchKw(h.keyword)"
        >
          {{ h.keyword }}
        </el-tag>
      </div>
      <div v-if="searchHistory.length" class="chip-row">
        <span class="chip-label">最近</span>
        <el-tag
          v-for="h in searchHistory"
          :key="h.id"
          class="chip"
          type="info"
          effect="plain"
          round
          @click="searchKw(h.keyword)"
        >
          {{ h.keyword }}
        </el-tag>
      </div>
      <div v-if="fullReductionRules.length" class="chip-row promo">
        <span class="chip-label">活动</span>
        <el-tag
          v-for="r in fullReductionRules"
          :key="r.id"
          type="danger"
          effect="light"
          round
          class="chip"
        >
          {{ r.title }}
        </el-tag>
        <el-tag type="success" effect="light" round>满 99 包邮</el-tag>
      </div>
    </el-card>

    <div class="section-head">
      <h2 class="page-title">精选商品</h2>
      <p class="page-subtitle">为你推荐当前在售好物</p>
    </div>

    <el-row :gutter="20" v-loading="loading">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
        <el-card shadow="hover" class="product" @click="$router.push(`/products/${p.id}`)">
          <div class="product-cover">
            <img :src="p.coverUrl" alt="" loading="lazy" />
          </div>
          <h3 class="product-name">{{ p.name }}</h3>
          <p class="product-sub">{{ p.subtitle }}</p>
          <p class="price">¥{{ p.minPrice }}</p>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && !products.length" description="暂无商品，试试其他关键词" />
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
.home {
  padding-bottom: 24px;
}

.banner {
  border-radius: var(--hc-radius);
  overflow: hidden;
  margin-bottom: 20px;
  box-shadow: var(--hc-shadow);
}

.banner-slide {
  height: 100%;
  background: #e2e8f0;
}

.banner img {
  width: 100%;
  height: 280px;
  object-fit: cover;
  display: block;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 12px;
  margin-bottom: 20px;
}

.nav-item {
  background: var(--hc-surface);
  border-radius: var(--hc-radius);
  text-align: center;
  padding: 14px 8px;
  cursor: pointer;
  box-shadow: var(--hc-shadow);
  transition: transform 0.15s ease, box-shadow 0.15s ease;
}

.nav-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(37, 99, 235, 0.12);
}

.nav-ico {
  display: inline-flex;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #eff6ff, #ede9fe);
  color: var(--hc-primary);
  font-weight: 700;
  align-items: center;
  justify-content: center;
  margin-bottom: 6px;
}

.nav-label {
  display: block;
  font-size: 13px;
  font-weight: 500;
}

.search-card {
  margin-bottom: 28px;
  background: linear-gradient(180deg, #fff 0%, #f8fafc 100%) !important;
}

.search-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.search-input {
  flex: 1;
  min-width: 200px;
}

.search-prefix {
  opacity: 0.5;
}

.chip-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 14px;
}

.chip-label {
  font-size: 12px;
  color: var(--hc-muted);
  min-width: 36px;
}

.chip {
  cursor: pointer;
}

.section-head {
  margin-bottom: 8px;
}

.product {
  cursor: pointer;
  margin-bottom: 20px;
  transition: transform 0.15s ease;
}

.product:hover {
  transform: translateY(-4px);
}

.product-cover {
  border-radius: 10px;
  overflow: hidden;
  margin-bottom: 12px;
  background: #f1f5f9;
}

.product img {
  width: 100%;
  height: 180px;
  object-fit: cover;
  display: block;
}

.product-name {
  margin: 0 0 6px;
  font-size: 15px;
  font-weight: 600;
  line-height: 1.35;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.product-sub {
  margin: 0 0 8px;
  font-size: 12px;
  color: var(--hc-muted);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.price {
  margin: 0;
  color: var(--hc-accent);
  font-weight: 700;
  font-size: 18px;
}
</style>