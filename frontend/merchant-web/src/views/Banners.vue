<template>
  <el-card v-loading="loading">
    <template #header>店铺轮播</template>
    <el-form :model="form" label-width="80px" style="max-width:520px;margin-bottom:16px">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="图片URL"><el-input v-model="form.imageUrl" /></el-form-item>
      <el-form-item label="链接"><el-input v-model="form.linkUrl" /></el-form-item>
      <el-button type="primary" @click="add">新增轮播</el-button>
    </el-form>
    <el-table :data="banners">
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="imageUrl" label="图片" show-overflow-tooltip />
      <el-table-column prop="sortOrder" label="排序" width="80" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams } from '../api'

const loading = ref(false)
const banners = ref([])
const form = reactive({ title: '', imageUrl: 'https://placehold.co/800x220', linkUrl: '/' })

onMounted(() => {
  load()
  window.addEventListener('merchant-shop-changed', load)
})
onUnmounted(() => window.removeEventListener('merchant-shop-changed', load))

async function load() {
  loading.value = true
  try {
    banners.value = await http.get('/merchant/banners', { params: merchantShopParams() })
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function add() {
  await http.post('/merchant/banners', form, { params: merchantShopParams() })
  form.title = ''
  ElMessage.success('已添加')
  load()
}
</script>