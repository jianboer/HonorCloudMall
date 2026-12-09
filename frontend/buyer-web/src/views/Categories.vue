<template>
  <div v-loading="loading">
    <PageHeader title="分类选购" subtitle="按类目、品牌与价格筛选商品" />
    <el-row :gutter="20">
      <el-col :xs="24" :md="6">
        <el-card class="cat-tree-card" shadow="never">
          <template #header>商品分类</template>
          <el-tree
            :data="tree"
            :props="{ label: 'name', children: 'children' }"
            highlight-current
            class="cat-tree"
            @node-click="onCategory"
          />
        </el-card>
      </el-col>
      <el-col :xs="24" :md="18">
        <el-card shadow="never">
          <el-form inline class="filter-form">
            <el-form-item label="关键词">
              <el-input v-model="searchKeyword" clearable placeholder="搜商品名" style="width:160px" @keyup.enter="goSearch" />
            </el-form-item>
            <el-form-item label="品牌">
              <el-select v-model="brandId" clearable placeholder="全部" style="width:140px">
                <el-option v-for="b in brands" :key="b.id" :label="b.name" :value="b.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="价格">
              <el-input-number v-model="minPrice" :min="0" :controls="false" placeholder="最低" style="width:100px" />
              <span class="range-sep">—</span>
              <el-input-number v-model="maxPrice" :min="0" :controls="false" placeholder="最高" style="width:100px" />
            </el-form-item>
            <el-form-item label="排序">
              <el-select v-model="sort" style="width:120px">
                <el-option label="默认" value="" />
                <el-option label="销量" value="sales" />
                <el-option label="价格↑" value="price_asc" />
                <el-option label="价格↓" value="price_desc" />
              </el-select>
            </el-form-item>
            <el-button type="primary" round @click="goSearch">搜索</el-button>
            <el-button round @click="loadProducts">本页筛选</el-button>
          </el-form>
          <el-row :gutter="16">
            <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :lg="6">
              <ProductCard
                :cover-url="p.coverUrl"
                :name="p.name"
                :subtitle="p.subtitle"
                :price="p.minPrice"
                :sales="p.salesCount || 0"
                @click="$router.push(`/products/${p.id}`)"
              />
            </el-col>
          </el-row>
          <el-empty v-if="!loading && !products.length" description="该类目下暂无商品" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()
const router = useRouter()
const searchKeyword = ref('')
const loading = ref(false)
const tree = ref([])
const brands = ref([])
const products = ref([])
const brandId = ref(null)
const minPrice = ref(null)
const maxPrice = ref(null)
const sort = ref('')
const categoryId = ref(null)
const shopId = ref(route.query.shopId ? Number(route.query.shopId) : null)

onMounted(async () => {
  loading.value = true
  try {
    tree.value = await http.get('/products/categories/tree')
    brands.value = await http.get('/products/brands')
    if (route.query.categoryId) {
      categoryId.value = Number(route.query.categoryId)
    }
    await loadProducts()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

function onCategory(node) {
  categoryId.value = node.id
  loadProducts()
}

function goSearch() {
  const q = (searchKeyword.value || '').trim()
  if (!q) {
    ElMessage.warning('请输入搜索关键词，或使用「本页筛选」')
    return
  }
  router.push({
    path: '/search',
    query: {
      q,
      categoryId: categoryId.value || undefined,
      brandId: brandId.value || undefined,
      shopId: shopId.value || undefined,
      minPrice: minPrice.value || undefined,
      maxPrice: maxPrice.value || undefined
    }
  })
}

async function loadProducts() {
  loading.value = true
  try {
    const page = await http.get('/products', {
      params: {
        page: 1,
        size: 24,
        categoryId: categoryId.value || undefined,
        shopId: shopId.value || undefined,
        brandId: brandId.value || undefined,
        minPrice: minPrice.value || undefined,
        maxPrice: maxPrice.value || undefined,
        sort: sort.value || undefined
      }
    })
    products.value = page.records || []
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.cat-tree-card {
  position: sticky;
  top: calc(var(--hc-header-h) + 16px);
  margin-bottom: 20px;
}

.cat-tree {
  background: transparent;
}

.filter-form {
  margin-bottom: 8px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.range-sep {
  margin: 0 8px;
  color: var(--hc-muted);
}
</style>