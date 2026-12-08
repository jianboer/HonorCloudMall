<template>
  <div v-loading="loading">
  <el-row :gutter="16">
    <el-col :span="6">
      <el-card>
        <template #header>分类</template>
        <el-tree :data="tree" :props="{ label: 'name', children: 'children' }" highlight-current @node-click="onCategory" />
      </el-card>
    </el-col>
    <el-col :span="18">
      <el-card>
        <el-form inline>
          <el-form-item label="品牌">
            <el-select v-model="brandId" clearable placeholder="全部" style="width:140px">
              <el-option v-for="b in brands" :key="b.id" :label="b.name" :value="b.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="价格">
            <el-input-number v-model="minPrice" :min="0" :controls="false" placeholder="最低" style="width:100px" />
            <span style="margin:0 6px">-</span>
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
          <el-button type="primary" @click="loadProducts">筛选</el-button>
        </el-form>
        <el-row :gutter="12">
          <el-col v-for="p in products" :key="p.id" :span="6">
            <el-card shadow="hover" class="product" @click="$router.push(`/products/${p.id}`)">
              <img :src="p.coverUrl" alt="" />
              <div class="title">{{ p.name }}</div>
              <div class="price">¥{{ p.minPrice }} · 销量 {{ p.salesCount || 0 }}</div>
            </el-card>
          </el-col>
        </el-row>
      </el-card>
    </el-col>
  </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const tree = ref([])
const brands = ref([])
const products = ref([])
const categoryId = ref(null)
const brandId = ref(null)
const minPrice = ref(null)
const maxPrice = ref(null)
const sort = ref('')
const shopId = ref(route.query.shopId ? Number(route.query.shopId) : null)

onMounted(async () => {
  loading.value = true
  try {
    tree.value = await http.get('/products/categories/tree')
    brands.value = await http.get('/products/brands')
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

async function loadProducts() {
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
}
</script>

<style scoped>
.product { margin-bottom: 12px; cursor: pointer; }
.product img { width: 100%; height: 140px; object-fit: cover; border-radius: 8px; }
.title { font-weight: 600; margin-top: 8px; }
.price { color: #f56c6c; font-size: 13px; margin-top: 4px; }
</style>