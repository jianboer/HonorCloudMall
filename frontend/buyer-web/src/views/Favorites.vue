<template>
  <div v-loading="loading">
    <PageHeader title="我的收藏" subtitle="降价与促销时可快速回来看" />
    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
        <div class="fav-wrap">
          <ProductCard
            :cover-url="p.coverUrl"
            :name="p.name"
            :subtitle="p.subtitle"
            :price="p.minPrice"
            :sales="p.salesCount"
            @click="router.push(`/products/${p.id}`)"
          />
          <el-button class="unfav" size="small" type="danger" plain round @click.stop="remove(p.id)">取消收藏</el-button>
        </div>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && !products.length" description="还没有收藏商品" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const loading = ref(false)
const products = ref([])

onMounted(load)

async function load() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    const favs = await http.get('/users/favorites')
    const list = []
    for (const f of favs) {
      try {
        const d = await http.get(`/products/${f.productId}`)
        list.push(d)
      } catch { /* skip */ }
    }
    products.value = list
  } finally {
    loading.value = false
  }
}

async function remove(id) {
  await http.delete(`/users/favorites/${id}`)
  ElMessage.success('已取消收藏')
  load()
}
</script>

<style scoped>
.fav-wrap {
  position: relative;
  margin-bottom: 16px;
}
.unfav {
  position: absolute;
  right: 12px;
  bottom: 12px;
  z-index: 2;
}
</style>