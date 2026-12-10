<template>
  <div>
    <PageHeader title="限时购" subtitle="对标 mall 限时购：活动期内专享价，抢完即止" />
    <div v-loading="loading" class="grid">
      <el-card v-for="row in list" :key="row.itemId" shadow="hover" class="card">
        <el-tag type="warning" size="small">限时购</el-tag>
        <h3>{{ row.promotionTitle }}</h3>
        <p class="meta">sku_id {{ row.skuId }} · 剩余 {{ row.stockLeft }}</p>
        <p class="price">¥{{ row.flashPrice }}</p>
        <el-button type="primary" round @click="goProduct(row)">去抢购</el-button>
      </el-card>
      <el-empty v-if="!loading && !list.length" description="暂无进行中的限时购" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'

const loading = ref(false)
const list = ref([])
const router = useRouter()

onMounted(async () => {
  loading.value = true
  try {
    list.value = await http.get('/promotions/flash/ongoing')
  } finally {
    loading.value = false
  }
})

function goProduct(row) {
  if (row.productId) {
    router.push({ path: `/products/${row.productId}`, query: { flashPrice: row.flashPrice } })
  } else {
    router.push('/categories')
  }
}
</script>

<style scoped>
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}
.card h3 {
  margin: 8px 0 4px;
  font-size: 16px;
}
.meta {
  color: var(--hc-muted);
  font-size: 13px;
}
.price {
  color: #dc2626;
  font-size: 22px;
  font-weight: 700;
  margin: 8px 0 12px;
}
</style>