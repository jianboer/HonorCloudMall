<template>
  <div v-loading="loading">
    <el-tabs>
      <el-tab-pane label="品牌">
        <el-form inline>
          <el-input v-model="brandName" placeholder="品牌名" style="width:200px" />
          <el-button type="primary" @click="addBrand">新增品牌</el-button>
        </el-form>
        <el-table :data="brands" style="margin-top:12px">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="名称" />
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="店铺">
        <el-form label-width="80px" style="max-width:480px">
          <el-form-item label="名称"><el-input v-model="shopForm.name" /></el-form-item>
          <el-form-item label="店主UID"><el-input v-model="shopForm.ownerUserId" /></el-form-item>
          <el-form-item label="简介"><el-input v-model="shopForm.intro" type="textarea" /></el-form-item>
          <el-button type="primary" @click="addShop">创建店铺</el-button>
        </el-form>
        <el-table :data="shops" style="margin-top:16px">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="店铺" />
          <el-table-column prop="ownerUserId" label="店主" width="100" />
          <el-table-column prop="status" label="状态" width="80" />
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button size="small" @click="auditShop(row.id, 1)">上线</el-button>
              <el-button size="small" type="danger" @click="auditShop(row.id, 0)">下线</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="分类树">
        <el-button type="primary" @click="loadTree">刷新</el-button>
        <el-tree :data="categoryTree" :props="{ label: 'name', children: 'children' }" style="margin:12px 0" />
        <el-form inline>
          <el-input v-model="catName" placeholder="分类名" />
          <el-input-number v-model="catParentId" :min="0" placeholder="父ID" />
          <el-button type="primary" @click="addCategory">新增分类</el-button>
        </el-form>
      </el-tab-pane>
      <el-tab-pane label="搜索索引">
        <p style="margin:0 0 12px;color:var(--hc-muted)">对标 mall-search：从商品库全量导入至 search-service（ADMIN）。</p>
        <el-button type="primary" @click="rebuildSearch">重建搜索索引</el-button>
      </el-tab-pane>
      <el-tab-pane label="平台热搜">
        <el-input v-model="hotKw" placeholder="关键词" style="width:200px" />
        <el-button type="primary" @click="addHot">添加</el-button>
      </el-tab-pane>
      <el-tab-pane label="规格属性">
        <el-input v-model="attrName" placeholder="属性名" style="width:160px;margin-right:8px" />
        <el-input v-model="attrValues" placeholder="值，逗号分隔" style="width:240px" />
        <el-button type="primary" @click="addAttr">新增</el-button>
        <el-table :data="attrs" style="margin-top:12px">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="属性" />
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const brands = ref([])
const shops = ref([])
const attrs = ref([])
const brandName = ref('')
const hotKw = ref('')
const attrName = ref('')
const attrValues = ref('')
const shopForm = reactive({ name: '', ownerUserId: '', intro: '' })
const categoryTree = ref([])
const catName = ref('')
const catParentId = ref(0)

onMounted(loadAll)

async function loadAll() {
  loading.value = true
  try {
    brands.value = await http.get('/products/admin/platform/brands')
    attrs.value = await http.get('/products/admin/platform/attrs')
    const page = await http.get('/products/shops', { params: { page: 1, size: 50 } })
    shops.value = page.records || []
    await loadTree()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function rebuildSearch() {
  const n = await http.post('/search/admin/import-all')
  ElMessage.success(`已导入 ${n} 条商品索引`)
}

async function addBrand() {
  await http.post('/products/admin/platform/brands', null, { params: { name: brandName.value } })
  brandName.value = ''
  loadAll()
}

async function addShop() {
  await http.post('/products/admin/platform/shops', {
    name: shopForm.name,
    ownerUserId: Number(shopForm.ownerUserId),
    intro: shopForm.intro,
    status: 1
  })
  ElMessage.success('已创建')
  loadAll()
}

async function auditShop(id, status) {
  await http.post('/products/admin/platform/shops/audit', null, { params: { shopId: id, status } })
  loadAll()
}

async function addHot() {
  await http.post('/products/admin/platform/hot-keywords', null, { params: { keyword: hotKw.value } })
  hotKw.value = ''
  ElMessage.success('已添加')
}

async function loadTree() {
  categoryTree.value = await http.get('/products/admin/platform/categories/tree')
}

async function addCategory() {
  await http.post('/products/admin/platform/categories', {
    name: catName.value,
    parentId: catParentId.value,
    sortOrder: 0
  })
  catName.value = ''
  loadTree()
}

async function addAttr() {
  const values = attrValues.value.split(',').map((s) => s.trim()).filter(Boolean)
  await http.post('/products/admin/platform/attrs', { name: attrName.value, values })
  attrName.value = ''
  attrValues.value = ''
  loadAll()
}
</script>