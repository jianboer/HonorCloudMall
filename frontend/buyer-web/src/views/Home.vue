<template>
  <el-row :gutter="16" v-loading="loading">
    <el-col v-for="p in products" :key="p.id" :span="6">
      <el-card shadow="hover" class="product" @click="$router.push(`/products/${p.id}`)">
        <img :src="p.coverUrl" alt="" />
        <h3>{{ p.name }}</h3>
        <p>{{ p.subtitle }}</p>
      </el-card>
    </el-col>
  </el-row>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const products = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const page = await http.get('/products', { params: { page: 1, size: 12 } })
    products.value = page.records || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.product { cursor: pointer; margin-bottom: 16px; }
.product img { width: 100%; height: 160px; object-fit: cover; border-radius: 8px; }
</style>