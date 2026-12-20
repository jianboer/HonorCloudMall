<template>
  <section>
    <div class="bar">
      <h1 class="page-title">发票管理</h1>
      <el-button
        :icon="RefreshCw"
        :loading="loading"
        :disabled="busy"
        @click="load"
        >刷新</el-button
      >
    </div>
    <el-card>
      <el-tabs v-model="status" :before-leave="() => !busy">
        <el-tab-pane
          v-for="(label, key) in states"
          :key="key"
          :name="key"
          :label="label"
        />
      </el-tabs>
      <div class="bar">
        <ReceiptText :size="19" /><strong>{{ states[status] }}</strong
        ><el-tag v-if="!error && !loading">{{ filtered.length }} 张</el-tag>
        <el-input
          v-model="keyword"
          clearable
          :prefix-icon="Search"
          placeholder="搜索订单号、发票抬头或税号"
          aria-label="搜索发票"
        />
      </div>
      <el-result
        v-if="error"
        icon="warning"
        title="发票加载失败"
        :sub-title="error"
        ><template #extra
          ><el-button @click="load">重试</el-button></template
        ></el-result
      >
      <el-table
        v-else
        v-loading="loading"
        :data="filtered.slice((page - 1) * size, page * size)"
        row-key="id"
      >
        <template #empty
          ><el-empty
            :image-size="86"
            :description="keyword ? '没有匹配的发票' : '暂无发票记录'"
            ><el-button v-if="keyword" @click="keyword = ''"
              >清空搜索</el-button
            ></el-empty
          ></template
        >
        <el-table-column label="订单号 / 申请时间" min-width="205"
          ><template #default="{ row }"
            ><strong>{{ row.orderNo }}</strong
            ><small>{{ date(row.createdAt) }}</small></template
          ></el-table-column
        >
        <el-table-column label="发票抬头 / 税号" min-width="195"
          ><template #default="{ row }"
            >{{ row.title || '—'
            }}<small>{{ row.taxNo || '未填写税号' }}</small></template
          ></el-table-column
        >
        <el-table-column label="开票金额" align="right" min-width="115"
          ><template #default="{ row }"
            ><strong>{{ money(row.amount) }}</strong></template
          ></el-table-column
        >
        <el-table-column label="状态" width="106" align="center"
          ><template #default="{ row }"
            ><el-tag :type="row.status === 'ISSUED' ? 'success' : 'warning'">{{
              states[row.status] || row.status
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column label="操作 / 开具时间" min-width="167" align="right"
          ><template #default="{ row }"
            ><el-button
              v-if="row.status === 'PENDING'"
              size="small"
              type="primary"
              plain
              @click="selected = row"
              >开具发票</el-button
            ><small v-else>{{ date(row.issuedAt) }}</small></template
          ></el-table-column
        >
      </el-table>
      <el-pagination
        v-if="!error && filtered.length > size"
        v-model:current-page="page"
        background
        :page-size="size"
        :total="filtered.length"
        layout="prev,pager,next"
      />
    </el-card>
    <el-dialog
      :model-value="!!selected"
      title="核对开票信息"
      width="min(460px,92vw)"
      :close-on-click-modal="false"
      :close-on-press-escape="!busy"
      :show-close="!busy"
      @close="selected = null"
    >
      <el-descriptions v-if="selected" :column="1" border>
        <el-descriptions-item label="订单号">{{
          selected.orderNo
        }}</el-descriptions-item>
        <el-descriptions-item label="发票抬头">{{
          selected.title || '—'
        }}</el-descriptions-item>
        <el-descriptions-item label="税号">{{
          selected.taxNo || '未填写'
        }}</el-descriptions-item>
        <el-descriptions-item label="开票金额"
          ><b>{{ money(selected.amount) }}</b></el-descriptions-item
        >
      </el-descriptions>
      <template #footer
        ><el-button :disabled="busy" @click="selected = null">取消</el-button
        ><el-button :loading="busy" type="primary" @click="issue"
          >确认开具</el-button
        ></template
      >
    </el-dialog>
  </section>
</template>
<script setup>
import {
  ElButton,
  ElCard,
  ElDescriptions,
  ElDescriptionsItem,
  ElDialog,
  ElEmpty,
  ElInput,
  ElMessage,
  ElPagination,
  ElResult,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
} from 'element-plus'
import { computed, ref, watch } from 'vue'
import { ReceiptText, RefreshCw, Search } from '@lucide/vue'
import http from '../api'
const states = { PENDING: '待开具', ISSUED: '已开具', all: '全部发票' }
const status = ref('PENDING'),
  rows = ref([]),
  loading = ref(false),
  busy = ref(false),
  error = ref(''),
  selected = ref(null)
const keyword = ref(''),
  page = ref(1),
  size = 10
const date = (v) => (v ? String(v).replace('T', ' ').slice(0, 19) : '—')
const money = (v) => (v == null ? '—' : '¥' + Number(v).toFixed(2))
const filtered = computed(() =>
  rows.value.filter((r) =>
    [r.orderNo, r.title, r.taxNo]
      .join(' ')
      .toLowerCase()
      .includes(keyword.value.trim().toLowerCase()),
  ),
)
watch(keyword, () => (page.value = 1))
let seq = 0
watch(
  status,
  () => {
    page.value = 1
    rows.value = []
    keyword.value = ''
    load()
  },
  { immediate: true },
)
async function load() {
  const id = ++seq
  loading.value = true
  error.value = ''
  try {
    const data = await http.get('/trade/admin/invoices', {
      params: { status: status.value === 'all' ? undefined : status.value },
    })
    if (seq !== id) return
    rows.value = data || []
    page.value = Math.max(
      1,
      Math.min(page.value, Math.ceil(filtered.value.length / size)),
    )
  } catch (e) {
    if (seq === id) error.value = e.message || '请稍后再试'
  } finally {
    if (seq === id) loading.value = false
  }
}
async function issue() {
  if (busy.value || selected.value?.status !== 'PENDING') return
  busy.value = true
  try {
    await http.post('/trade/admin/invoices/' + selected.value.id + '/issue')
    selected.value = null
    ElMessage.success('发票已开具')
    await load()
  } catch (e) {
    ElMessage.error(e.message || '开具失败，请核对发票状态')
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.bar {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}
.bar h1 {
  margin-right: auto;
}
.bar .el-input {
  max-width: 290px;
  margin-left: auto;
}
.bar > svg,
b {
  color: var(--hc-primary);
}
small {
  display: block;
  color: var(--hc-muted);
  font-size: 12px;
}
:deep(.cell) {
  padding-block: 6px;
  overflow-wrap: anywhere;
}
:deep(.el-descriptions__content) {
  overflow-wrap: anywhere;
}
.el-pagination {
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
