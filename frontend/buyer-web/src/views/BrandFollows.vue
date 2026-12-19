<template>
  <div v-loading="loading">
    <PageHeader title="关注的品牌" subtitle="参考 mall 品牌关注，快速回到品牌馆" />
    <el-row :gutter="16">
      <el-col v-for="b in brands" :key="b.id" :xs="12" :sm="8" :md="6">
        <el-card shadow="hover" class="brand-tile" @click="$router.push(`/brands/${b.id}`)">
          <img :src="b.logoUrl && !b.logoUrl.includes('placehold.co') ? b.logoUrl : '/store/cloud.svg'" @error.once="$event.target.src='/store/cloud.svg'" alt="" />
          <p>{{ b.name }}</p>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && !brands.length" description="还没有关注品牌" />
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'

const loading = ref(false)
const brands = ref([])

onMounted(async () => {
  loading.value = true
  try {
    brands.value = await http.get('/brands/followed')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.brand-tile {
  text-align: center;
  cursor: pointer;
  margin-bottom: 16px;
}
.brand-tile img {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  object-fit: cover;
}
.brand-tile p {
  margin: 8px 0 0;
  font-weight: 600;
}
</style>