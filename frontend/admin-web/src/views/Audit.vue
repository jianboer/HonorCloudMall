<template>
  <section>
    <header class="page-bar">
      <div>
        <h1 class="page-title">操作审计</h1>
        <div class="hint">
          网关审计范围为路径包含 /admin/ 且返回 2xx 的 POST、PUT 和 DELETE
          请求。
        </div>
      </div>
      <el-button :icon="RefreshCw" :loading="loading" @click="load"
        >刷新</el-button
      >
    </header>
    <el-card>
      <div class="tools">
        <el-input
          v-model="keyword"
          clearable
          :prefix-icon="Search"
          placeholder="搜索操作人、路径、动作或 ID"
          aria-label="搜索审计记录"
        />
        <el-select
          v-model="method"
          placeholder="全部方法"
          aria-label="请求方法"
        >
          <el-option value="" label="全部方法" />
          <el-option
            v-for="item in methods"
            :key="item"
            :value="item"
            :label="item"
          />
        </el-select>
        <el-select v-model="limit" aria-label="查询范围">
          <el-option
            v-for="n in [50, 100, 200]"
            :key="n"
            :value="n"
            :label="'最近 ' + n + ' 条'"
          />
        </el-select>
        <el-button @click="reset">重置</el-button>
      </div>
      <div class="caption">
        <ScrollText :size="18" />审计记录<el-tag v-if="!loading && !error"
          >{{ filtered.length }} 条</el-tag
        ><span v-if="!error && !loading" class="hint"
          >已加载 {{ rows.length }} 条，按记录编号倒序排列</span
        >
      </div>
      <el-result
        v-if="error"
        icon="warning"
        title="审计记录加载失败"
        :sub-title="error"
        ><template #extra
          ><el-button @click="load">重试</el-button></template
        ></el-result
      >
      <el-table v-else v-loading="loading" :data="visible" row-key="id">
        <template #empty
          ><el-empty
            :image-size="86"
            :description="rows.length ? '没有匹配的记录' : '暂无审计记录'"
            ><el-button v-if="rows.length" @click="clearFilters"
              >清空筛选</el-button
            ></el-empty
          ></template
        >
        <el-table-column label="操作人" min-width="125"
          ><template #default="{ row }"
            ><strong>{{ row.operatorName || '—' }}</strong
            ><small v-if="row.operatorId != null"
              >用户 #{{ row.operatorId }}</small
            ></template
          ></el-table-column
        >
        <el-table-column label="方法" width="104"
          ><template #default="{ row }"
            ><el-tag :type="colors[row.method] || 'info'">{{
              row.method
            }}</el-tag></template
          ></el-table-column
        >
        <el-table-column label="请求路径 / 动作" min-width="255"
          ><template #default="{ row }"
            ><span class="path">{{ row.path }}</span
            ><small>{{ row.action }}</small></template
          ></el-table-column
        >
        <el-table-column label="时间 / 记录编号" width="185"
          ><template #default="{ row }"
            >{{ date(row.createdAt) }}<small>#{{ row.id }}</small></template
          ></el-table-column
        >
        <el-table-column label="操作" width="86" align="right"
          ><template #default="{ row }"
            ><el-button link type="primary" @click="selected = row"
              >详情</el-button
            ></template
          ></el-table-column
        >
      </el-table>
      <el-pagination
        v-if="!error && filtered.length > size"
        v-model:current-page="page"
        background
        layout="prev,pager,next"
        :page-size="size"
        :total="filtered.length"
      />
    </el-card>
    <el-drawer
      :model-value="!!selected"
      @close="selected = null"
      title="审计详情"
      size="min(470px,100vw)"
    >
      <template v-if="selected">
        <div class="record-head">
          <ScrollText :size="20" /><strong>记录 #{{ selected.id }}</strong
          ><el-tag :type="colors[selected.method] || 'info'">{{
            selected.method
          }}</el-tag>
        </div>
        <dl>
          <dt>操作人</dt>
          <dd>
            {{ selected.operatorName || '—' }}
            <span v-if="selected.operatorId != null"
              >(#{{ selected.operatorId }})</span
            >
          </dd>
          <dt>记录时间</dt>
          <dd>{{ date(selected.createdAt) }}</dd>
          <dt>请求路径</dt>
          <dd>{{ selected.path }}</dd>
          <dt>操作动作</dt>
          <dd>{{ selected.action || '—' }}</dd>
          <dt v-if="selected.resource">关联资源</dt>
          <dd v-if="selected.resource">{{ selected.resource }}</dd>
        </dl>
        <template v-if="selected.detail"
          ><h3>记录详情</h3>
          <pre>{{ selected.detail }}</pre>
        </template>
        <p class="hint">
          网关收到 2xx 响应后记录请求。具体业务结果请在对应页面核对。
        </p>
      </template>
    </el-drawer>
  </section>
</template>
<script setup>
import {
  ElButton,
  ElCard,
  ElDrawer,
  ElEmpty,
  ElInput,
  ElOption,
  ElPagination,
  ElResult,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import { computed, ref, watch } from 'vue'
import { ScrollText, RefreshCw, Search } from '@lucide/vue'
import http from '../api'
const rows = ref([]),
  loading = ref(false),
  error = ref(''),
  selected = ref(null)
const keyword = ref(''),
  method = ref(''),
  limit = ref(100),
  page = ref(1),
  size = 10
const colors = { POST: 'primary', PUT: 'warning', DELETE: 'danger' }
const methods = Object.keys(colors)
const date = (v) => (v ? String(v).replace('T', ' ').slice(0, 19) : '—')
const filtered = computed(() => {
  const q = keyword.value.trim().toLowerCase()
  return rows.value.filter(
    (r) =>
      (!method.value || r.method === method.value) &&
      [
        r.operatorName,
        r.path,
        r.action,
        '#' + r.id,
        r.operatorId == null ? '' : '#' + r.operatorId,
      ]
        .join(' ')
        .toLowerCase()
        .includes(q),
  )
})
const visible = computed(() =>
  filtered.value.slice((page.value - 1) * size, page.value * size),
)
function clearFilters() {
  method.value = ''
  keyword.value = ''
  page.value = 1
}
function reset() {
  clearFilters()
  limit.value = 100
}
watch([keyword, method], () => (page.value = 1))
let seq = 0
watch(
  limit,
  () => {
    page.value = 1
    rows.value = []
    load()
  },
  { immediate: true },
)
async function load() {
  const id = ++seq
  loading.value = true
  error.value = ''
  try {
    const data = await http.get('/users/admin/audit-logs', {
      params: { limit: limit.value },
    })
    if (id !== seq) return
    rows.value = data || []
    page.value = Math.max(
      1,
      Math.min(page.value, Math.ceil(filtered.value.length / size)),
    )
  } catch (e) {
    if (id === seq) error.value = e.message || '请稍后重试'
  } finally {
    if (id === seq) loading.value = false
  }
}
</script>
<style scoped src="../styles/system.css"></style>
<style scoped>
.path {
  display: block;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
</style>
