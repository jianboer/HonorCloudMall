<template>
  <div v-loading="loading">
    <template v-if="detail">
      <div class="subject-hero" :style="{ backgroundImage: `url(${detail.subject.coverUrl})` }">
        <div class="subject-hero__overlay">
          <el-tag effect="dark" round>{{ detail.subject.categoryLabel }}</el-tag>
          <h1>{{ detail.subject.title }}</h1>
          <p>{{ detail.subject.subtitle }}</p>
        </div>
      </div>
      <el-row :gutter="16">
        <el-col v-for="p in detail.products" :key="p.id" :xs="12" :sm="8" :md="6">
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
      <el-empty v-if="!detail.products.length" description="专题暂无商品" />
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()
const loading = ref(false)
const detail = ref(null)

onMounted(async () => {
  loading.value = true
  try {
    detail.value = await http.get(`/home/subjects/${route.params.id}`)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.subject-hero {
  height: 200px;
  border-radius: 16px;
  background-size: cover;
  background-position: center;
  margin-bottom: 20px;
  overflow: hidden;
}
.subject-hero__overlay {
  height: 100%;
  padding: 24px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  background: linear-gradient(180deg, transparent, rgba(15, 23, 42, 0.75));
  color: #fff;
}
.subject-hero__overlay h1 {
  margin: 8px 0 4px;
  font-size: 1.5rem;
}
.subject-hero__overlay p {
  margin: 0;
  opacity: 0.9;
}
</style>