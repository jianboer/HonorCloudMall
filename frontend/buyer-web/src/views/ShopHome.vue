<template>
  <div v-loading="loading">
    <template v-if="shop">
      <section class="shop-hero">
        <img :src="shop.logoUrl || 'https://placehold.co/96'" class="logo" alt="" />
        <div class="info">
          <h1>{{ shop.name }}</h1>
          <p>{{ shop.intro || '欢迎光临本店' }}</p>
        </div>
        <el-button v-if="loggedIn" :type="followed ? 'info' : 'primary'" round @click="toggleFollow">
          {{ followed ? '已关注' : '+ 关注店铺' }}
        </el-button>
      </section>

      <el-carousel v-if="banners.length" height="220px" class="banner">
        <el-carousel-item v-for="b in banners" :key="b.id">
          <img :src="b.imageUrl" :alt="b.title" class="banner-img" />
        </el-carousel-item>
      </el-carousel>

      <el-card shadow="never" class="search-in-shop">
        <el-input v-model="keyword" placeholder="搜本店商品" clearable @keyup.enter="searchInShop">
          <template #append>
            <el-button type="primary" @click="searchInShop">搜索</el-button>
          </template>
        </el-input>
        <div v-if="hotKeywords.length" class="chips">
          <el-tag
            v-for="h in hotKeywords"
            :key="h.id"
            round
            effect="plain"
            class="chip"
            @click="searchKw(h.keyword)"
          >
            {{ h.keyword }}
          </el-tag>
        </div>
      </el-card>

      <div class="section-head">
        <h2>店铺热卖</h2>
        <el-button link type="primary" @click="viewAll">查看全部商品</el-button>
      </div>
      <el-row :gutter="16">
        <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :lg="6">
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
      <el-empty v-if="!loading && !products.length" description="店铺暂无商品" />
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const shop = ref(null)
const banners = ref([])
const hotKeywords = ref([])
const products = ref([])
const keyword = ref('')
const loggedIn = ref(!!localStorage.getItem('token'))
const followed = ref(false)

onMounted(load)

async function load() {
  const id = route.params.id
  loading.value = true
  try {
    shop.value = await http.get(`/products/shops/${id}`)
    const [bs, hk, page] = await Promise.all([
      http.get('/products/banners', { params: { shopId: id } }).catch(() => []),
      http.get('/home/hot-keywords', { params: { shopId: id } }).catch(() => []),
      http.get(`/products/shops/${id}/products`, { params: { page: 1, size: 12 } })
    ])
    banners.value = bs || []
    hotKeywords.value = hk || []
    products.value = page.records || []
    if (loggedIn.value) await loadFollowed()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function loadFollowed() {
  try {
    const list = await http.get('/shops/followed')
    followed.value = (list || []).some((s) => s.id === Number(route.params.id))
  } catch { /* ignore */ }
}

async function toggleFollow() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  const id = route.params.id
  try {
    if (followed.value) {
      await http.delete(`/shops/${id}/follow`)
      followed.value = false
      ElMessage.success('已取消关注')
    } else {
      await http.post(`/shops/${id}/follow`)
      followed.value = true
      ElMessage.success('已关注店铺')
    }
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function searchInShop() {
  router.push({ path: '/search', query: { shopId: route.params.id, q: keyword.value || undefined } })
}

function searchKw(kw) {
  keyword.value = kw
  searchInShop()
}

function viewAll() {
  router.push({ path: '/categories', query: { shopId: route.params.id } })
}
</script>

<style scoped>
.shop-hero {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
  padding: 24px;
  margin-bottom: 20px;
  border-radius: var(--hc-radius);
  background: linear-gradient(135deg, #f8fafc, #eff6ff);
  border: 1px solid #e2e8f0;
}
.logo {
  width: 88px;
  height: 88px;
  border-radius: 12px;
  object-fit: cover;
}
.info {
  flex: 1;
  min-width: 160px;
}
.info h1 {
  margin: 0 0 6px;
  font-size: 22px;
}
.info p {
  margin: 0;
  color: var(--hc-muted);
  font-size: 14px;
}
.banner {
  margin-bottom: 16px;
  border-radius: var(--hc-radius);
  overflow: hidden;
}
.banner-img {
  width: 100%;
  height: 220px;
  object-fit: cover;
}
.search-in-shop {
  margin-bottom: 20px;
}
.chips {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.chip {
  cursor: pointer;
}
.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}
.section-head h2 {
  margin: 0;
  font-size: 18px;
}
</style>