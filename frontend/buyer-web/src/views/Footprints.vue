<template>
  <div v-loading="loading">
    <PageHeader title="浏览足迹" subtitle="按时间记录您看过的好物" />

    <div v-if="hesitation.length" class="hz-block">
      <div class="hz-head">
        <h3>犹豫清单 · 决策卡片</h3>
        <p>近 14 天重复浏览 ≥2 次的商品</p>
      </div>
      <el-row :gutter="16">
        <el-col v-for="p in hesitation" :key="'hz' + p.id" :xs="24" :sm="12" :md="8">
          <el-card shadow="never" class="hz-card">
            <div class="hz-row" @click="router.push(`/products/${p.id}`)">
              <StorePhoto class="" :url="p.coverUrl" :name="p.name" />
              <div>
                <strong>{{ p.name }}</strong>
                <p>{{ p.decisionHint }}</p>
                <div class="hz-meta">
                  <span class="price">¥{{ p.minPrice }}</span>
                  <el-tag size="small" type="warning" effect="light" round>看过 {{ p.viewCount }} 次</el-tag>
                </div>
              </div>
            </div>
            <div class="hz-actions">
              <el-button size="small" @click="router.push('/compare')">加入对比</el-button>
              <el-button size="small" type="primary" @click="router.push(`/products/${p.id}`)">去下单</el-button>
              <el-button size="small" plain @click="router.push('/product-alerts')">设降价提醒</el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <h3 class="list-title">全部足迹</h3>
    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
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
    <el-empty v-if="!loading && !products.length" description="还没有浏览记录，去首页逛逛吧" />
  </div>
</template>

<script setup>
import StorePhoto from '../components/StorePhoto.vue'
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const loading = ref(false)
const products = ref([])
const hesitation = ref([])

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    const [list, hz] = await Promise.all([
      http.get('/products/footprints'),
      http.get('/products/footprints/hesitation', { params: { limit: 8 } }).catch(() => [])
    ])
    products.value = list || []
    hesitation.value = hz || []
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.hz-block { margin-bottom: 24px; }
.hz-head h3 { margin: 0 0 4px; font-size: 18px; }
.hz-head p { margin: 0 0 12px; color: var(--hc-muted); font-size: 13px; }
.hz-card { margin-bottom: 12px; }
.hz-row {
  display: flex;
  gap: 12px;
  cursor: pointer;
}
.hz-row .store-photo {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 8px;
  background: #f3f4f6;
}
.hz-row p {
  margin: 4px 0 8px;
  font-size: 13px;
  color: var(--hc-muted);
  line-height: 1.4;
}
.hz-meta { display: flex; gap: 8px; align-items: center; }
.price { color: #dc2626; font-weight: 700; }
.hz-actions { margin-top: 12px; display: flex; flex-wrap: wrap; gap: 8px; }
.list-title { margin: 8px 0 12px; font-size: 16px; }
</style>
