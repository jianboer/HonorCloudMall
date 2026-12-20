<template>
  <section>
    <div class="bar">
      <h1 class="page-title">{{ review ? '商品审核' : '商品管理' }}</h1>
      <el-button :icon="RefreshCw" :loading="loading" @click="refresh"
        >刷新</el-button
      >
      <slot name="action" />
    </div>
    <el-card>
      <form v-if="!review" class="filters" @submit.prevent="search">
        <el-input
          v-model="filters.keyword"
          placeholder="搜索商品名称"
          aria-label="商品名称"
          :prefix-icon="Search"
          clearable
          @clear="search"
        />
        <el-select
          v-for="field in fields"
          :key="field.key"
          v-model="filters[field.key]"
          :placeholder="'全部' + field.label"
          :aria-label="field.label"
          filterable
          clearable
          @change="search"
        >
          <el-option
            v-for="item in options[field.key]"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
        <div>
          <el-button type="primary" native-type="submit">查询</el-button
          ><el-button @click="reset">重置</el-button>
        </div>
      </form>
      <div class="caption">
        <component :is="review ? ClipboardCheck : Package" :size="19" />{{
          review ? '待审核商品' : '在售商品'
        }}<el-tag v-if="!error">{{ total }} 件</el-tag>
      </div>
      <el-alert
        v-if="metaError"
        :title="metaError"
        type="warning"
        :closable="false"
      />
      <el-result
        v-if="error"
        icon="warning"
        title="商品加载失败"
        :sub-title="error"
        ><template #extra
          ><el-button @click="refresh">重试</el-button></template
        ></el-result
      >
      <el-table v-else :data="rows" v-loading="loading" row-key="id">
        <template #empty
          ><el-empty
            :image-size="84"
            :description="review ? '暂无待审核商品' : '未找到匹配的商品'"
            ><el-button
              v-if="!review && Object.keys(query).length"
              @click="reset"
              >清空筛选</el-button
            ></el-empty
          ></template
        >
        <el-table-column label="商品信息" min-width="240">
          <template #default="{ row }"
            ><div class="item">
              <el-image
                v-if="row.coverUrl && !row.coverUrl.includes('placehold.co')"
                :src="row.coverUrl"
                fit="cover"
                :preview-src-list="[row.coverUrl]"
                preview-teleported
                ><template #error><Package /></template
              ></el-image>
              <span v-else class="fallback"><Package :size="22" /></span>
              <div>
                <strong>{{ row.name }}</strong
                ><small>#{{ row.id }} {{ row.subtitle }}</small>
              </div>
            </div></template
          >
        </el-table-column>
        <el-table-column label="店铺 / 品牌" min-width="150"
          ><template #default="{ row }"
            >{{ label('shopId', row.shopId)
            }}<small>{{ label('brandId', row.brandId) }}</small></template
          ></el-table-column
        >
        <el-table-column label="类目" min-width="105"
          ><template #default="{ row }">{{
            label('categoryId', row.categoryId)
          }}</template></el-table-column
        >
        <el-table-column label="起售价" align="right" min-width="110"
          ><template #default="{ row }"
            ><strong>{{
              row.minPrice == null ? '—' : '¥' + Number(row.minPrice).toFixed(2)
            }}</strong></template
          ></el-table-column
        >
        <el-table-column
          v-if="!review"
          label="销量"
          prop="salesCount"
          align="right"
          width="86"
        />
        <el-table-column
          v-if="review"
          label="审核操作"
          width="164"
          fixed="right"
          align="center"
          ><template #default="{ row }">
            <el-button
              type="primary"
              plain
              size="small"
              :disabled="busy"
              @click="audit(row, true)"
              >通过</el-button
            >
            <el-button
              type="danger"
              plain
              size="small"
              :disabled="busy"
              @click="audit(row, false)"
              >驳回</el-button
            >
          </template></el-table-column
        >
      </el-table>
      <el-pagination
        v-if="!error && total > size"
        :current-page="page"
        :page-size="size"
        :total="total"
        layout="prev,pager,next"
        background
        @current-change="load"
      />
    </el-card>
  </section>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElEmpty,
  ElImage,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElResult,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import { onMounted, reactive, ref } from 'vue'
import { ClipboardCheck, Package, RefreshCw, Search } from '@lucide/vue'
import http from '../api'
const props = defineProps({ review: Boolean })
const fields = [
  { key: 'shopId', label: '店铺', url: '/products/shops' },
  { key: 'brandId', label: '品牌', url: '/products/admin/platform/brands' },
  { key: 'categoryId', label: '类目', url: '/products/categories' },
]
const options = reactive({ shopId: [], brandId: [], categoryId: [] })
const filters = reactive({}),
  query = ref({}),
  rows = ref([]),
  page = ref(1),
  total = ref(0),
  size = 10
const loading = ref(false),
  busy = ref(false),
  error = ref(''),
  metaError = ref('')
let request = 0
function label(key, id) {
  return (
    options[key].find((item) => item.id === id)?.name || (id ? '#' + id : '—')
  )
}
async function load(next = page.value) {
  const id = ++request
  loading.value = true
  error.value = ''
  try {
    const data = await http.get(
      props.review ? '/products/admin/platform/products/pending' : '/products',
      { params: { ...query.value, page: next, size } },
    )
    if (id !== request) return
    if (next > 1 && !data.records.length)
      return load(Math.max(1, Math.min(next - 1, Math.ceil(data.total / size))))
    page.value = next
    rows.value = data.records
    total.value = data.total
  } catch (e) {
    if (id === request) error.value = e.message || '请稍后重试'
  } finally {
    if (id === request) loading.value = false
  }
}
function search() {
  query.value = Object.fromEntries(
    Object.entries({ ...filters, keyword: filters.keyword?.trim() }).filter(
      ([, v]) => v != null && v !== '',
    ),
  )
  load(1)
}
function reset() {
  for (const key of Object.keys(filters)) delete filters[key]
  search()
}
async function refresh() {
  load()
  const results = await Promise.allSettled(
    fields.map(async ({ key, url }) => {
      if (key !== 'shopId') {
        options[key] = await http.get(url)
        return
      }
      const shops = []
      for (let page = 1; ; page++) {
        const data = await http.get(url, { params: { page, size: 100 } })
        if (!data.records.length) break
        shops.push(...data.records)
        if (shops.length >= data.total) break
      }
      options[key] = shops
    }),
  )
  const failed = fields.filter((_, i) => results[i].status === 'rejected')
  metaError.value = failed.length
    ? failed.map((f) => f.label).join('、') + '加载失败，请刷新重试'
    : ''
}
async function audit(row, pass) {
  if (busy.value) return
  busy.value = true
  const action = pass ? '通过' : '驳回'
  try {
    await ElMessageBox.confirm(
      '确认' + action + '「' + row.name + '」(#' + row.id + ') 的审核？',
      '确认' + action,
      {
        confirmButtonText: '确认' + action,
        cancelButtonText: '取消',
        type: 'warning',
      },
    )
    await http.post('/products/admin/platform/products/audit', null, {
      params: { productId: row.id, pass },
    })
    ElMessage.success('已' + action)
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '审核失败')
  } finally {
    busy.value = false
  }
}
onMounted(refresh)
defineExpose({ reset, options })
</script>
<style scoped>
.bar,
.caption,
.item,
.filters {
  display: flex;
  align-items: center;
  gap: 12px;
}
.bar,
.caption,
.filters {
  flex-wrap: wrap;
  margin-bottom: 18px;
}
.bar h1 {
  margin-right: auto;
}
.bar :deep(.el-button + .el-button) {
  margin-left: 0;
}
.filters {
  padding-bottom: 18px;
  border-bottom: 1px solid var(--hc-line);
}
.filters .el-input {
  flex: 2 1 180px;
}
.filters .el-select {
  flex: 1 1 125px;
}
.caption {
  font-weight: 600;
  margin-bottom: 12px;
  gap: 8px;
}
.caption svg {
  color: var(--hc-primary);
}
.item {
  padding: 5px 0;
  overflow-wrap: anywhere;
}
.item .el-image,
.fallback {
  flex: none;
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  background: var(--hc-soft);
  color: var(--hc-primary);
  border-radius: 9px;
}
small {
  display: block;
  color: var(--hc-muted);
  font-size: 12px;
}
.el-pagination {
  margin-top: 18px;
  justify-content: flex-end;
}
</style>
