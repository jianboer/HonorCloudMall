<template>
  <div v-loading="loading">
    <PageHeader title="浏览足迹" subtitle="按时间记录您看过的好物" />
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
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const loading = ref(false)
const products = ref([])

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    products.value = await http.get('/products/footprints')
  } finally {
    loading.value = false
  }
})
</script>