<template>
  <el-card>
    <template #header>库存调整</template>
    <el-form inline>
      <el-form-item label="SKU ID"><el-input-number v-model="skuId" :min="1" /></el-form-item>
      <el-form-item label="可用库存"><el-input-number v-model="available" :min="0" /></el-form-item>
      <el-button type="primary" @click="adjust">调整</el-button>
      <el-button @click="query">查询</el-button>
    </el-form>
    <el-descriptions v-if="stock" :column="2" border style="margin-top: 16px">
      <el-descriptions-item label="SKU">{{ stock.skuId }}</el-descriptions-item>
      <el-descriptions-item label="可用">{{ stock.available }}</el-descriptions-item>
      <el-descriptions-item label="锁定">{{ stock.locked }}</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const skuId = ref(1)
const available = ref(100)
const stock = ref(null)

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
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>