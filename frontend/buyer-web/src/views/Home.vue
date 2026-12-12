<template>
  <div class="home">
    <section class="home-hero">
      <div class="home-hero__text">
        <p class="home-hero__eyebrow">B2B2C · 微服务云商城</p>
        <h1 class="home-hero__title">发现值得买的好物</h1>
        <p class="home-hero__desc">正品保障 · 满减包邮 · 限时秒杀</p>
      </div>
      <div class="home-hero__actions">
        <el-button type="primary" size="large" round @click="$router.push('/seckill')">去秒杀</el-button>
        <el-button size="large" round @click="$router.push('/coupons')">领券中心</el-button>
      </div>
    </section>

    <el-card v-if="seckillOngoing.length" class="seckill-strip" shadow="never">
      <div class="seckill-head">
        <span class="seckill-title">限时秒杀</span>
        <el-button link type="danger" @click="$router.push('/seckill')">更多秒杀 →</el-button>
      </div>
      <div class="seckill-row">
      <div
        v-for="s in seckillOngoing.slice(0, 4)"
        :key="s.id"
        class="seckill-item"
        @click="$router.push('/seckill')"
      >
        <div class="seckill-thumb">{{ (s.title || '秒').slice(0, 1) }}</div>
        <p>{{ s.title }}</p>
        <span class="price">¥{{ s.seckillPrice }}</span>
      </div>
      </div>
    </el-card>

    <el-carousel v-if="banners.length" height="280px" class="banner" indicator-position="outside">
      <el-carousel-item v-for="b in banners" :key="b.id">
        <div class="banner-slide" data-a11y-skip>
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

    <div v-if="preferenceAreas.length" class="section-head">
      <h2 class="page-title">优选专区</h2>
      <p class="page-subtitle">精选场景好物，对标 mall 优选专区</p>
    </div>
    <div v-for="area in preferenceAreas" :key="area.id" class="pref-block">
      <div class="pref-block__head">
        <img v-if="area.imageUrl" :src="area.imageUrl" class="pref-block__pic" alt="" />
        <div>
          <h3>{{ area.name }}</h3>
          <p v-if="area.subtitle" class="page-subtitle">{{ area.subtitle }}</p>
        </div>
        <el-button link type="primary" @click="$router.push('/categories')">更多 →</el-button>
      </div>
      <el-row :gutter="16" class="mini-grid">
        <el-col v-for="p in area.products || []" :key="p.id" :xs="12" :sm="8" :md="6">
          <ProductCard :product="p" />
        </el-col>
      </el-row>
    </div>

    <div v-if="recommendBrands.length" class="section-head">
      <h2 class="page-title">推荐品牌</h2>
      <p class="page-subtitle">逛品牌馆，发现同款好价</p>
    </div>
    <div v-if="recommendBrands.length" class="brand-strip">
      <div
        v-for="b in recommendBrands"
        :key="b.id"
        class="brand-chip"
        @click="$router.push(`/brands/${b.id}`)"
      >
        <img :src="b.logoUrl || 'https://placehold.co/48?text=B'" alt="" />
        <span>{{ b.name }}</span>
      </div>
    </div>

    <div v-if="subjects.length" class="section-head">
      <h2 class="page-title">精选专题</h2>
    </div>
    <el-row v-if="subjects.length" :gutter="16" class="subject-row">
      <el-col v-for="s in subjects" :key="s.id" :xs="24" :sm="12">
        <div class="subject-card" data-a11y-skip @click="$router.push(`/subjects/${s.id}`)">
          <img :src="s.coverUrl" :alt="s.title" />
          <div class="subject-card__text" data-a11y-skip>
            <el-tag size="small" round>{{ s.categoryLabel }}</el-tag>
            <h3>{{ s.title }}</h3>
            <p>{{ s.subtitle }}</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-card v-if="birthdayUpcoming.length" class="bday-strip" shadow="never">
      <div class="bday-strip__head">
        <div>
          <strong>生日提醒</strong>
          <p>{{ birthdayUpcoming[0].isToday ? '今天' : `${birthdayUpcoming[0].daysUntil} 天后` }}是
            {{ birthdayUpcoming[0].relationLabel }}「{{ birthdayUpcoming[0].personName }}」的生日</p>
        </div>
        <el-button type="warning" round @click="$router.push('/birthday-calendar')">去选礼物</el-button>
      </div>
      <div class="bday-strip__tags">
        <el-tag
          v-for="u in birthdayUpcoming.slice(0, 3)"
          :key="u.id"
          size="small"
          effect="plain"
          round
          @click="$router.push('/birthday-calendar')"
        >
          {{ u.personName }} · {{ u.isToday ? '今天' : `${u.daysUntil}天后` }}
        </el-tag>
      </div>
    </el-card>

    <div v-if="hesitationItems.length" class="section-head">
      <h2 class="page-title">犹豫清单</h2>
      <p class="page-subtitle">反复浏览还未下单的好物，帮你做决定</p>
      <el-button link type="primary" @click="$router.push('/footprints')">查看足迹 →</el-button>
    </div>
    <el-row v-if="hesitationItems.length" :gutter="16" class="mini-grid">
      <el-col v-for="p in hesitationItems" :key="'hz' + p.id" :xs="12" :sm="8" :md="6">
        <div class="hesitation-card" @click="$router.push(`/products/${p.id}`)">
          <ProductCard
            :cover-url="p.coverUrl"
            :name="p.name"
            :subtitle="p.decisionHint || p.subtitle"
            :price="p.minPrice"
            :sales="p.salesCount"
          />
          <div class="hesitation-actions" @click.stop>
            <el-tag size="small" type="warning" effect="light" round>看过 {{ p.viewCount }} 次</el-tag>
            <el-button size="small" round @click="$router.push('/compare')">去对比</el-button>
            <el-button size="small" type="primary" round @click="$router.push(`/products/${p.id}`)">继续看</el-button>
          </div>
        </div>
      </el-col>
    </el-row>

    <div v-if="forYouItems.length" class="section-head">
      <h2 class="page-title">猜你喜欢</h2>
      <p class="page-subtitle">{{ forYouExplanation || '基于浏览与购买兴趣的关联推荐' }}</p>
    </div>
    <div v-if="forYouTags.length || forYouRelatedTags.length" class="why-bar home-why">
      <span class="why-label">为什么推荐我</span>
      <el-tag v-for="t in forYouTags" :key="'pt'+t" size="small" effect="plain" round>兴趣：{{ t }}</el-tag>
      <el-tag v-for="t in forYouRelatedTags" :key="'rt'+t" size="small" type="warning" effect="light" round>关联：{{ t }}</el-tag>
    </div>
    <el-row v-if="forYouItems.length" :gutter="16" class="mini-grid">
      <el-col v-for="p in forYouItems" :key="'fy' + p.productId" :xs="12" :sm="8" :md="6">
        <div class="for-you-card">
          <ProductCard
            :cover-url="p.coverUrl"
            :name="p.name"
            :subtitle="p.reason || p.subtitle"
            :price="p.minPrice"
            :sales="p.salesCount"
            @click="$router.push(`/products/${p.productId}`)"
          />
          <el-popover placement="top" :width="220" trigger="hover">
            <template #reference>
              <el-tag class="why-chip" size="small" effect="plain" round>{{ channelLabel(p.channel) }}</el-tag>
            </template>
            <p class="why-pop">{{ p.reason || '基于你的兴趣与关联扩展推荐' }}</p>
            <p class="why-pop muted">匹配分 {{ Number(p.score || 0).toFixed(1) }}</p>
          </el-popover>
        </div>
      </el-col>
    </el-row>

    <div v-if="footprintProducts.length" class="section-head">
      <h2 class="page-title">最近浏览</h2>
      <el-button link type="primary" @click="$router.push('/footprints')">全部足迹 →</el-button>
    </div>
    <el-row v-if="footprintProducts.length" :gutter="16" class="mini-grid">
      <el-col v-for="p in footprintProducts" :key="'f' + p.id" :xs="12" :sm="8" :md="6">
        <ProductCard
          :cover-url="p.coverUrl"
          :name="p.name"
          :subtitle="p.subtitle"
          :price="p.minPrice"
          :sales="p.salesCount"
          @click="$router.push(`/products/${p.id}`)"
        />
      </el-col>
    </el-row>

    <div v-if="hotProducts.length" class="section-head">
      <h2 class="page-title">人气推荐</h2>
    </div>
    <el-row v-if="hotProducts.length" :gutter="16" class="mini-grid">
      <el-col v-for="p in hotProducts" :key="'h' + p.id" :xs="12" :sm="8" :md="6">
        <ProductCard
          :cover-url="p.coverUrl"
          :name="p.name"
          :subtitle="p.subtitle"
          :price="p.minPrice"
          :sales="p.salesCount"
          @click="$router.push(`/products/${p.id}`)"
        />
      </el-col>
    </el-row>

    <div v-if="newProducts.length" class="section-head">
      <h2 class="page-title">新品上市</h2>
    </div>
    <el-row v-if="newProducts.length" :gutter="16" class="mini-grid">
      <el-col v-for="p in newProducts" :key="'n' + p.id" :xs="12" :sm="8" :md="6">
        <ProductCard
          :cover-url="p.coverUrl"
          :name="p.name"
          :subtitle="p.subtitle"
          :price="p.minPrice"
          :sales="p.salesCount"
          @click="$router.push(`/products/${p.id}`)"
        />
      </el-col>
    </el-row>

    <div class="section-head">
      <h2 class="page-title">精选商品</h2>
      <p class="page-subtitle">编辑精选 · 为你推荐当前在售好物</p>
    </div>

    <el-row :gutter="20" v-loading="loading">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
        <ProductCard
          :cover-url="p.coverUrl"
          :name="p.name"
          :subtitle="p.subtitle"
          :price="p.minPrice"
          :sales="p.salesCount"
          @click="$router.push(`/products/${p.id}`)"
        />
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
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const loading = ref(false)
const products = ref([])
const banners = ref([])
const nav = ref([])
const hotKeywords = ref([])
const keyword = ref('')
const searchHistory = ref([])
const fullReductionRules = ref([])
const recommendBrands = ref([])
const hotProducts = ref([])
const newProducts = ref([])
const subjects = ref([])
const seckillOngoing = ref([])
const footprintProducts = ref([])
const preferenceAreas = ref([])
const forYouItems = ref([])
const forYouExplanation = ref('')
const forYouTags = ref([])
const forYouRelatedTags = ref([])
const hesitationItems = ref([])
const birthdayUpcoming = ref([])

onMounted(async () => {
  await Promise.all([
    loadHomeContent(),
    loadProducts(),
    loadNav(),
    loadHot(),
    loadPromos(),
    loadSeckill(),
    loadPreferenceAreas(),
    loadForYou()
  ])
  if (localStorage.getItem('token')) {
    loadSearchHistory()
    loadFootprints()
    loadHesitation()
    loadBirthdayUpcoming()
  }
})

async function loadBirthdayUpcoming() {
  try {
    birthdayUpcoming.value = await http.get('/users/birthday-calendar/upcoming', {
      params: { withinDays: 14 }
    }) || []
  } catch {
    birthdayUpcoming.value = []
  }
}

function channelLabel(ch) {
  return ({ SAME: '同类兴趣', RELATED: '关联配套', COOCCUR: '常一起买', HOT: '热销' })[ch] || (ch || '推荐')
}

async function loadForYou() {
  try {
    const res = await http.get('/search/recommend/for-you', { params: { limit: 8 } })
    forYouItems.value = res?.items || []
    forYouExplanation.value = res?.explanation || ''
    forYouTags.value = res?.profileTags || []
    forYouRelatedTags.value = res?.relatedTags || []
  } catch {
    forYouItems.value = []
    forYouExplanation.value = ''
    forYouTags.value = []
    forYouRelatedTags.value = []
  }
}

async function loadHesitation() {
  try {
    hesitationItems.value = await http.get('/products/footprints/hesitation', { params: { limit: 4 } }) || []
  } catch {
    hesitationItems.value = []
  }
}

async function loadPreferenceAreas() {
  try {
    preferenceAreas.value = await http.get('/home/preference-areas') || []
  } catch {
    preferenceAreas.value = []
  }
}

async function loadHomeContent() {
  try {
    const content = await http.get('/home/content')
    if (content?.banners?.length) banners.value = content.banners
    recommendBrands.value = content?.recommendBrands || []
    hotProducts.value = content?.hotProducts || []
    newProducts.value = content?.newProducts || []
    subjects.value = content?.subjects || []
    if (content?.recommendProducts?.length && !products.value.length) {
      products.value = content.recommendProducts
    }
  } catch {
    await loadBanners()
  }
}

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

async function loadFootprints() {
  try {
    const list = await http.get('/products/footprints')
    footprintProducts.value = (list || []).slice(0, 4)
  } catch {
    footprintProducts.value = []
  }
}

async function loadSeckill() {
  try {
    seckillOngoing.value = await http.get('/promotions/seckill/ongoing')
  } catch {
    seckillOngoing.value = []
  }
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
    const ep = keyword.value ? '/search/products' : '/products'
    const page = await http.get(ep, {
      params: { page: 1, size: 12, keyword: keyword.value || undefined, sort: keyword.value ? 0 : undefined }
    })
    products.value = (page.records || []).map(mapSearchRow)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function search() {
  const q = (keyword.value || '').trim()
  if (!q) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push({ path: '/search', query: { q } })
}

function searchKw(kw) {
  const q = (kw || '').trim()
  if (!q) return
  router.push({ path: '/search', query: { q } })
}

function goNav(path) {
  if (!path || path === '/') router.push('/')
  else router.push(path)
}

function mapSearchRow(row) {
  if (row.productId != null) {
    return {
      id: row.productId,
      name: row.name,
      subtitle: row.subtitle,
      coverUrl: row.coverUrl,
      minPrice: row.minPrice,
      salesCount: row.salesCount
    }
  }
  return row
}
</script>

<style scoped>
.home {
  padding-bottom: 24px;
}

.seckill-strip {
  margin-bottom: 20px;
}
.seckill-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.seckill-title {
  font-weight: 700;
  color: #dc2626;
}
.seckill-row {
  display: flex;
  gap: 12px;
  overflow-x: auto;
}
.seckill-item {
  flex: 0 0 140px;
  text-align: center;
  cursor: pointer;
}
.seckill-thumb {
  width: 72px;
  height: 72px;
  margin: 0 auto 6px;
  border-radius: 12px;
  background: linear-gradient(135deg, #fef2f2, #fee2e2);
  color: #dc2626;
  font-weight: 800;
  font-size: 24px;
  display: grid;
  place-items: center;
}
.seckill-item p {
  margin: 0;
  font-size: 13px;
  line-height: 1.3;
}
.seckill-item .price {
  color: #dc2626;
  font-weight: 700;
  font-size: 14px;
}

.brand-strip {
  display: flex;
  gap: 12px;
  overflow-x: auto;
  padding-bottom: 8px;
  margin-bottom: 20px;
}

.brand-chip {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 14px;
  border-radius: 999px;
  background: var(--hc-surface, #fff);
  border: 1px solid var(--hc-border, #e2e8f0);
  cursor: pointer;
}

.brand-chip img {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  object-fit: cover;
}

.subject-card {
  position: relative;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 16px;
  cursor: pointer;
  min-height: 140px;
}

.subject-card img {
  width: 100%;
  height: 140px;
  object-fit: cover;
}

.subject-card__text {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  padding: 12px 16px;
  color: #fff;
  background: linear-gradient(180deg, transparent, rgba(15, 23, 42, 0.85));
}

.subject-card__text h3 {
  margin: 6px 0 4px;
  font-size: 1.1rem;
}

.subject-card__text p {
  margin: 0;
  font-size: 0.85rem;
  opacity: 0.9;
}

.pref-block {
  margin-bottom: 24px;
  padding: 16px;
  border-radius: 12px;
  background: var(--hc-card, #fff);
  border: 1px solid var(--hc-border, #e5e7eb);
}
.pref-block__head {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.pref-block__pic {
  width: 56px;
  height: 56px;
  object-fit: cover;
  border-radius: 8px;
}
.section-head {
  margin-top: 8px;
  margin-bottom: 8px;
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
}

.mini-grid {
  margin-bottom: 8px;
}
.bday-strip {
  margin-bottom: 16px;
}
.bday-strip__head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}
.bday-strip__head p {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--hc-muted);
}
.bday-strip__tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 10px;
}
.bday-strip__tags .el-tag {
  cursor: pointer;
}
.home-why {
  margin: 0 0 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  align-items: center;
}
.why-label {
  font-size: 12px;
  color: var(--hc-muted);
}
.hesitation-card {
  margin-bottom: 8px;
}
.hesitation-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
  align-items: center;
}
.for-you-card {
  position: relative;
}
.why-chip {
  margin-top: 6px;
  cursor: help;
}
.why-pop {
  margin: 0 0 4px;
  font-size: 13px;
  line-height: 1.4;
}
.why-pop.muted {
  color: var(--hc-muted);
  font-size: 12px;
}

.home-hero {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  flex-wrap: wrap;
  margin-bottom: 24px;
  padding: 28px 32px;
  border-radius: var(--hc-radius);
  background: var(--hc-gradient-brand);
  color: #fff;
  box-shadow: 0 12px 40px rgba(37, 99, 235, 0.25);
}

.home-hero__eyebrow {
  margin: 0 0 8px;
  font-size: 13px;
  opacity: 0.9;
  letter-spacing: 0.04em;
}

.home-hero__title {
  margin: 0 0 8px;
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.03em;
}

.home-hero__desc {
  margin: 0;
  opacity: 0.92;
  font-size: 14px;
}

.home-hero__actions {
  display: flex;
  gap: 12px;
  flex-shrink: 0;
}

.home-hero__actions .el-button--default {
  background: rgba(255, 255, 255, 0.95);
  border: none;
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
</style>