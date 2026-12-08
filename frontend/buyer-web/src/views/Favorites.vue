<template>
  <el-card v-loading="loading">
    <template #header>我的收藏</template>
    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :span="6">
        <el-card shadow="hover" @click="$router.push(`/products/${p.id}`)">
          <img :src="p.coverUrl" class="cover" />
          <div>{{ p.name }}</div>
          <el-button size="small" @click.stop="remove(p.id)">取消收藏</el-button>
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

onMounted(load)

async function load() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    const favs = await http.get('/users/favorites')
    const list = []
    for (const f of favs) {
      try { list.push(await http.get(`/products/${f.productId}`)) } catch { /* skip */ }
    }
    products.value = list.map((d) => ({ id: d.id, name: d.name, coverUrl: d.coverUrl }))
  } finally { loading.value = false }
}

async function remove(id) {
  await http.delete(`/users/favorites/${id}`)
  load()
}
</script>

<style scoped>
.cover { width: 100%; height: 120px; object-fit: cover; }
</style>