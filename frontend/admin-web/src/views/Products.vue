<template>
  <el-card>
    <template #header>发布商品</template>
    <el-form :model="form" label-width="100px" style="max-width: 640px">
      <el-form-item label="店铺" required>
        <el-select v-model="form.shopId" placeholder="选择店铺" style="width:100%">
          <el-option v-for="s in shops" :key="s.id" :label="`${s.name} (#${s.id})`" :value="s.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="品牌">
        <el-select v-model="form.brandId" placeholder="选择品牌（可选）" clearable style="width:100%">
          <el-option v-for="b in brands" :key="b.id" :label="b.name" :value="b.id" />
        </el-select>
      </el-form-item>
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
      <el-table-column prop="shopId" label="店铺" width="80" />
      <el-table-column prop="brandId" label="品牌" width="80" />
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
const shops = ref([])
const brands = ref([])
const form = reactive({
  shopId: 1,
  brandId: null,
  categoryId: 1,
  name: '',
  subtitle: '',
  coverUrl: 'https://placehold.co/400x400?text=New',
  skuName: '默认规格',
  price: 99
})

onMounted(async () => {
  await Promise.all([loadMeta(), load()])
})

async function loadMeta() {
  try {
    brands.value = await http.get('/products/admin/platform/brands')
    const page = await http.get('/products/shops', { params: { page: 1, size: 100 } })
    shops.value = page.records || []
    if (shops.value.length && !shops.value.some((s) => s.id === form.shopId)) {
      form.shopId = shops.value[0].id
    }
  } catch (e) {
    ElMessage.error(e.message)
  }
}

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
  if (!form.shopId) {
    ElMessage.warning('请选择店铺')
    return
  }
  if (!form.name?.trim()) {
    ElMessage.warning('请填写商品名称')
    return
  }
  try {
    await http.post('/products/admin/save', {
      categoryId: form.categoryId,
      name: form.name,
      subtitle: form.subtitle,
      coverUrl: form.coverUrl,
      shopId: form.shopId,
      brandId: form.brandId || null,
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