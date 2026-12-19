<template>
  <div>
    <header class="browse-heading">
      <h1>
        商品对比<small>已选 {{ ids.length }} / 4</small>
      </h1>
      <el-button type="primary" @click="$router.push('/categories')"
        >继续选商品</el-button
      >
    </header>
    <el-card v-loading="loading" shadow="never">
      <div class="toolbar">
        <el-button type="danger" plain :disabled="!ids.length" @click="clear"
          >清空对比栏</el-button
        >
        <el-checkbox v-model="onlyDiff" :disabled="items.length < 2"
          >只看不同项</el-checkbox
        >
      </div>
      <el-empty
        v-if="!ids.length"
        description="在商品列表或详情页选择要对比的商品"
      />
      <el-alert
        v-if="summaryText"
        type="info"
        :title="summaryText"
        show-icon
        class="ai-summary"
      >
        <template #default>
          <ul v-if="highlights.length" class="hl-list">
            <li v-for="(h, i) in highlights" :key="i">{{ h }}</li>
          </ul>
        </template>
      </el-alert>
      <div v-if="ids.length" class="compare-scroll">
        <table class="compare-table">
          <thead>
            <tr>
              <th class="label-col">对比项</th>
              <th v-for="p in items" :key="p.id" class="item-col">
                <StorePhoto class="thumb" :url="p.coverUrl" :name="p.name" />
                <p class="name">{{ p.name }}</p>
                <el-button link type="danger" size="small" @click="remove(p.id)"
                  >移除</el-button
                >
                <el-button
                  type="primary"
                  link
                  size="small"
                  @click="$router.push(`/products/${p.id}`)"
                  >去看看</el-button
                >
              </th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="row in visibleRows"
              :data-field="row.key"
              :key="row.key"
              :class="{ 'diff-row': isDiffRow(row) }"
            >
              <td class="label-col">{{ row.label }}</td>
              <td
                v-for="p in items"
                :key="p.id + row.key"
                :class="{ 'diff-cell': isDiffRow(row) }"
              >
                {{ row.value(p) }}
              </td>
            </tr>
            <tr v-if="items.length && !visibleRows.length">
              <td :colspan="items.length + 1">所选商品的对比项均相同</td>
            </tr>
          </tbody>
        </table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import StorePhoto from '../components/StorePhoto.vue'
import { computed, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'
import '../styles/browse.css'
import { clearCompare, getCompareIds, removeCompare } from '../utils/compare'

const loading = ref(false)
const ids = ref(getCompareIds())
const items = ref([])
const summaryText = ref('')
const highlights = ref([])
const onlyDiff = ref(false)
const shopNames = ref({})

async function resolveShopNames(products) {
  const missing = products.filter(
    (p) => p.shopId && !p.shopName && !shopNames.value[p.shopId],
  )
  const ids = new Set(missing.map((p) => p.shopId))
  await Promise.all(
    [...ids].map(async (id) => {
      const shop = await http.get('/products/shops/' + id).catch(() => null)
      if (shop?.name) shopNames.value[id] = shop.name
    }),
  )
}

const rows = [
  { key: 'price', label: '价格', value: (p) => `¥${p.minPrice ?? '-'}` },
  { key: 'sales', label: '销量', value: (p) => p.salesCount ?? 0 },
  { key: 'sub', label: '卖点', value: (p) => p.subtitle || '—' },
  {
    key: 'shop',
    label: '店铺',
    value: (p) =>
      p.shopName ||
      shopNames.value[p.shopId] ||
      (p.shopId ? '店铺 #' + p.shopId : '—'),
  },
  {
    key: 'sku',
    label: '规格数',
    value: (p) => (p.skus?.length ? `${p.skus.length} 种` : '—'),
  },
]

const visibleRows = computed(() =>
  onlyDiff.value && items.value.length >= 2 ? rows.filter(isDiffRow) : rows,
)
watch(
  ids,
  async (selection, _, onCleanup) => {
    let stale = false
    onCleanup(() => {
      stale = true
    })
    summaryText.value = ''
    highlights.value = []
    items.value = []
    loading.value = selection.length > 0
    if (!selection.length) return
    try {
      const list = await Promise.all(
        selection.map((id) => http.get('/products/' + id).catch(() => null)),
      )
      if (stale) return
      items.value = list.filter(Boolean)
      resolveShopNames(items.value)
      if (items.value.length !== selection.length)
        ElMessage.warning('部分商品暂时无法加载')
      if (items.value.length >= 2) {
        const summary = await http
          .get('/products/compare/summary', {
            params: { ids: items.value.map((p) => p.id).join(',') },
          })
          .catch(() => null)
        if (stale || !summary) return
        summaryText.value = summary.summaryText
        highlights.value = summary.diffHighlights || []
      }
    } finally {
      if (!stale) loading.value = false
    }
  },
  { immediate: true },
)

function remove(id) {
  removeCompare(id)
  ids.value = getCompareIds()
  ElMessage.success('已移出对比')
}

function isDiffRow(row) {
  return new Set(items.value.map(row.value)).size > 1
}

function clear() {
  clearCompare()
  ids.value = []
  items.value = []
}
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.hint {
  font-size: 13px;
  color: var(--hc-muted);
}
.compare-scroll {
  overflow-x: auto;
}
.compare-table {
  width: 100%;
  border-collapse: collapse;
  min-width: 640px;
}
.compare-table th,
.compare-table td {
  border: 1px solid #f0e6de;
  padding: 12px;
  vertical-align: top;
  font-size: 14px;
}
.label-col {
  width: 100px;
  background: #fcf8f4;
  font-weight: 600;
}
.item-col {
  min-width: 160px;
  text-align: center;
}
.ai-summary {
  margin-bottom: 16px;
}
.hl-list {
  margin: 8px 0 0;
  padding-left: 18px;
}
.diff-row .label-col {
  font-weight: 700;
}
.diff-cell {
  background: #fff5eb;
}
.compare-table td:not(.label-col) {
  text-align: center;
}
.compare-table tbody tr[data-field='price'] td:not(.label-col) {
  color: var(--hc-accent);
  font-weight: 600;
}
.compare-table .thumb {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
}
.name {
  margin: 8px 0 4px;
  font-weight: 600;
  font-size: 13px;
}
</style>
