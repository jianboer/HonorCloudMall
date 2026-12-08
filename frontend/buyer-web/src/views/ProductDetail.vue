<template>
  <el-card v-loading="loading" class="detail">
    <img v-if="detail" :src="detail.coverUrl" class="cover" alt="" />
    <h2 v-if="detail">{{ detail.name }}</h2>
    <p v-if="detail">{{ detail.subtitle }}</p>
    <el-table :data="detail?.skus || []" style="margin-top: 16px">
      <el-table-column prop="skuName" label="规格" />
      <el-table-column prop="price" label="价格" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="addCart(row.id)">加入购物车</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const detail = ref(null)

onMounted(load)

async function load() {
  loading.value = true
  try {
    detail.value = await http.get(`/products/${route.params.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function addCart(skuId) {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  try {
    await http.post('/trade/cart', { skuId, quantity: 1 })
    ElMessage.success('已加入购物车')
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>

<style scoped>
.detail { max-width: 900px; margin: 0 auto; }
.cover { width: 100%; max-height: 320px; object-fit: cover; border-radius: 12px; }
</style>