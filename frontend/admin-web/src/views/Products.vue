<template>
  <el-card>
    <template #header>发布商品</template>
    <el-form :model="form" label-width="100px" style="max-width: 640px">
      <el-form-item label="类目ID"><el-input-number v-model="form.categoryId" :min="1" /></el-form-item>
      <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
      <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
      <el-form-item label="封面URL"><el-input v-model="form.coverUrl" /></el-form-item>
      <el-form-item label="SKU名称"><el-input v-model="form.skuName" /></el-form-item>
      <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :step="0.01" /></el-form-item>
      <el-button type="primary" @click="save">保存</el-button>
    </el-form>
    <el-divider />
    <el-table :data="list" v-loading="loading">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="subtitle" label="副标题" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const list = ref([])
const form = reactive({
  categoryId: 1,
  name: '',
  subtitle: '',
  coverUrl: 'https://placehold.co/400x400?text=New',
  skuName: '默认规格',
  price: 99
})

onMounted(load)

async function load() {
  loading.value = true
  try {
    const page = await http.get('/products', { params: { page: 1, size: 50 } })
    list.value = page.records || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function save() {
  try {
    await http.post('/products/admin/save', {
      categoryId: form.categoryId,
      name: form.name,
      subtitle: form.subtitle,
      coverUrl: form.coverUrl,
      skus: [{ skuName: form.skuName, price: form.price, attrsJson: '{}' }]
    })
    ElMessage.success('商品已保存')
    form.name = ''
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>