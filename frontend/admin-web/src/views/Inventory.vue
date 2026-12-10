<template>
  <el-card>
    <el-tabs v-model="tab">
      <el-tab-pane label="库存调整" name="adjust">
        <el-form inline>
          <el-form-item label="SKU ID"><el-input-number v-model="skuId" :min="1" /></el-form-item>
          <el-form-item label="可用库存"><el-input-number v-model="available" :min="0" /></el-form-item>
          <el-button type="primary" @click="adjust">调整</el-button>
          <el-button @click="query">查询</el-button>
        </el-form>
        <el-descriptions v-if="stock" :column="2" border style="margin-top: 16px">
          <el-descriptions-item label="sku_id">{{ stock.skuId }}</el-descriptions-item>
          <el-descriptions-item label="可用">{{ stock.available }}</el-descriptions-item>
          <el-descriptions-item label="锁定">{{ stock.locked }}</el-descriptions-item>
        </el-descriptions>
      </el-tab-pane>
      <el-tab-pane label="低库存明细" name="low">
        <el-form inline style="margin-bottom:12px">
          <el-form-item label="阈值（可用 &lt;）">
            <el-input-number v-model="threshold" :min="1" :max="999" @change="loadLowStock" />
          </el-form-item>
          <el-button type="primary" plain @click="loadLowStock">刷新</el-button>
        </el-form>
        <el-table v-loading="lowLoading" :data="lowRows" size="small">
          <el-table-column prop="skuId" label="SKU ID" width="100" />
          <el-table-column prop="available" label="可用库存" width="120" />
          <el-table-column prop="locked" label="锁定" width="100" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="openAdjust(row)">去补货</el-button>
            </template>
          </el-table-column>
        </el-table>
        <p v-if="!lowLoading && lowRows.length === 0" style="color:#909399;margin-top:12px">暂无低于阈值的 SKU</p>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const route = useRoute()
const tab = ref(route.query.tab === 'low' ? 'low' : 'adjust')
const skuId = ref(1)
const available = ref(100)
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
  try {
    stock.value = await http.get(`/inventory/${skuId.value}`)
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function adjust() {
  try {
    await http.post('/inventory/admin/adjust', { skuId: skuId.value, available: available.value })
    ElMessage.success('库存已更新')
    query()
    if (tab.value === 'low') loadLowStock()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function loadLowStock() {
  lowLoading.value = true
  try {
    lowRows.value = await http.get('/inventory/admin/low-stock', {
      params: { threshold: threshold.value, limit: 100 }
    })
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    lowLoading.value = false
  }
}

function openAdjust(row) {
  tab.value = 'adjust'
  skuId.value = row.skuId
  available.value = Math.max(row.available, 0) + 50
  query()
}
</script>