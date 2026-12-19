<template>
  <section v-loading="loading">
    <header v-if="entity" class="browse-hero">
      <img
        :src="
          entity.logoUrl && !entity.logoUrl.includes('placehold.co')
            ? entity.logoUrl
            : '/store/cloud.svg'
        "
        @error.once="$event.target.src = '/store/cloud.svg'"
        class="logo"
        alt=""
      />
      <div class="info">
        <span>{{ isShop ? '店铺首页' : '品牌专区' }}</span>
        <h1>{{ entity.name }}</h1>
        <p v-if="entity.intro">{{ entity.intro }}</p>
      </div>
      <el-button
        round
        :type="following ? 'default' : 'primary'"
        :loading="saving"
        @click="follow"
        >{{
          following ? '已关注' : isShop ? '+ 关注店铺' : '+ 关注品牌'
        }}</el-button
      >
    </header>
    <el-carousel v-if="banners.length" height="210px" class="banner">
      <el-carousel-item v-for="b in banners" :key="b.id"
        ><img :src="b.imageUrl" :alt="b.title"
      /></el-carousel-item>
    </el-carousel>
    <div class="browse-heading">
      <h2>
        全部商品<small>共 {{ total }} 件</small>
      </h2>
      <form @submit.prevent="search(keyword)">
        <button
          v-for="h in hot"
          :key="h.id"
          type="button"
          class="browse-choice"
          @click="search(h.keyword)"
        >
          {{ h.keyword }}
        </button>
        <el-input
          v-model="keyword"
          :placeholder="isShop ? '搜本店商品' : '搜品牌商品'"
          clearable
        />
        <el-button native-type="submit" type="primary">搜索</el-button>
        <el-button @click="search('')">筛选与排序</el-button>
      </form>
    </div>
    <BrowseGrid
      :products="products"
      :loading="loading"
      :empty="failed ? '加载失败' : '暂无在售商品'"
    >
      <el-button v-if="failed" @click="load">重新加载</el-button>
      <router-link v-else to="/categories">浏览其他商品</router-link>
    </BrowseGrid>
    <el-pagination
      v-if="total > 24"
      class="browse-pages"
      v-model:current-page="page"
      layout="prev, pager, next"
      :total="total"
      :page-size="24"
      @current-change="load"
    />
  </section>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BrowseGrid from './BrowseGrid.vue'
import http from '../api'
const { id, isShop } = defineProps({ id: String, isShop: Boolean })
const router = useRouter()
const base = isShop ? '/products/shops' : '/brands'
const follows = isShop ? '/shops' : '/brands'
const entity = ref(null),
  products = ref([]),
  banners = ref([]),
  hot = ref([])
const loading = ref(false),
  failed = ref(false),
  saving = ref(false),
  following = ref(false)
const keyword = ref(''),
  page = ref(1),
  total = ref(0)
onMounted(() => {
  load()
  if (isShop) {
    const params = { shopId: id }
    http
      .get('/products/banners', { params })
      .then(
        (list) =>
          (banners.value = list.filter(
            (b) => b.imageUrl && !b.imageUrl.includes('placehold.co'),
          )),
      )
      .catch(() => {})
    http
      .get('/home/hot-keywords', { params })
      .then((list) => (hot.value = list.slice(0, 4)))
      .catch(() => {})
  }
  if (localStorage.getItem('token'))
    http
      .get(follows + '/followed')
      .then(
        (list) =>
          (following.value = list.some((item) => String(item.id) === id)),
      )
      .catch(() => {})
})
let current = 0
async function load() {
  const request = ++current
  loading.value = true
  failed.value = false
  try {
    const path = base + '/' + id
    const [info, data] = await Promise.all([
      entity.value || http.get(path),
      http.get(path + '/products', { params: { page: page.value, size: 24 } }),
    ])
    if (request !== current) return
    entity.value = info
    products.value = data.records || []
    total.value = Number(data.total)
  } catch {
    if (request === current) {
      failed.value = true
      products.value = []
    }
  } finally {
    if (request === current) loading.value = false
  }
}
function search(q) {
  router.push({
    path: '/search',
    query: { [isShop ? 'shopId' : 'brandId']: id, q: q.trim() || undefined },
  })
}
async function follow() {
  if (!localStorage.getItem('token')) return router.push('/login')
  saving.value = true
  try {
    const path = follows + '/' + id + '/follow'
    if (following.value) await http.delete(path)
    else await http.post(path)
    following.value = !following.value
    ElMessage.success(following.value ? '已关注' : '已取消关注')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}
</script>
<style scoped>
.banner {
  border-radius: 12px;
  margin-bottom: 18px;
}
.banner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}
form .el-input {
  width: 200px;
}
form .el-button {
  margin: 0;
}
</style>
