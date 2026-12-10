<template>
  <div>
    <PageHeader title="商品对比" subtitle="最多 4 款 · 参数并排查看（淘宝/京东对比篮）" />
    <el-card v-loading="loading" shadow="never">
      <div class="toolbar">
        <el-button type="danger" plain :disabled="!ids.length" @click="clear">清空对比栏</el-button>
        <span class="hint">已选 {{ ids.length }} / 4</span>
      </div>
      <el-empty v-if="!ids.length" description="在商品详情页点击「加入对比」" />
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
                <img :src="p.coverUrl" alt="" class="thumb" />
                <p class="name">{{ p.name }}</p>
                <el-button link type="danger" size="small" @click="remove(p.id)">移除</el-button>
                <el-button type="primary" link size="small" @click="$router.push(`/products/${p.id}`)">去看看</el-button>
              </th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.key" :class="{ 'diff-row': isDiffRow(row.key) }">
              <td class="label-col">{{ row.label }}</td>
              <td v-for="p in items" :key="p.id + row.key" :class="{ 'diff-cell': isDiffRow(row.key) }">{{ row.value(p) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import { clearCompare, getCompareIds, removeCompare } from '../utils/compare'

const loading = ref(false)
const ids = ref(getCompareIds())
const items = ref([])
const summaryText = ref('')
const highlights = ref([])
const diffKeys = ref([])

const rows = [
  { key: 'price', label: '价格', value: (p) => `¥${p.minPrice ?? '-'}` },
  { key: 'sales', label: '销量', value: (p) => p.salesCount ?? 0 },
  { key: 'sub', label: '卖点', value: (p) => p.subtitle || '—' },
  { key: 'shop', label: '店铺', value: (p) => p.shopName || p.shopId || '—' },
  {
    key: 'sku',
    label: '规格数',
    value: (p) => (p.skus?.length ? `${p.skus.length} 个 SKU` : '—')
  }
]

onMounted(load)

watch(ids, load, { deep: true })

async function load() {
  ids.value = getCompareIds()
  if (!ids.value.length) {
    items.value = []
    return
  }
  loading.value = true
  try {
    const list = await Promise.all(
      ids.value.map((id) => http.get(`/products/${id}`).catch(() => null))
    )
    items.value = list.filter(Boolean)
    summaryText.value = ''
    highlights.value = []
    diffKeys.value = []
    if (items.value.length >= 2) {
      try {
        const s = await http.get('/products/compare/summary', { params: { ids: ids.value.join(',') } })
        summaryText.value = s.summaryText
        highlights.value = s.diffHighlights || []
        diffKeys.value = ['price', 'sales', 'sub']
      } catch { /* ignore */ }
    }
  } finally {
    loading.value = false
  }
}

function remove(id) {
  removeCompare(id)
  ids.value = getCompareIds()
  ElMessage.success('已移出对比')
}

function isDiffRow(key) {
  return diffKeys.value.includes(key)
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
  border: 1px solid #e2e8f0;
  padding: 12px;
  vertical-align: top;
  font-size: 14px;
}
.label-col {
  width: 100px;
  background: #f8fafc;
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
  background: #fffbeb;
}
.thumb {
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