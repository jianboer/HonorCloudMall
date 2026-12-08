<template>
  <div>
    <el-carousel v-if="banners.length" height="220px" class="banner">
      <el-carousel-item v-for="b in banners" :key="b.id">
        <img :src="b.imageUrl" :alt="b.title" />
      </el-carousel-item>
    </el-carousel>
    <el-input v-model="keyword" placeholder="搜索商品" clearable style="max-width:360px;margin:16px 0" @keyup.enter="search" />
    <el-button type="primary" @click="search">搜索</el-button>
    <el-row :gutter="16" v-loading="loading" style="margin-top:16px">
      <el-col v-for="p in products" :key="p.id" :span="6">
        <el-card shadow="hover" class="product" @click="$router.push(`/products/${p.id}`)">
          <img :src="p.coverUrl" alt="" />
          <h3>{{ p.name }}</h3>
          <p>{{ p.subtitle }}</p>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const products = ref([])
const banners = ref([])
const keyword = ref('')

onMounted(async () => {
  await Promise.all([loadProducts(), loadBanners()])
})

async function loadBanners() {
  try {
    banners.value = await http.get('/products/banners')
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

function search() { loadProducts() }
</script>

<style scoped>
.banner img { width: 100%; height: 220px; object-fit: cover; border-radius: 12px; }
.product { cursor: pointer; margin-bottom: 16px; }
.product img { width: 100%; height: 160px; object-fit: cover; border-radius: 8px; }
</style>