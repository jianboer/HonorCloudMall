<template>
  <div v-loading="loading">
    <el-card style="margin-bottom:16px">
      <template #header>发布商品</template>
      <el-form :model="form" label-width="90px" style="max-width:560px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
        <el-form-item label="分类ID"><el-input v-model.number="form.categoryId" /></el-form-item>
        <el-form-item label="品牌">
          <el-select v-model="form.brandId" placeholder="本店品牌" clearable style="width:100%">
            <el-option v-for="b in brands" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="封面">
          <el-input v-model="form.coverUrl" placeholder="URL 或本地上传" />
          <el-upload :show-file-list="false" :http-request="uploadCover" accept="image/*" style="margin-top:8px">
            <el-button size="small">上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="SKU名"><el-input v-model="skuName" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="skuPrice" /></el-form-item>
        <el-button type="primary" @click="publish">发布</el-button>
      </el-form>
    </el-card>
    <el-card>
      <template #header>
        <span>本店商品</span>
        <span v-if="brands.length" class="brand-hint"> · 本店品牌 {{ brands.length }} 个</span>
      </template>
      <el-empty v-if="!products.length" description="当前店铺还没有商品。请确认右上角选中的是你的店；新上线的店需要管理员把店主设成你的账号。" />
      <el-table v-else :data="products">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="商品" />
        <el-table-column prop="brandId" label="品牌" width="80" />
        <el-table-column prop="minPrice" label="最低价" width="100" />
        <el-table-column prop="salesCount" label="销量" width="80" />
        <el-table-column prop="auditStatus" label="审核" width="90" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams } from '../api'

const loading = ref(false)
const products = ref([])
const brands = ref([])
const skuName = ref('默认规格')
const skuPrice = ref('99')
const form = reactive({ name: '', subtitle: '', categoryId: 1, brandId: null, coverUrl: 'https://placehold.co/400' })

onMounted(() => {
  load()
  window.addEventListener('merchant-shop-changed', load)
})
onUnmounted(() => {
  window.removeEventListener('merchant-shop-changed', load)
})

async function load() {
  loading.value = true
  try {
    const [page, brandList] = await Promise.all([
      http.get('/merchant/products', { params: merchantShopParams({ page: 1, size: 50 }) }),
      http.get('/merchant/brands', { params: merchantShopParams() })
    ])
    products.value = page.records || []
    brands.value = brandList || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function uploadCover({ file }) {
  const fd = new FormData()
  fd.append('file', file)
  const path = await http.post('/products/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
  form.coverUrl = path.startsWith('http') ? path : path
  ElMessage.success('上传成功')
}

async function publish() {
  await http.post('/merchant/products', {
    ...form,
    brandId: form.brandId || null,
    skus: [{ skuName: skuName.value, price: Number(skuPrice.value), attrsJson: '{}' }]
  }, { params: merchantShopParams() })
  ElMessage.success('已发布，待平台审核通过后将在商城展示')
  load()
}
</script>

<style scoped>
.brand-hint {
  font-size: 13px;
  color: var(--hc-muted);
  font-weight: normal;
}
</style>