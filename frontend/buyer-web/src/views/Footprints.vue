<template>
  <el-card v-loading="loading">
    <template #header>浏览足迹</template>
    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :span="6">
        <el-card shadow="hover" @click="$router.push(`/products/${p.id}`)">
          <img :src="p.coverUrl" class="cover" />
          <div>{{ p.name }}</div>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const products = ref([])

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    products.value = await http.get('/products/footprints')
  } finally { loading.value = false }
})
</script>

<style scoped>
.cover { width: 100%; height: 120px; object-fit: cover; }
</style>