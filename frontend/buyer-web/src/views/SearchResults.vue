<template>
  <div v-loading="loading">
    <PageHeader
      :title="keyword ? `搜索「${keyword}」` : '商品搜索'"
      subtitle="综合、销量、价格筛选 · 对标电商搜索结果页"
    />
    <el-card shadow="never">
      <el-form inline class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="keyword" clearable style="width:180px" @keyup.enter="applyFilters" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-select v-model="brandId" clearable placeholder="全部" style="width:130px">
            <el-option v-for="b in brands" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="类目">
          <el-select v-model="categoryId" clearable placeholder="全部" style="width:130px">
            <el-option v-for="c in flatCategories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="minPrice" :min="0" :controls="false" placeholder="最低" style="width:90px" />
          <span class="sep">—</span>
          <el-input-number v-model="maxPrice" :min="0" :controls="false" placeholder="最高" style="width:90px" />
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="sort" style="width:120px">
            <el-option label="综合" :value="0" />
            <el-option label="新品" :value="1" />
            <el-option label="销量" :value="2" />
            <el-option label="价格↑" :value="3" />
            <el-option label="价格↓" :value="4" />
          </el-select>
        </el-form-item>
        <el-button type="primary" round @click="applyFilters">搜索</el-button>
      </el-form>
      <p class="result-meta">共 {{ total }} 件商品</p>
      <el-row :gutter="16">
        <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :lg="6">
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
      <el-empty v-if="!loading && !products.length" description="没有找到相关商品" />
      <el-pagination
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top:16px"
        @current-change="load"
      />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const products = ref([])
const brands = ref([])
const tree = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(12)
const keyword = ref('')
const brandId = ref(null)
const categoryId = ref(null)
const minPrice = ref(null)
const maxPrice = ref(null)
const sort = ref(0)
const shopId = ref(null)

const flatCategories = computed(() => {
  const out = []
  function walk(nodes) {
    for (const n of nodes || []) {
      out.push({ id: n.id, name: n.name })
      walk(n.children)
    }
  }
  walk(tree.value)
  return out
})

onMounted(async () => {
  try {
    const [b, t] = await Promise.all([http.get('/products/brands'), http.get('/products/categories/tree')])
    brands.value = b || []
    tree.value = t || []
  } catch { /* ignore */ }
  syncFromRoute()
  await load()
})

watch(
  () => route.query,
  () => {
    syncFromRoute()
    load()
  },
  { deep: true }
)

function syncFromRoute() {
  const q = route.query
  keyword.value = String(q.q || q.keyword || '')
  brandId.value = q.brandId ? Number(q.brandId) : null
  categoryId.value = q.categoryId ? Number(q.categoryId) : null
  shopId.value = q.shopId ? Number(q.shopId) : null
  minPrice.value = q.minPrice ? Number(q.minPrice) : null
  maxPrice.value = q.maxPrice ? Number(q.maxPrice) : null
  sort.value = q.sort != null ? Number(q.sort) : 0
  page.value = q.page ? Number(q.page) : 1
}

function applyFilters() {
  const kw = (keyword.value || '').trim()
  if (!kw && !brandId.value && !categoryId.value && !shopId.value && minPrice.value == null && maxPrice.value == null) {
    ElMessage.warning('请输入关键词或选择筛选条件')
    return
  }
  router.replace({
    path: '/search',
    query: {
      q: kw || undefined,
      brandId: brandId.value || undefined,
      categoryId: categoryId.value || undefined,
      shopId: shopId.value || undefined,
      minPrice: minPrice.value || undefined,
      maxPrice: maxPrice.value || undefined,
      sort: sort.value || undefined,
      page: 1
    }
  })
  page.value = 1
  load()
}

function mapProductRow(row) {
  return {
    id: row.productId ?? row.id,
    name: row.name,
    subtitle: row.subtitle,
    coverUrl: row.coverUrl,
    minPrice: row.minPrice,
    salesCount: row.salesCount
  }
}

async function load() {
  const kw = (keyword.value || '').trim()
  if (!kw && !brandId.value && !categoryId.value && !shopId.value && minPrice.value == null && maxPrice.value == null) {
    products.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
    const params = {
      keyword: kw || undefined,
      brandId: brandId.value || undefined,
      categoryId: categoryId.value || undefined,
      shopId: shopId.value || undefined,
      minPrice: minPrice.value || undefined,
      maxPrice: maxPrice.value || undefined,
      sort: sort.value,
      page: page.value,
      size: size.value
    }
    let pageData
    try {
      pageData = await http.get('/search/products', { params })
    } catch {
      const sortMap = { 0: '', 1: '', 2: 'sales', 3: 'price_asc', 4: 'price_desc' }
      pageData = await http.get('/products', {
        params: {
          page: page.value,
          size: size.value,
          keyword: kw || undefined,
          brandId: brandId.value || undefined,
          categoryId: categoryId.value || undefined,
          shopId: shopId.value || undefined,
          minPrice: minPrice.value || undefined,
          maxPrice: maxPrice.value || undefined,
          sort: sortMap[sort.value] || undefined
        }
      })
    }
    total.value = pageData.total || 0
    products.value = (pageData.records || []).map(mapProductRow)
    if (kw && localStorage.getItem('token')) {
      http.get('/products', { params: { page: 1, size: 1, keyword: kw } }).catch(() => {})
    }
  } catch (e) {
    ElMessage.error(e.message || '搜索失败，请确认 search-service 已启动')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.filter-form {
  margin-bottom: 8px;
}
.sep {
  margin: 0 6px;
  color: var(--hc-muted);
}
.result-meta {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--hc-muted);
}
</style>