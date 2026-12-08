<template>
  <el-card v-loading="loading">
    <template #header>店铺列表</template>
    <el-input v-model="keyword" placeholder="搜索店铺" clearable style="max-width:280px;margin-bottom:12px" @keyup.enter="load" />
    <el-button type="primary" @click="load">搜索</el-button>
    <el-row :gutter="16" style="margin-top:16px">
      <el-col v-for="s in shops" :key="s.id" :span="8">
        <el-card shadow="hover" class="shop" @click="enter(s.id)">
          <img :src="s.logoUrl || 'https://placehold.co/80'" class="logo" alt="" />
          <div>
            <h3>{{ s.name }}</h3>
            <p>{{ s.intro }}</p>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const shops = ref([])
const keyword = ref('')

onMounted(load)

async function load() {
  loading.value = true
  try {
    const page = await http.get('/products/shops', { params: { page: 1, size: 30, keyword: keyword.value || undefined } })
    shops.value = page.records || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function enter(shopId) {
  router.push({ path: '/categories', query: { shopId } })
}
</script>

<style scoped>
.shop { display: flex; gap: 12px; cursor: pointer; margin-bottom: 12px; }
.logo { width: 64px; height: 64px; border-radius: 8px; object-fit: cover; }
</style>