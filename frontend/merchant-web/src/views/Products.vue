<template>
  <div class="catalog">
    <div class="bar">
      <h1>商品管理</h1>
      <el-button aria-label="刷新商品" :loading="loading" @click="load"
        ><RefreshCw :size="16" /></el-button
      ><el-button type="primary" @click="editor = true"
        ><Plus :size="17" />发布商品</el-button
      >
    </div>
    <div class="summary">
      <button
        v-for="[key, label, icon] in tabs"
        :key="key"
        :aria-pressed="audit === key"
        @click="audit = key"
      >
        <component :is="icon" :size="22" /><span>{{ label }}</span
        ><strong>{{
          loading || error
            ? '—'
            : products.filter((p) => !key || p.auditStatus === key).length
        }}</strong>
      </button>
    </div>
    <section v-loading="loading">
      <div class="filters">
        <el-input
          v-model="query"
          clearable
          placeholder="搜索商品名称、副标题、编号"
          aria-label="搜索商品"
          ><template #prefix><Search :size="17" /></template
        ></el-input>
        <el-select
          v-model="brand"
          filterable
          clearable
          placeholder="全部品牌"
          aria-label="筛选品牌"
          ><el-option
            v-for="id in brandIds"
            :key="id"
            :value="id"
            :label="brandName(id)"
        /></el-select>
        <el-select
          v-model="category"
          filterable
          clearable
          placeholder="全部分类"
          aria-label="筛选分类"
          ><el-option
            v-for="id in categoryIds"
            :key="id"
            :value="id"
            :label="categoryName(id)"
        /></el-select>
        <el-select v-model="sort" aria-label="商品排序"
          ><el-option
            v-for="(label, key) in sorts"
            :key="key"
            :value="key"
            :label="label"
        /></el-select>
        <el-button @click="reset">重置</el-button>
      </div>
      <el-alert
        v-if="warning"
        :title="warning"
        :closable="false"
        type="warning"
      />
      <el-empty v-if="error" :description="error"
        ><el-button @click="load">重试</el-button></el-empty
      >
      <el-empty
        v-else-if="!loading && !filtered.length"
        :description="products.length ? '没有匹配的商品' : '店铺暂无商品'"
        ><el-button v-if="products.length" @click="reset">清除筛选</el-button
        ><el-button v-else type="primary" @click="editor = true"
          >发布商品</el-button
        ></el-empty
      >
      <template v-else>
        <el-table :data="rows" row-key="id" empty-text="正在加载商品">
          <el-table-column label="商品信息" min-width="216"
            ><template #default="{ row }"
              ><button class="item" @click="detail = row">
                <ProductCover :key="row.id" :product="row" /><span
                  ><b>{{ row.name }}</b
                  ><small>编号 {{ row.id }}</small></span
                >
              </button></template
            ></el-table-column
          >
          <el-table-column label="品牌 / 分类" min-width="115"
            ><template #default="{ row }"
              >{{ brandName(row.brandId)
              }}<small>{{ categoryName(row.categoryId) }}</small></template
            ></el-table-column
          >
          <el-table-column label="最低价" width="112"
            ><template #default="{ row }"
              ><strong class="price">{{
                price(row.minPrice)
              }}</strong></template
            ></el-table-column
          >
          <el-table-column label="销量" prop="salesCount" width="72" />
          <el-table-column label="审核状态" width="100"
            ><template #default="{ row }"
              ><el-tag round :type="types[row.auditStatus] || 'info'">{{
                status(row)
              }}</el-tag></template
            ></el-table-column
          >
          <el-table-column label="操作" width="78"
            ><template #default="{ row }"
              ><el-button link type="primary" @click="detail = row"
                >详情 <ChevronRight :size="15" /></el-button></template
          ></el-table-column>
        </el-table>
        <footer>
          <span>共 {{ filtered.length }} 件商品</span
          ><el-pagination
            v-model:current-page="page"
            v-model:page-size="size"
            :total="filtered.length"
            :page-sizes="[10, 20, 50]"
            :pager-count="5"
            layout="sizes, prev, pager, next"
          ></el-pagination>
        </footer>
      </template>
    </section>
    <el-drawer
      :model-value="!!detail"
      title="商品详情"
      size="min(460px,94vw)"
      @closed="detail = null"
      destroy-on-close
    >
      <template v-if="detail"
        ><ProductCover :product="detail" class="hero" />
        <h2>{{ detail.name }}</h2>
        <p>{{ detail.subtitle }}</p>
        <el-descriptions border :column="1"
          ><el-descriptions-item
            v-for="(value, label) in info"
            :key="label"
            :label="label"
            >{{ value }}</el-descriptions-item
          ></el-descriptions
        ></template
      >
    </el-drawer>
    <el-drawer v-model="editor" title="发布商品" size="min(560px,94vw)">
      <el-form :model="form" label-width="90px" style="max-width: 560px">
        <el-form-item label="名称"
          ><el-input v-model="form.name"
        /></el-form-item>
        <el-form-item label="副标题"
          ><el-input v-model="form.subtitle"
        /></el-form-item>
        <el-form-item label="分类ID"
          ><el-input v-model.number="form.categoryId"
        /></el-form-item>
        <el-form-item label="品牌">
          <el-select
            v-model="form.brandId"
            placeholder="本店品牌"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="b in brands"
              :key="b.id"
              :label="b.name"
              :value="b.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="封面">
          <el-input v-model="form.coverUrl" placeholder="URL 或本地上传" />
          <el-upload
            :show-file-list="false"
            :http-request="uploadCover"
            accept="image/*"
            style="margin-top: 8px"
          >
            <el-button size="small">上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="SKU名"
          ><el-input v-model="skuName"
        /></el-form-item>
        <el-form-item label="价格"
          ><el-input v-model="skuPrice"
        /></el-form-item>
        <el-button type="primary" :loading="publishing" @click="publish"
          >发布</el-button
        >
      </el-form>
    </el-drawer>
  </div>
</template>
<script setup>
import { computed, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Search,
  Plus,
  RefreshCw,
  Package,
  Clock,
  CheckCircle,
  AlertCircle,
  ChevronRight,
} from '@lucide/vue'
import ProductCover from '../components/ProductCover.vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams } from '../api'

const loading = ref(false)
const products = ref([])
const brands = ref([])
const skuName = ref('默认规格')
const skuPrice = ref('99')
const form = reactive({
  name: '',
  subtitle: '',
  categoryId: 1,
  brandId: null,
  coverUrl: 'https://placehold.co/400',
})

const route = useRoute(),
  router = useRouter()
const editor = ref(false),
  publishing = ref(false)
watch(
  () => route.query.action,
  (v) => {
    if (v === 'publish') {
      editor.value = true
      router.replace({ path: '/products' })
    }
  },
  { immediate: true },
)
const tabs = [
  ['', '全部商品', Package],
  ['PENDING', '待审核', Clock],
  ['APPROVED', '已通过', CheckCircle],
  ['REJECTED', '未通过', AlertCircle],
]
const types = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
const status = (p) =>
  tabs.find(([key]) => key && key === p.auditStatus)?.[1] ||
  p.auditStatus ||
  '未标注'
const price = (n) => (n == null ? '—' : '¥' + Number(n).toFixed(2))
const detail = ref(null),
  categoryMap = ref({}),
  warning = ref(''),
  error = ref('')
const query = ref(''),
  audit = ref(''),
  brand = ref(),
  category = ref(),
  sort = ref('newest'),
  page = ref(1),
  size = ref(10)
const sorts = {
  newest: '最新发布',
  sales: '销量从高到低',
  asc: '价格从低到高',
  desc: '价格从高到低',
}
const ids = (field) =>
  computed(() => [
    ...new Set(products.value.map((p) => p[field]).filter((id) => id != null)),
  ])
const brandIds = ids('brandId'),
  categoryIds = ids('categoryId')
const brandName = (id) =>
  brands.value.find((b) => b.id === id)?.name ||
  (id == null ? '未设置品牌' : '品牌 #' + id)
const categoryName = (id) =>
  categoryMap.value[id] || (id == null ? '未分类' : '分类 #' + id)
const info = computed(() => {
  const p = detail.value
  return p
    ? {
        商品编号: p.id,
        审核状态: status(p),
        品牌: brandName(p.brandId),
        分类: categoryName(p.categoryId),
        最低价: price(p.minPrice),
        销量: p.salesCount ?? '—',
        创建时间: p.createdAt?.replace('T', ' ').slice(0, 19) || '—',
      }
    : {}
})
const filtered = computed(() => {
  const term = query.value.trim().toLowerCase()
  const result = products.value.filter(
    (p) =>
      (!audit.value || audit.value === p.auditStatus) &&
      (brand.value == null || brand.value === p.brandId) &&
      (category.value == null || category.value === p.categoryId) &&
      [p.name, p.subtitle, p.id].join(' ').toLowerCase().includes(term),
  )
  if (sort.value === 'sales')
    return result.sort((a, b) => b.salesCount - a.salesCount)
  if (sort.value === 'newest')
    return result.sort(
      (a, b) =>
        String(b.createdAt || '').localeCompare(a.createdAt || '') ||
        b.id - a.id,
    )
  return result.sort(
    (a, b) => (a.minPrice - b.minPrice) * (sort.value === 'asc' ? 1 : -1),
  )
})
const rows = computed(() =>
  filtered.value.slice((page.value - 1) * size.value, page.value * size.value),
)
watch([query, audit, brand, category, sort, size], () => (page.value = 1))
function reset() {
  query.value = audit.value = ''
  brand.value = category.value = undefined
  sort.value = 'newest'
  page.value = 1
}
const controller = new AbortController()
onUnmounted(() => controller.abort())
onMounted(load)
async function allProducts() {
  const result = new Map()
  for (let page = 1; ; page++) {
    const { records, total } = await http.get('/merchant/products', {
      params: merchantShopParams({ page, size: 50 }),
      signal: controller.signal,
    })
    const before = result.size
    for (const p of records) result.set(p.id, p)
    if (result.size >= total || total == null) return [...result.values()]
    if (result.size === before) throw Error('商品列表已变化，请重新加载')
  }
}
async function load() {
  if (loading.value || controller.signal.aborted) return
  loading.value = true
  error.value = warning.value = ''
  try {
    const [list, b, c] = await Promise.allSettled([
      allProducts(),
      http.get('/merchant/brands', { params: merchantShopParams() }),
      http.get('/merchant/categories/tree'),
    ])
    brands.value = b.value || []
    const map = {}
    function visit(nodes) {
      for (const n of nodes || []) {
        map[n.id] = n.name
        visit(n.children)
      }
    }
    visit(c.value)
    categoryMap.value = map
    if (b.status === 'rejected' || c.status === 'rejected')
      warning.value = '部分品牌或分类名称加载失败，暂时显示编号'
    if (list.status === 'rejected') throw list.reason
    products.value = list.value
    page.value = Math.min(
      page.value,
      Math.max(1, Math.ceil(filtered.value.length / size.value)),
    )
  } catch (e) {
    error.value = e.message || '商品加载失败'
  } finally {
    loading.value = false
  }
}
async function uploadCover({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  const path = await http.post('/products/upload', fd, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  form.coverUrl = path.startsWith('http') ? path : path
  ElMessage.success('上传成功')
}

async function publish() {
  if (publishing.value) return
  publishing.value = true
  try {
    await http.post(
      '/merchant/products',
      {
        ...form,
        brandId: form.brandId || null,
        skus: [
          {
            skuName: skuName.value,
            price: Number(skuPrice.value),
            attrsJson: '{}',
          },
        ],
      },
      { params: merchantShopParams() },
    )
    ElMessage.success('已发布，待平台审核通过后将在商城展示')
    editor.value = false
    reset()
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    publishing.value = false
  }
}
</script>
<style scoped>
.bar,
.filters,
footer,
.item,
.summary button {
  display: flex;
  align-items: center;
  gap: 10px;
}
.bar h1 {
  font-size: 27px;
  margin: 0 auto 0 0;
}
.bar .el-button {
  margin: 0;
  height: 38px;
}
.bar svg {
  margin-right: 3px;
}
.summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin: 18px 0;
}
button:not(.el-button) {
  cursor: pointer;
  font: inherit;
  color: inherit;
}
.summary button,
section {
  background: white;
  border: 1px solid var(--hc-line);
  border-radius: 14px;
  box-shadow: var(--hc-shadow);
}
.summary button {
  padding: 19px 16px;
  font-size: 15px;
}
.summary strong {
  margin-left: auto;
  font-size: 24px;
}
.summary svg,
.price {
  color: var(--hc-primary);
}
.summary button:hover {
  border-color: var(--hc-accent);
}
.summary button[aria-pressed='true'] {
  color: white;
  background: linear-gradient(115deg, var(--hc-accent), var(--hc-primary));
  border-color: transparent;
}
.summary button[aria-pressed='true'] svg {
  color: white;
}
section {
  padding: 18px;
}
.filters {
  margin-bottom: 18px;
}
.filters .el-input {
  flex: 2;
}
.filters .el-select {
  flex: 1;
  min-width: 120px;
}
.item {
  padding: 4px 0;
  background: transparent;
  border: 0;
  text-align: left;
  width: 100%;
}
.item:hover b {
  color: var(--hc-strong);
}
.item span {
  min-width: 0;
}
.item b {
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}
small,
p {
  display: block;
  margin-top: 4px;
  color: var(--hc-muted);
}
footer {
  justify-content: space-between;
  margin-top: 20px;
  color: var(--hc-muted);
  font-size: 14px;
  flex-wrap: wrap;
}
.hero {
  width: 210px;
  margin: auto;
}
h2,
p {
  overflow-wrap: anywhere;
}
@media (max-width: 1100px) {
  .summary button {
    padding: 14px 10px;
  }
  .summary {
    gap: 8px;
  }
  .filters {
    flex-wrap: wrap;
  }
  .filters .el-input {
    min-width: 180px;
  }
  section {
    padding: 12px;
  }
}
@media (max-width: 920px) {
  .summary {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
