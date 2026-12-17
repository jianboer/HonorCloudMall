<template>
  <el-card v-loading="loading">
    <template #header>待审核商品</template>
    <el-table :data="products">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="商品" />
      <el-table-column prop="shopId" label="店铺" width="80" />
      <el-table-column prop="auditStatus" label="状态" width="100" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="audit(row.id, true)">通过</el-button>
          <el-button size="small" type="danger" @click="audit(row.id, false)">驳回</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const products = ref([])

onMounted(load)

async function load() {
  loading.value = true
  try {
    const page = await http.get('/products/admin/platform/products/pending', { params: { page: 1, size: 50 } })
    products.value = page.records || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function audit(productId, pass) {
  await http.post('/products/admin/platform/products/audit', null, { params: { productId, pass } })
  ElMessage.success(pass ? '已通过' : '已驳回')
  load()
}
</script>