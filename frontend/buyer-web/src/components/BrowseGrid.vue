<script setup>
import { ref } from 'vue'
import { Scale, Check } from '@lucide/vue'
import { ElMessage } from 'element-plus'
import ProductCard from './ProductCard.vue'
import ProductGridLoader from './ProductGridLoader.vue'
import { getCompareIds, toggleCompare } from '../utils/compare'
import '../styles/browse.css'
defineProps({
  products: Array,
  loading: Boolean,
  empty: { type: String, default: '暂无符合条件的商品' },
})
const selected = ref(getCompareIds())
function toggle(id) {
  const status = toggleCompare(id)
  if (status === 'full') ElMessage.warning('最多同时对比 4 件商品')
  selected.value = getCompareIds()
}
</script>
<template>
  <ProductGridLoader v-if="loading" />
  <div v-else-if="products?.length" class="browse-grid">
    <article v-for="p in products" :key="p.id">
      <ProductCard
        :name="p.name"
        :cover-url="p.coverUrl"
        :subtitle="p.subtitle"
        :price="p.minPrice"
        :sales="p.salesCount"
        @click="$router.push('/products/' + p.id)"
      />
      <button
        class="pick"
        :aria-pressed="selected.includes(Number(p.id))"
        :aria-label="'对比 ' + p.name"
        @click="toggle(p.id)"
      >
        <Check v-if="selected.includes(Number(p.id))" :size="15" /><Scale
          v-else
          :size="15"
        />对比
      </button>
    </article>
  </div>
  <el-empty v-else :description="empty"><slot /></el-empty>
  <router-link v-if="selected.length" class="compare-link" to="/compare"
    ><Scale :size="17" />查看对比 · {{ selected.length }} / 4</router-link
  >
</template>
