<template>
  <section>
    <template v-if="detail">
      <header class="browse-hero">
        <div class="info">
          <span>{{ detail.subject.categoryLabel }}</span>
          <h1>{{ detail.subject.title }}</h1>
          <p>{{ detail.subject.subtitle }}</p>
        </div>
        <img v-if="cover" :src="cover" @error="cover = ''" alt="" />
        <template v-else
          ><StorePhoto
            v-for="p in detail.products.slice(0, 3)"
            :key="p.id"
            :url="p.coverUrl"
            :name="p.name"
        /></template>
      </header>
      <div class="browse-heading">
        <h2>
          专题商品<small>共 {{ detail.products.length }} 件</small>
        </h2>
        <el-radio-group v-model="sort"
          ><el-radio-button value="default">推荐</el-radio-button
          ><el-radio-button value="sales">销量</el-radio-button
          ><el-radio-button value="price"
            >价格从低到高</el-radio-button
          ></el-radio-group
        >
      </div>
      <BrowseGrid :products="products" empty="专题暂无商品" />
    </template>
    <el-skeleton v-else-if="loading" animated />
    <el-empty v-else description="专题暂时无法加载"
      ><el-button @click="load">重试</el-button></el-empty
    >
  </section>
</template>
<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api'
import BrowseGrid from '../components/BrowseGrid.vue'
import StorePhoto from '../components/StorePhoto.vue'
const route = useRoute()
const sort = ref('default'),
  detail = ref(null),
  loading = ref(true),
  cover = ref('')
const products = computed(() => {
  const list = detail.value?.products || []
  if (sort.value === 'default') return list
  return [...list].sort((a, b) =>
    sort.value === 'sales'
      ? b.salesCount - a.salesCount
      : a.minPrice - b.minPrice,
  )
})
async function load() {
  const id = route.params.id
  loading.value = true
  detail.value = null
  sort.value = 'default'
  try {
    const data = await http.get('/home/subjects/' + id)
    if (id !== route.params.id) return
    const url = data.subject.coverUrl
    cover.value = url && !url.includes('placehold.co') ? url : ''
    detail.value = data
  } catch {
    /* retry available */
  } finally {
    if (id === route.params.id) loading.value = false
  }
}
watch(() => route.params.id, load, { immediate: true })
</script>
<style scoped>
.browse-hero {
  padding: 22px 40px;
  min-height: 126px;
}
.browse-hero h1 {
  font-size: 28px;
  margin: 6px 0;
}
.browse-hero .store-photo {
  width: 112px;
  border-radius: 12px;
  background-color: white;
}
.browse-hero > img:not(.store-photo) {
  height: 140px;
  max-width: 48%;
  object-fit: cover;
  border-radius: 10px;
}
</style>
