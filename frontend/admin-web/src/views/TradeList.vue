<template>
  <section>
    <div class="bar">
      <h1 class="page-title">{{ title }}</h1>
      <el-button :icon="RefreshCw" :loading="loading" @click="load()"
        >刷新</el-button
      >
      <slot
        name="tools"
        :status="status"
        :total="total"
        :disabled="loading || !!error"
      />
    </div>
    <el-card>
      <el-tabs :model-value="status" @tab-change="change">
        <el-tab-pane
          v-for="(label, key) in states"
          :key="key"
          :name="key"
          :label="label"
        />
      </el-tabs>
      <div class="summary">
        <component :is="icon" :size="18" />{{ states[status]
        }}<el-tag v-if="!error && !loading">{{ total }} {{ unit }}</el-tag>
        <el-input
          v-model="keyword"
          :prefix-icon="Search"
          clearable
          placeholder="在本页查找订单号"
          aria-label="在本页查找订单号"
        />
      </div>
      <el-result v-if="error" icon="warning" title="加载失败" :sub-title="error"
        ><template #extra
          ><el-button @click="load()">重试</el-button></template
        ></el-result
      >
      <el-table v-else v-loading="loading" :data="filtered" row-key="id">
        <template #empty
          ><el-empty
            :image-size="82"
            :description="keyword ? '本页没有匹配的订单号' : '暂无记录'"
            ><el-button v-if="keyword" @click="keyword = ''"
              >清空搜索</el-button
            ></el-empty
          ></template
        >
        <el-table-column label="订单号 / 创建时间" min-width="205"
          ><template #default="{ row }"
            ><strong>{{ row.orderNo }}</strong
            ><small>{{ date(row.createdAt) }}</small></template
          ></el-table-column
        >
        <el-table-column label="状态" width="106"
          ><template #default="{ row }"
            ><el-tag :type="colors[row.status] || 'info'">{{
              states[row.status] || row.status
            }}</el-tag></template
          ></el-table-column
        >
        <slot />
      </el-table>
      <el-pagination
        v-if="!error && total > size"
        :current-page="page"
        :page-size="size"
        :total="total"
        background
        layout="prev,pager,next"
        @current-change="load"
      />
    </el-card>
  </section>
</template>
<script setup>
import {
  ElButton,
  ElCard,
  ElEmpty,
  ElInput,
  ElPagination,
  ElResult,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
} from 'element-plus'
import { ref, computed, watch } from 'vue'
import { useRoute } from 'vue-router'
import { RefreshCw, Search } from '@lucide/vue'
import http from '../api'
const props = defineProps([
  'title',
  'unit',
  'states',
  'initial',
  'endpoint',
  'icon',
])
const route = useRoute()
const colors = {
  PAID: 'warning',
  PENDING: 'warning',
  APPROVED: 'success',
  COMPLETED: 'success',
  REFUNDING: 'warning',
  REJECTED: 'danger',
  SHIPPED: 'primary',
}
const page = ref(1),
  total = ref(0),
  size = 10,
  rows = ref([]),
  status = ref(props.initial),
  keyword = ref(''),
  loading = ref(false),
  error = ref('')
const filtered = computed(() =>
  rows.value.filter((r) =>
    String(r.orderNo)
      .toLowerCase()
      .includes(keyword.value.trim().toLowerCase()),
  ),
)
const date = (v) => (v ? String(v).replace('T', ' ').slice(0, 19) : '—')
let seq = 0
function change(key) {
  status.value = key
  keyword.value = ''
  load(1)
}
watch(
  () => route.query.status,
  (key) => change(Object.hasOwn(props.states, key) ? key : props.initial),
  { immediate: true },
)
async function load(next = page.value) {
  const id = ++seq
  error.value = ''
  loading.value = true
  try {
    const data = await http.get(props.endpoint, {
      params: {
        status: status.value === 'all' ? undefined : status.value,
        page: next,
        size,
      },
    })
    if (id !== seq) return
    if (next > 1 && !data.records.length)
      return load(Math.max(1, Math.min(next - 1, Math.ceil(data.total / size))))
    if (page.value !== next) keyword.value = ''
    rows.value = data.records
    total.value = data.total
    page.value = next
  } catch (e) {
    if (id === seq) error.value = e.message || '请稍后再试'
  } finally {
    if (id === seq) loading.value = false
  }
}
defineExpose({ load })
</script>
<style scoped>
.bar,
.summary {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}
.bar h1 {
  margin-right: auto;
}
.bar :deep(.el-button + .el-button) {
  margin-left: 0;
}
.summary {
  font-size: 15px;
  font-weight: 600;
}
.summary svg {
  color: var(--hc-primary);
}
.summary .el-input {
  max-width: 225px;
  margin-left: auto;
}
:deep(.cell) {
  padding-block: 5px;
  overflow-wrap: anywhere;
}
:deep(small) {
  display: block;
  color: var(--hc-muted);
  font-size: 12px;
}
.el-pagination {
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
