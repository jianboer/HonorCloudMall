<template>
  <section :aria-busy="loading">
    <header class="browse-heading">
      <h1>
        {{
          keyword
            ? '“' + keyword + '” 的搜索结果'
            : categories
              ? '全部分类'
              : '商品搜索'
        }}<small aria-live="polite">共 {{ total }} 件商品</small>
      </h1>
      <div>
        <el-button v-if="shopId" plain @click="update({ shopId: undefined })"
          >取消店铺限定 ×</el-button
        >
        <el-button
          v-if="brandId"
          link
          type="primary"
          @click="$router.push('/brands/' + brandId)"
          >进入品牌专区 →</el-button
        >
        <el-button link @click="reset">清空筛选</el-button>
      </div>
    </header>
    <div class="facets">
      <div class="facet">
        <strong>分类</strong>
        <button
          class="browse-choice"
          :aria-pressed="!categoryId"
          @click="update({ categoryId: undefined })"
        >
          全部
        </button>
        <div v-for="group in tree" :key="group.id" class="group">
          <span v-if="group.children?.length">{{ group.name }}</span>
          <button
            v-for="c in leaves(group)"
            :key="c.id"
            class="browse-choice"
            :aria-pressed="categoryId === c.id"
            @click="update({ categoryId: c.id })"
          >
            {{ c.name }}
          </button>
        </div>
      </div>
      <div class="facet">
        <strong>品牌</strong>
        <button
          class="browse-choice"
          :aria-pressed="!brandId"
          @click="update({ brandId: undefined })"
        >
          全部
        </button>
        <button
          v-for="b in brands"
          :key="b.id"
          class="browse-choice"
          :aria-pressed="brandId === b.id"
          @click="update({ brandId: b.id })"
        >
          {{ b.name }}
        </button>
      </div>
    </div>
    <div class="browse-controls">
      <button
        v-for="(label, i) in ['综合', '新品', '销量', '价格']"
        :key="label"
        :aria-pressed="i === 3 ? sort >= 3 : sort === i"
        @click="update({ sort: i === 3 && sort === 3 ? 4 : i })"
      >
        {{ label
        }}<span v-if="i === 3">{{
          sort === 3 ? ' ↑' : sort === 4 ? ' ↓' : ' ↕'
        }}</span>
      </button>
      <form @submit.prevent="apply">
        <el-input-number
          v-model="minPrice"
          aria-label="最低价"
          :min="0"
          :precision="2"
          :controls="false"
          placeholder="¥ 最低价"
        />
        <span>–</span>
        <el-input-number
          v-model="maxPrice"
          aria-label="最高价"
          :min="0"
          :precision="2"
          :controls="false"
          placeholder="¥ 最高价"
        />
        <el-input
          v-model="term"
          clearable
          placeholder="在结果中搜商品"
          aria-label="商品关键词"
        />
        <el-button type="primary" native-type="submit">筛选</el-button>
      </form>
      <router-link v-if="shopId" :to="'/shops/' + shopId">返回店铺</router-link>
    </div>
    <BrowseGrid
      :loading="loading"
      :products="products"
      :empty="failed ? '商品加载失败' : '没有找到符合条件的商品'"
    >
      <el-button @click="failed ? load() : reset()">{{
        failed ? '重新加载' : '清空筛选'
      }}</el-button>
    </BrowseGrid>
    <el-pagination
      v-if="total > size"
      class="browse-pages"
      :current-page="page"
      :page-size="size"
      :total="total"
      layout="prev, pager, next"
      @current-change="changePage"
    />
  </section>
</template>
<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import BrowseGrid from './BrowseGrid.vue'
defineProps({ categories: Boolean })
const route = useRoute()
const router = useRouter()
const loading = ref(false)
const products = ref([])
const brands = ref([])
const tree = ref([])
const total = ref(0)
const page = ref(1)
const size = 24
const keyword = ref('')
const brandId = ref(null)
const categoryId = ref(null)
const minPrice = ref(null)
const maxPrice = ref(null)
const sort = ref(0)
const shopId = ref(null)

const term = ref('')
const failed = ref(false)
let request = 0
function leaves(node) {
  return node.children?.length ? node.children.flatMap(leaves) : [node]
}
onMounted(async () => {
  try {
    const [b, t] = await Promise.all([
      http.get('/products/brands'),
      http.get('/products/categories/tree'),
    ])
    brands.value = b || []
    tree.value = t || []
  } catch (e) {
    ElMessage.error(e.message)
  }
})
watch(
  () => route.query,
  () => {
    syncFromRoute()
    term.value = keyword.value
    load()
  },
  { immediate: true },
)
function syncFromRoute() {
  const q = route.query
  keyword.value = String(q.q || q.keyword || '')
  brandId.value = q.brandId ? Number(q.brandId) : null
  categoryId.value = q.categoryId ? Number(q.categoryId) : null
  shopId.value = q.shopId ? Number(q.shopId) : null
  minPrice.value = q.minPrice ? Number(q.minPrice) : null
  maxPrice.value = q.maxPrice ? Number(q.maxPrice) : null
  sort.value = q.sort != null ? Number(q.sort) : 0
  page.value = q.page ? Number(q.page) : 1
}

function update(changes) {
  router.push({
    path: route.path,
    query: { ...route.query, page: undefined, ...changes },
  })
}
function reset() {
  term.value = ''
  minPrice.value = maxPrice.value = null
  router.push({ path: route.path })
}
function changePage(page) {
  update({ page })
  window.scrollTo({ top: 0 })
}
function apply() {
  if (
    minPrice.value != null &&
    maxPrice.value != null &&
    minPrice.value > maxPrice.value
  )
    return ElMessage.warning('最低价不能高于最高价')
  update({
    q: term.value.trim() || undefined,
    keyword: undefined,
    minPrice: minPrice.value ?? undefined,
    maxPrice: maxPrice.value ?? undefined,
  })
}
async function load() {
  const id = ++request
  const kw = keyword.value.trim()
  loading.value = true
  failed.value = false
  try {
    const params = {
      keyword: kw || undefined,
      brandId: brandId.value || undefined,
      categoryId: categoryId.value || undefined,
      shopId: shopId.value || undefined,
      minPrice: minPrice.value ?? undefined,
      maxPrice: maxPrice.value ?? undefined,
      sort: sort.value,
      page: page.value,
      size,
    }
    let data
    try {
      data = await http.get('/search/products', { params })
    } catch {
      data = await http.get('/products', {
        params: {
          ...params,
          sort: [undefined, undefined, 'sales', 'price_asc', 'price_desc'][
            sort.value
          ],
        },
      })
    }
    if (id !== request) return
    total.value = Number(data.total) || 0
    products.value = (data.records || []).map((p) => ({
      ...p,
      id: p.productId ?? p.id,
    }))
    if (kw && localStorage.getItem('token'))
      http
        .get('/products', { params: { page: 1, size: 1, keyword: kw } })
        .catch(() => {})
  } catch {
    if (id !== request) return
    failed.value = true
    products.value = []
    total.value = 0
  } finally {
    if (id === request) loading.value = false
  }
}
</script>
<style scoped>
.facets {
  background: white;
  border-radius: 10px;
  padding: 0 18px;
  margin-bottom: 12px;
}
.facet,
.group,
form {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.facet {
  padding: 12px 0;
  font-size: 14px;
}
.facet + .facet {
  border-top: 1px dashed #eee3da;
}
.facet strong {
  width: 60px;
}
.group span {
  color: var(--hc-muted);
  font-size: 13px;
  border-left: 1px solid #eee3da;
  padding-left: 20px;
  margin-left: 8px;
}
form {
  margin-left: auto;
}
form .el-input-number {
  width: 98px;
}
form .el-input {
  width: 175px;
}
.browse-controls a {
  color: var(--hc-primary-dark);
  font-size: 13px;
}
</style>
