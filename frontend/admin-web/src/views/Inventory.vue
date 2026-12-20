<template>
  <section>
    <h1 class="page-title">库存管理</h1>
    <el-card>
      <el-tabs v-model="tab" :before-leave="() => !busy">
        <el-tab-pane label="库存调整" name="adjust">
          <form class="tools" @submit.prevent="query">
            <label for="sku">SKU ID</label
            ><el-input
              id="sku"
              v-model.trim="skuId"
              inputmode="numeric"
              placeholder="输入规格编号"
              clearable
              :disabled="busy"
            />
            <el-button
              type="primary"
              :icon="Search"
              native-type="submit"
              :loading="busy"
              >查询</el-button
            >
          </form>
          <el-alert
            v-if="problem"
            :title="problem"
            type="error"
            :closable="false"
          />
          <template v-else-if="stock">
            <h3><Package :size="18" /> {{ name }} · #{{ stock.skuId }}</h3>
            <div class="stats">
              <div>
                可用库存<b>{{ stock.available }}</b>
              </div>
              <div>
                锁定库存<b>{{ stock.locked }}</b>
              </div>
              <div>
                调整幅度<b>{{
                  delta == null ? '—' : (delta > 0 ? '+' : '') + delta
                }}</b>
              </div>
            </div>
            <form class="tools" @submit.prevent="adjust">
              <label for="target">目标可用库存</label
              ><el-input
                id="target"
                v-model.trim="target"
                inputmode="numeric"
                :disabled="busy"
                placeholder="输入调整后的数量"
              />
              <el-button
                type="primary"
                native-type="submit"
                :disabled="!delta || busy"
                >调整库存</el-button
              >
            </form>
            <p>
              {{
                target && delta == null
                  ? '请输入 0 至 2147483647 的整数'
                  : '请填写调整后的可用总量，锁定库存保持不变。'
              }}
            </p>
          </template>
          <el-empty
            v-else
            :image-size="88"
            description="查询 SKU 后可调整库存，也可从低库存明细选择商品"
          />
        </el-tab-pane>
        <el-tab-pane label="低库存明细" name="low">
          <el-form inline style="margin-bottom: 12px">
            <el-form-item label="可用库存低于">
              <el-input-number
                v-model="threshold"
                :min="1"
                :max="999"
                :precision="0"
                @change="loadLowStock"
              />
            </el-form-item>
            <el-button type="primary" plain @click="loadLowStock"
              >刷新</el-button
            >
          </el-form>
          <el-alert
            v-if="lowError"
            :title="lowError"
            type="error"
            :closable="false"
          /><el-table
            v-else
            v-loading="lowLoading"
            :data="lowRows"
            empty-text="暂无低于阈值的 SKU"
          >
            <el-table-column prop="skuId" label="SKU ID" width="100" />
            <el-table-column prop="available" label="可用库存"
              ><template #default="{ row }"
                ><el-tag :type="row.available > 0 ? 'warning' : 'danger'"
                  >{{ row.available }} 件</el-tag
                ></template
              ></el-table-column
            >
            <el-table-column prop="locked" label="锁定库存" />
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button
                  size="small"
                  type="primary"
                  link
                  @click="openAdjust(row)"
                  >去补货</el-button
                >
              </template>
            </el-table-column>
          </el-table>
          <p v-if="!lowError && !lowLoading">
            显示 {{ lowRows.length }} 条，最多显示 200 条
          </p>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </section>
</template>

<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElMessage,
  ElMessageBox,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
} from 'element-plus'
import { Package, Search } from '@lucide/vue'
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api'

const route = useRoute()
const tab = ref(route.query.tab === 'low' ? 'low' : 'adjust')
const skuId = ref(''),
  target = ref(''),
  name = ref(''),
  busy = ref(false),
  problem = ref(''),
  lowError = ref('')
const delta = computed(() =>
  stock.value &&
  /^\d+$/.test(target.value) &&
  Number(target.value) <= 2147483647
    ? Number(target.value) - stock.value.available
    : null,
)
watch(
  skuId,
  () => {
    stock.value = null
    target.value = ''
    problem.value = ''
  },
  { flush: 'sync' },
)
watch(
  () => route.query.tab,
  (t) => (tab.value = t === 'low' ? 'low' : 'adjust'),
)
const stock = ref(null)
const threshold = ref(10)
const lowRows = ref([])
const lowLoading = ref(false)

watch(tab, (name) => {
  if (name === 'low') loadLowStock()
})

onMounted(() => {
  if (tab.value === 'low') loadLowStock()
})

async function query() {
  if (busy.value) return
  stock.value = null
  target.value = ''
  problem.value = ''
  const id = Number(skuId.value)
  if (!/^[1-9]\d*$/.test(skuId.value) || !Number.isSafeInteger(id)) {
    problem.value = '请输入有效的 SKU ID'
    return
  }
  busy.value = true
  try {
    // 库存查询可能初始化记录，先验证商品规格。
    const item = await http.get('/products/skus/' + id)
    if (!item) throw Error('SKU 不存在')
    name.value = item.skuName || '商品规格'
    stock.value = await http.get('/inventory/' + id)
  } catch (e) {
    problem.value = e.message
  } finally {
    busy.value = false
  }
}
async function adjust() {
  if (!delta.value || busy.value) return
  busy.value = true
  const { skuId: id, available } = stock.value
  const next = Number(target.value)
  try {
    await ElMessageBox.confirm(
      'SKU #' +
        id +
        ' 的可用库存将从 ' +
        available +
        ' 件调整为 ' +
        next +
        ' 件。',
      '确认调整库存',
      {
        type: 'warning',
        confirmButtonText: '确认调整',
        cancelButtonText: '取消',
      },
    )
    const latest = await http.get('/inventory/' + id)
    if (
      latest.available !== available ||
      latest.locked !== stock.value.locked
    ) {
      stock.value = latest
      target.value = ''
      ElMessage.warning('库存已变化，请核对后重新填写')
      return
    }
    await http.post('/inventory/admin/adjust', { skuId: id, available: next })
    ElMessage.success('库存已更新')
    busy.value = false
    await query()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
let seq = 0
async function loadLowStock() {
  const id = ++seq
  lowLoading.value = true
  lowError.value = ''
  try {
    if (!Number.isInteger(threshold.value)) throw Error('请填写库存阈值')
    const data = await http.get('/inventory/admin/low-stock', {
      params: { threshold: threshold.value, limit: 200 },
    })
    if (id === seq) lowRows.value = data
  } catch (e) {
    if (id === seq) lowError.value = e.message
  } finally {
    if (id === seq) lowLoading.value = false
  }
}
async function openAdjust(row) {
  skuId.value = String(row.skuId)
  tab.value = 'adjust'
  await nextTick()
  query()
}
</script>
<style scoped>
h1 {
  margin-bottom: 18px;
}
.tools,
h3,
.stats {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin: 12px 0 22px;
  font-size: 14px;
}
.tools .el-input {
  width: 210px;
}
.stats > div {
  flex: 1;
  padding: 20px;
  background: var(--hc-bg);
  border-radius: 12px;
  color: var(--hc-muted);
}
.stats b {
  display: block;
  font-size: 26px;
  margin-top: 8px;
  color: var(--hc-text);
}
.stats > div:last-child {
  background: var(--hc-soft);
}
.stats > div:last-child b,
h3 svg {
  color: var(--hc-primary);
}
p {
  font-size: 13px;
  color: var(--hc-muted);
}
</style>
