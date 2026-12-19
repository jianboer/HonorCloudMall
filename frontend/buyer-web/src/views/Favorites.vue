<template>
  <section>
    <header class="account-heading">
      <h1>
        我的收藏 <small>{{ rows.length }} 款</small>
      </h1>
      <router-link to="/categories">继续选购 →</router-link>
    </header>
    <el-skeleton v-if="loading" animated :rows="6" />
    <div v-else-if="rows.length" class="saved-grid">
      <article v-for="p in rows" :key="p.id">
        <ProductCard
          v-if="p.name"
          :name="p.name"
          :cover-url="p.coverUrl"
          :price="p.minPrice"
          :sales="p.salesCount"
          :subtitle="p.subtitle"
          @click="$router.push('/products/' + p.id)"
        />
        <div v-else class="account-box">商品暂不可用</div>
        <el-popconfirm
          title="确定移出收藏？"
          confirm-button-text="移出"
          cancel-button-text="保留"
          @confirm="remove(p.id)"
        >
          <template #reference
            ><button
              class="unfav"
              :aria-label="'取消收藏' + (p.name || '')"
              title="取消收藏"
            >
              <Heart :size="18" fill="currentColor" /></button
          ></template>
        </el-popconfirm>
      </article>
    </div>
    <el-empty
      v-else
      class="account-box"
      :description="failed ? '收藏加载失败' : '还没有收藏商品'"
      ><el-button @click="failed ? load() : $router.push('/categories')">{{
        failed ? '重试' : '去逛逛'
      }}</el-button></el-empty
    >
  </section>
</template>
<script setup>
import { Heart } from '@lucide/vue'
import { ElMessage } from 'element-plus'
import ProductCard from '../components/ProductCard.vue'
import { useAccountList } from '../utils/accountList'
import http from '../api'
const { rows, loading, failed, load } = useAccountList(async () => {
  const favs = await http.get('/users/favorites')
  const list = []
  for (let i = 0; i < favs.length; i += 5) {
    const batch = await Promise.all(
      favs
        .slice(i, i + 5)
        .map((f) =>
          http
            .get('/products/' + f.productId)
            .catch(() => ({ id: f.productId })),
        ),
    )
    list.push(...batch)
  }
  return list
})
async function remove(id) {
  try {
    await http.delete('/users/favorites/' + id)
    rows.value = rows.value.filter((p) => p.id !== id)
    ElMessage.success('已取消收藏')
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>
