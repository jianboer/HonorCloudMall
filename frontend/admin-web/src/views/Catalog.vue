<template>
  <div v-loading="loading">
    <el-tabs>
      <el-tab-pane label="品牌">
        <el-form inline class="brand-form">
          <el-input v-model="brandName" placeholder="品牌名" style="width:160px" />
          <el-select v-model="brandShopId" placeholder="所属店铺" clearable style="width:200px;margin-left:8px">
            <el-option label="平台通用" :value="null" />
            <el-option v-for="s in shops" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
          <el-button type="primary" style="margin-left:8px" @click="addBrand">新增品牌</el-button>
        </el-form>
        <el-table :data="brands" style="margin-top:12px">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="名称" />
          <el-table-column label="店铺" width="120">
            <template #default="{ row }">{{ shopLabel(row.shopId) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button link type="primary" @click="openEditBrand(row)">编辑</el-button>
              <el-button link type="danger" @click="removeBrand(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="店铺">
        <p class="shop-hint">
          店主必须选商家账号（无账号时先到侧栏「用户管理」创建商家）。上线后，该店主登录商家中心即可切换店铺并管理商品。
        </p>
        <el-form label-width="80px" style="max-width:480px">
          <el-form-item label="名称"><el-input v-model="shopForm.name" /></el-form-item>
          <el-form-item label="店主" required>
            <el-select v-model="shopForm.ownerUserId" placeholder="选择商家账号" filterable style="width:100%">
              <el-option
                v-for="u in merchantUsers"
                :key="u.id"
                :label="`${u.username}（#${u.id}）`"
                :value="u.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="简介"><el-input v-model="shopForm.intro" type="textarea" /></el-form-item>
          <el-button type="primary" @click="addShop">创建店铺</el-button>
        </el-form>
        <el-table :data="shops" style="margin-top:16px">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="店铺" />
          <el-table-column label="店主" min-width="140">
            <template #default="{ row }">{{ ownerLabel(row.ownerUserId) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '已上线' : '已下线' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="240">
            <template #default="{ row }">
              <el-button size="small" @click="openBindOwner(row)">改店主</el-button>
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
      <el-tab-pane label="优选专区">
        <p style="margin:0 0 12px;color:var(--hc-muted)">首页「优选专区」模块，对标 macrozheng/mall。</p>
        <el-table :data="prefAreas" size="small" style="margin-bottom:12px">
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="subtitle" label="副标题" show-overflow-tooltip />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">{{ row.status === 1 ? '启用' : '停用' }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button link type="danger" @click="removePref(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-form label-width="90px" style="max-width:520px">
          <el-form-item label="名称"><el-input v-model="prefForm.name" /></el-form-item>
          <el-form-item label="副标题"><el-input v-model="prefForm.subtitle" /></el-form-item>
          <el-form-item label="封面图"><el-input v-model="prefForm.imageUrl" placeholder="https://..." /></el-form-item>
          <el-form-item label="商品 ID">
            <el-input v-model="prefProductIds" placeholder="逗号分隔，如 1,2,3" />
          </el-form-item>
          <el-button type="primary" @click="savePref">保存专区</el-button>
        </el-form>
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

    <el-dialog v-model="ownerEditVisible" title="绑定店主" width="420px">
      <p style="margin-top:0">店铺「{{ ownerEdit.name }}」绑定后，该商家登录即可在右上角切换到这家店。</p>
      <el-select v-model="ownerEdit.ownerUserId" placeholder="选择商家账号" filterable style="width:100%">
        <el-option
          v-for="u in merchantUsers"
          :key="u.id"
          :label="`${u.username}（#${u.id}）`"
          :value="u.id"
        />
      </el-select>
      <template #footer>
        <el-button @click="ownerEditVisible = false">取消</el-button>
        <el-button type="primary" @click="saveOwner">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="brandEditVisible" title="编辑品牌" width="400px">
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="brandEdit.name" /></el-form-item>
        <el-form-item label="店铺">
          <el-select v-model="brandEdit.shopId" clearable style="width:100%">
            <el-option label="平台通用" :value="null" />
            <el-option v-for="s in shops" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="brandEditVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBrandEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'

const loading = ref(false)
const brands = ref([])
const shops = ref([])
const attrs = ref([])
const brandName = ref('')
const brandShopId = ref(null)
const hotKw = ref('')
const attrName = ref('')
const attrValues = ref('')
const shopForm = reactive({ name: '', ownerUserId: null, intro: '' })
const merchantUsers = ref([])
const ownerEditVisible = ref(false)
const ownerEdit = reactive({ id: null, name: '', ownerUserId: null })
const categoryTree = ref([])
const catName = ref('')
const catParentId = ref(0)
const brandEditVisible = ref(false)
const brandEdit = reactive({ id: null, name: '', shopId: null })
const prefAreas = ref([])
const prefForm = reactive({ name: '', subtitle: '', imageUrl: '' })
const prefProductIds = ref('1,2')

onMounted(loadAll)

function shopLabel(shopId) {
  if (shopId == null) return '平台通用'
  const s = shops.value.find((x) => x.id === shopId)
  return s ? s.name : `#${shopId}`
}

function ownerLabel(userId) {
  if (userId == null) return '未绑定'
  const u = merchantUsers.value.find((x) => Number(x.id) === Number(userId))
  return u ? `${u.username}（#${u.id}）` : `#${userId}`
}

async function loadAll() {
  loading.value = true
  try {
    brands.value = await http.get('/products/admin/platform/brands')
    attrs.value = await http.get('/products/admin/platform/attrs')
    shops.value = await http.get('/products/admin/platform/shops') || []
    try {
      const users = await http.get('/users/admin/list')
      merchantUsers.value = (users || []).filter((u) => u.role === 'MERCHANT' || u.role === 'ADMIN')
    } catch {
      merchantUsers.value = []
    }
    await loadTree()
    try {
      prefAreas.value = await http.get('/home/preference-areas/admin')
    } catch {
      prefAreas.value = []
    }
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
  if (!brandName.value?.trim()) {
    ElMessage.warning('品牌名称不能为空')
    return
  }
  try {
    await http.post('/products/admin/platform/brands', {
      name: brandName.value.trim(),
      shopId: brandShopId.value
    })
    brandName.value = ''
    brandShopId.value = null
    ElMessage.success('已创建')
    loadAll()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

function openEditBrand(row) {
  brandEdit.id = row.id
  brandEdit.name = row.name
  brandEdit.shopId = row.shopId ?? null
  brandEditVisible.value = true
}

async function saveBrandEdit() {
  if (!brandEdit.name?.trim()) {
    ElMessage.warning('品牌名称不能为空')
    return
  }
  try {
    await http.post(`/products/admin/platform/brands/update?id=${brandEdit.id}`, {
      name: brandEdit.name.trim(),
      shopId: brandEdit.shopId
    })
    brandEditVisible.value = false
    ElMessage.success('已更新')
    loadAll()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function removeBrand(row) {
  try {
    await ElMessageBox.confirm(`确定删除品牌「${row.name}」？`, '提示', { type: 'warning' })
    await http.delete('/products/admin/platform/brands', { params: { id: row.id } })
    ElMessage.success('已删除')
    loadAll()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || String(e))
  }
}

async function addShop() {
  if (!shopForm.name?.trim()) {
    ElMessage.warning('请填写店铺名称')
    return
  }
  if (!shopForm.ownerUserId) {
    ElMessage.warning('请选择店主，否则商家端切换栏看不到这家店')
    return
  }
  await http.post('/products/admin/platform/shops', {
    name: shopForm.name.trim(),
    ownerUserId: shopForm.ownerUserId,
    intro: shopForm.intro,
    status: 1
  })
  shopForm.name = ''
  shopForm.intro = ''
  ElMessage.success('已创建并上线，店主登录商家中心即可看到')
  loadAll()
}

function openBindOwner(row) {
  ownerEdit.id = row.id
  ownerEdit.name = row.name
  ownerEdit.ownerUserId = row.ownerUserId ?? null
  ownerEditVisible.value = true
}

async function saveOwner() {
  if (!ownerEdit.ownerUserId) {
    ElMessage.warning('请选择店主')
    return
  }
  await http.post(`/products/admin/platform/shops/update?id=${ownerEdit.id}`, {
    ownerUserId: ownerEdit.ownerUserId
  })
  ownerEditVisible.value = false
  ElMessage.success('店主已更新，请让该商家刷新商家中心')
  loadAll()
}

async function auditShop(id, status) {
  const shop = shops.value.find((s) => s.id === id)
  if (status === 1 && (shop?.ownerUserId == null || shop.ownerUserId <= 0)) {
    ElMessage.warning('请先「改店主」绑定商家账号，再上线；否则商家端选择栏看不到该店')
    openBindOwner(shop || { id, name: `#${id}`, ownerUserId: null })
    return
  }
  try {
    await http.post('/products/admin/platform/shops/audit', null, { params: { shopId: id, status } })
    ElMessage.success(status === 1 ? '已上线' : '已下线')
    loadAll()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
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

async function savePref() {
  const productIds = prefProductIds.value
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
    .map((n) => Number(n))
  await http.post('/home/preference-areas/admin', {
    name: prefForm.name,
    subtitle: prefForm.subtitle,
    imageUrl: prefForm.imageUrl,
    productIds
  })
  ElMessage.success('优选专区已保存')
  prefAreas.value = await http.get('/home/preference-areas/admin')
}

async function removePref(id) {
  await ElMessageBox.confirm('确定删除该专区？', '确认')
  await http.delete('/home/preference-areas/admin', { params: { id } })
  prefAreas.value = await http.get('/home/preference-areas/admin')
}
</script>

<style scoped>
.brand-form {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 4px;
}
.shop-hint {
  margin: 0 0 12px;
  color: var(--hc-muted);
  font-size: 13px;
  line-height: 1.5;
}
</style>