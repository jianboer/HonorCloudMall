<template>
  <div v-loading="loading">
    <PageHeader v-if="brand" :title="brand.name" subtitle="品牌专区 · 在售好物" />
    <el-card v-if="brand" shadow="never" class="brand-card">
      <div class="brand-row">
        <img :src="brand.logoUrl || 'https://placehold.co/72?text=B'" class="logo" alt="" />
        <div class="meta">
          <h3>{{ brand.name }}</h3>
          <el-button v-if="token" :type="following ? 'info' : 'primary'" round size="small" @click="toggleFollow">
            {{ following ? '已关注' : '关注品牌' }}
          </el-button>
        </div>
      </div>
    </el-card>
    <el-row :gutter="16" style="margin-top:16px">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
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
    <el-empty v-if="!loading && !products.length" description="该品牌暂无在售商品" />
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()
const loading = ref(false)
const brand = ref(null)
const products = ref([])
const following = ref(false)
const token = computed(() => localStorage.getItem('token'))

onMounted(load)

async function load() {
  loading.value = true
  try {
    const id = route.params.id
    brand.value = await http.get(`/brands/${id}`)
    const page = await http.get(`/brands/${id}/products`, { params: { page: 1, size: 24 } })
    products.value = page.records || []
    if (token.value) {
      const followed = await http.get('/brands/followed')
      following.value = (followed || []).some((b) => b.id === Number(id))
    }
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function toggleFollow() {
  const id = route.params.id
  if (following.value) {
    await http.delete(`/brands/${id}/follow`)
    following.value = false
    ElMessage.success('已取消关注')
  } else {
    await http.post(`/brands/${id}/follow`)
    following.value = true
    ElMessage.success('已关注品牌')
  }
}
</script>

<style scoped>
.brand-row {
  display: flex;
  align-items: center;
  gap: 16px;
}
.logo {
  width: 72px;
  height: 72px;
  border-radius: 12px;
  object-fit: cover;
}
.meta h3 {
  margin: 0 0 8px;
}
</style>