<template>
  <section>
    <div class="bar">
      <h1 class="page-title">商品目录</h1>
      <el-button :icon="RefreshCw" :loading="loading" @click="loadAll"
        >刷新</el-button
      >
    </div>
    <el-card v-loading="loading || saving">
      <el-alert
        v-if="failed"
        :title="failed"
        type="warning"
        :closable="false"
      />
      <el-tabs>
        <el-tab-pane label="品牌">
          <div class="tools">
            <el-input
              v-model="keywords.brand"
              :prefix-icon="Search"
              clearable
              placeholder="搜索名称或 ID"
            /><el-button :icon="Plus" type="primary" @click="drawer = 'brand'"
              >新增品牌</el-button
            >
          </div>
          <el-drawer
            :model-value="drawer === 'brand'"
            @update:model-value="drawer = ''"
            title="新增品牌"
            size="min(440px,100vw)"
            :close-on-click-modal="false"
            ><div v-loading="saving">
              <el-form label-position="top">
                <el-input
                  v-model="brandName"
                  placeholder="品牌名"
                  style="width: 100%; margin-bottom: 16px"
                />
                <el-select
                  v-model="brandShopId"
                  placeholder="平台通用"
                  filterable
                  clearable
                  style="width: 100%; margin-bottom: 16px"
                >
                  <el-option label="平台通用" :value="null" />
                  <el-option
                    v-for="s in shops"
                    :key="s.id"
                    :label="s.name"
                    :value="s.id"
                  />
                </el-select>
                <el-button
                  type="primary"
                  style="margin-left: 8px"
                  @click="run(addBrand)"
                  >新增品牌</el-button
                >
              </el-form>
            </div></el-drawer
          >
          <el-table
            :data="filterRows(brands, keywords.brand)"
            empty-text="暂无匹配记录"
            style="margin-top: 12px"
          >
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="名称" />
            <el-table-column label="店铺" min-width="150">
              <template #default="{ row }">{{
                shopLabel(row.shopId)
              }}</template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button link type="primary" @click="openEditBrand(row)"
                  >编辑</el-button
                >
                <el-button
                  link
                  type="danger"
                  @click="run(() => removeBrand(row))"
                  >删除</el-button
                >
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="店铺">
          <div class="tools">
            <el-input
              v-model="keywords.shop"
              :prefix-icon="Search"
              clearable
              placeholder="搜索名称或 ID"
            /><el-button :icon="Plus" type="primary" @click="drawer = 'shop'"
              >创建店铺</el-button
            >
          </div>
          <el-drawer
            :model-value="drawer === 'shop'"
            @update:model-value="drawer = ''"
            title="创建店铺"
            size="min(440px,100vw)"
            :close-on-click-modal="false"
            ><div v-loading="saving">
              <p class="shop-hint">
                店主必须选商家账号（无账号时先到侧栏「用户管理」创建商家）。上线后，该店主登录商家中心即可切换店铺并管理商品。
              </p>
              <el-form label-width="80px" style="max-width: 480px">
                <el-form-item label="名称"
                  ><el-input v-model="shopForm.name"
                /></el-form-item>
                <el-form-item label="店主" required>
                  <el-select
                    v-model="shopForm.ownerUserId"
                    placeholder="选择商家账号"
                    filterable
                    style="width: 100%; margin-bottom: 16px"
                  >
                    <el-option
                      v-for="u in merchantUsers"
                      :key="u.id"
                      :label="`${u.username}（#${u.id}）`"
                      :value="u.id"
                    />
                  </el-select>
                </el-form-item>
                <el-form-item label="简介"
                  ><el-input v-model="shopForm.intro" type="textarea"
                /></el-form-item>
                <el-button type="primary" @click="run(addShop)"
                  >创建并上线</el-button
                >
              </el-form>
            </div></el-drawer
          >
          <el-table
            :data="filterRows(shops, keywords.shop)"
            empty-text="暂无匹配记录"
            style="margin-top: 16px"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="name" label="店铺" />
            <el-table-column label="店主" min-width="140">
              <template #default="{ row }">{{
                ownerLabel(row.ownerUserId)
              }}</template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag
                  :type="row.status === 1 ? 'success' : 'info'"
                  size="small"
                >
                  {{ row.status === 1 ? '已上线' : '已下线' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="175">
              <template #default="{ row }">
                <el-button size="small" @click="openBindOwner(row)"
                  >改店主</el-button
                >
                <el-button
                  size="small"
                  v-if="row.status !== 1"
                  @click="run(() => auditShop(row.id, 1))"
                  >上线</el-button
                >
                <el-button
                  size="small"
                  type="danger"
                  v-else
                  @click="run(() => auditShop(row.id, 0))"
                  >下线</el-button
                >
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="分类树">
          <form class="tools" @submit.prevent="run(addCategory)">
            <el-input v-model.trim="catName" placeholder="分类名称" />
            <el-tree-select
              v-model="catParentId"
              :data="[{ id: 0, name: '顶级分类', children: categoryTree }]"
              :props="{ label: 'name', value: 'id' }"
              node-key="id"
              check-strictly
              filterable
              placeholder="选择上级分类"
            />
            <el-button :icon="Plus" type="primary" native-type="submit"
              >新增分类</el-button
            >
          </form>
          <el-tree
            :data="categoryTree"
            node-key="id"
            default-expand-all
            empty-text="暂无分类"
            ><template #default="{ data }"
              ><Folder :size="16" />　{{ data.name }}　<small
                >#{{ data.id }}</small
              ></template
            ></el-tree
          >
        </el-tab-pane>
        <el-tab-pane label="搜索索引">
          <p style="margin: 0 0 12px; color: var(--hc-muted)">
            全量导入商品数据，更新买家端的搜索结果。
          </p>
          <el-button type="primary" @click="run(rebuildSearch)"
            >重建搜索索引</el-button
          >
        </el-tab-pane>
        <el-tab-pane label="平台热搜">
          <el-input v-model="hotKw" placeholder="关键词" style="width: 200px" />
          <el-button type="primary" @click="run(addHot)">添加</el-button>
        </el-tab-pane>
        <el-tab-pane label="优选专区">
          <p style="margin: 0 0 12px; color: var(--hc-muted)">
            管理买家端首页展示的优选专区。
          </p>
          <el-table
            :data="filterRows(prefAreas, keywords.pref)"
            empty-text="暂无匹配记录"
            size="small"
            style="margin-bottom: 12px"
          >
            <el-table-column prop="id" label="ID" width="60" />
            <el-table-column prop="name" label="名称" />
            <el-table-column
              prop="subtitle"
              label="副标题"
              show-overflow-tooltip
            />
            <el-table-column label="状态" width="80">
              <template #default="{ row }">{{
                row.status === 1 ? '启用' : '停用'
              }}</template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button
                  link
                  type="danger"
                  @click="run(() => removePref(row.id))"
                  >删除</el-button
                >
              </template>
            </el-table-column>
          </el-table>
          <div class="tools">
            <el-input
              v-model="keywords.pref"
              :prefix-icon="Search"
              clearable
              placeholder="搜索名称或 ID"
            /><el-button :icon="Plus" type="primary" @click="drawer = 'pref'"
              >新增专区</el-button
            >
          </div>
          <el-drawer
            :model-value="drawer === 'pref'"
            @update:model-value="drawer = ''"
            title="新增专区"
            size="min(440px,100vw)"
            :close-on-click-modal="false"
            ><div v-loading="saving">
              <el-form label-width="90px" style="max-width: 520px">
                <el-form-item label="名称"
                  ><el-input v-model="prefForm.name"
                /></el-form-item>
                <el-form-item label="副标题"
                  ><el-input v-model="prefForm.subtitle"
                /></el-form-item>
                <el-form-item label="封面图"
                  ><el-input
                    v-model="prefForm.imageUrl"
                    placeholder="https://..."
                /></el-form-item>
                <el-form-item label="商品 ID">
                  <el-input
                    v-model="prefProductIds"
                    placeholder="逗号分隔，如 1,2,3"
                  />
                </el-form-item>
                <el-button
                  :loading="saving"
                  type="primary"
                  @click="run(savePref)"
                  >保存专区</el-button
                >
              </el-form>
            </div></el-drawer
          >
        </el-tab-pane>
        <el-tab-pane label="规格属性">
          <div class="tools">
            <el-input
              v-model="keywords.attr"
              :prefix-icon="Search"
              clearable
              placeholder="搜索名称或 ID"
            /><el-button :icon="Plus" type="primary" @click="drawer = 'attr'"
              >新增规格</el-button
            >
          </div>
          <el-drawer
            :model-value="drawer === 'attr'"
            @update:model-value="drawer = ''"
            title="新增规格"
            size="min(440px,100vw)"
            :close-on-click-modal="false"
            ><div v-loading="saving">
              <el-input
                v-model="attrName"
                placeholder="属性名"
                style="width: 100%; margin-bottom: 16px"
              />
              <el-input
                v-model="attrValues"
                placeholder="值，逗号分隔"
                style="width: 100%; margin-bottom: 16px"
              />
              <el-button type="primary" @click="run(addAttr)"
                >新增规格</el-button
              >
            </div></el-drawer
          ><el-table
            :data="filterRows(attrs, keywords.attr)"
            empty-text="暂无匹配记录"
            style="margin-top: 12px"
          >
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="属性" />
          </el-table>
        </el-tab-pane>
      </el-tabs>

      <el-dialog v-model="ownerEditVisible" title="绑定店主" width="420px">
        <p style="margin-top: 0">
          店铺「{{
            ownerEdit.name
          }}」绑定后，该商家登录即可在右上角切换到这家店。
        </p>
        <el-select
          v-model="ownerEdit.ownerUserId"
          placeholder="选择商家账号"
          filterable
          style="width: 100%"
        >
          <el-option
            v-for="u in merchantUsers"
            :key="u.id"
            :label="`${u.username}（#${u.id}）`"
            :value="u.id"
          />
        </el-select>
        <template #footer>
          <el-button @click="ownerEditVisible = false">取消</el-button>
          <el-button :loading="saving" type="primary" @click="run(saveOwner)"
            >保存</el-button
          >
        </template>
      </el-dialog>

      <el-dialog v-model="brandEditVisible" title="编辑品牌" width="400px">
        <el-form label-width="80px">
          <el-form-item label="名称"
            ><el-input v-model="brandEdit.name"
          /></el-form-item>
          <el-form-item label="店铺">
            <el-select v-model="brandEdit.shopId" clearable style="width: 100%">
              <el-option label="平台通用" :value="null" />
              <el-option
                v-for="s in shops"
                :key="s.id"
                :label="s.name"
                :value="s.id"
              />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="brandEditVisible = false">取消</el-button>
          <el-button
            :loading="saving"
            type="primary"
            @click="run(saveBrandEdit)"
            >保存</el-button
          >
        </template>
      </el-dialog>
    </el-card>
  </section>
</template>

<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElDialog,
  ElDrawer,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
  ElTree,
  ElTreeSelect,
} from 'element-plus'
import { RefreshCw, Plus, Folder, Search } from '@lucide/vue'
import { onMounted, reactive, ref } from 'vue'
import http from '../api'

const drawer = ref(''),
  keywords = reactive({ brand: '', shop: '', attr: '', pref: '' }),
  saving = ref(false),
  failed = ref('')
function filterRows(rows, text) {
  return rows.filter((r) =>
    (r.name + ' #' + r.id).toLowerCase().includes(text.trim().toLowerCase()),
  )
}
async function run(action) {
  if (saving.value) return
  saving.value = true
  try {
    await action()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '操作失败')
  } finally {
    saving.value = false
  }
}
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
const prefProductIds = ref('')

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
  if (loading.value) return
  loading.value = true
  const sources = [
    ['品牌', brands, '/products/admin/platform/brands'],
    ['规格', attrs, '/products/admin/platform/attrs'],
    ['店铺', shops, '/products/admin/platform/shops'],
    ['店主', merchantUsers, '/users/admin/list'],
    ['分类', categoryTree, '/products/admin/platform/categories/tree'],
    ['专区', prefAreas, '/home/preference-areas/admin'],
  ]
  const results = await Promise.allSettled(
    sources.map(async ([, dest, url]) => {
      const data = (await http.get(url)) || []
      dest.value =
        dest === merchantUsers
          ? data.filter((u) => ['MERCHANT', 'ADMIN'].includes(u.role))
          : data
    }),
  )
  const names = sources
    .filter((_, i) => results[i].status === 'rejected')
    .map((s) => s[0])
  failed.value = names.length ? names.join('、') + '加载失败，请刷新重试' : ''
  loading.value = false
}
async function rebuildSearch() {
  await ElMessageBox.confirm('确定全量重建商品搜索索引？', '重建搜索索引', {
    type: 'warning',
    cancelButtonText: '取消',
    confirmButtonText: '确认重建',
  })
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
      shopId: brandShopId.value,
    })
    drawer.value = ''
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
    await http.post(
      `/products/admin/platform/brands/update?id=${brandEdit.id}`,
      {
        name: brandEdit.name.trim(),
        shopId: brandEdit.shopId,
      },
    )
    brandEditVisible.value = false
    ElMessage.success('已更新')
    loadAll()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function removeBrand(row) {
  try {
    await ElMessageBox.confirm(`确定删除品牌「${row.name}」？`, '提示', {
      type: 'warning',
    })
    await http.delete('/products/admin/platform/brands', {
      params: { id: row.id },
    })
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
    status: 1,
  })
  drawer.value = ''
  shopForm.ownerUserId = null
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
    ownerUserId: ownerEdit.ownerUserId,
  })
  ownerEditVisible.value = false
  ElMessage.success('店主已更新，请让该商家刷新商家中心')
  loadAll()
}

async function auditShop(id, status) {
  const shop = shops.value.find((s) => s.id === id)
  if (status === 1 && (shop?.ownerUserId == null || shop.ownerUserId <= 0)) {
    ElMessage.warning(
      '请先「改店主」绑定商家账号，再上线；否则商家端选择栏看不到该店',
    )
    openBindOwner(shop || { id, name: `#${id}`, ownerUserId: null })
    return
  }
  try {
    await ElMessageBox.confirm(
      '确认' + (status ? '上线' : '下线') + '店铺「' + shop.name + '」？',
      '店铺状态',
      { cancelButtonText: '取消', confirmButtonText: '确认' },
    )
    await http.post('/products/admin/platform/shops/audit', null, {
      params: { shopId: id, status },
    })
    ElMessage.success(status === 1 ? '已上线' : '已下线')
    loadAll()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '操作失败')
  }
}

async function addHot() {
  if (!hotKw.value.trim()) return ElMessage.warning('请填写关键词')
  await http.post('/products/admin/platform/hot-keywords', null, {
    params: { keyword: hotKw.value.trim() },
  })
  hotKw.value = ''
  ElMessage.success('已添加')
}

async function loadTree() {
  categoryTree.value = await http.get(
    '/products/admin/platform/categories/tree',
  )
}

async function addCategory() {
  if (!catName.value.trim()) return ElMessage.warning('请填写分类名称')
  await http.post('/products/admin/platform/categories', {
    name: catName.value,
    parentId: catParentId.value,
    sortOrder: 0,
  })
  catName.value = ''
  ElMessage.success('已新增分类')
  await loadTree()
}

async function addAttr() {
  if (!attrName.value.trim()) return ElMessage.warning('请填写属性名')
  const values = attrValues.value
    .split(/[,，]/)
    .map((s) => s.trim())
    .filter(Boolean)
  await http.post('/products/admin/platform/attrs', {
    name: attrName.value,
    values,
  })
  drawer.value = ''
  ElMessage.success('已新增规格')
  attrName.value = ''
  attrValues.value = ''
  loadAll()
}

async function savePref() {
  const productIds = prefProductIds.value
    .split(/[,，]/)
    .map((s) => s.trim())
    .filter(Boolean)
    .map((n) => Number(n))
  if (!prefForm.name.trim()) return ElMessage.warning('请填写专区名称')
  if (productIds.some((id) => !Number.isSafeInteger(id) || id < 1))
    return ElMessage.warning('商品 ID 必须为正整数')
  await http.post('/home/preference-areas/admin', {
    name: prefForm.name,
    subtitle: prefForm.subtitle,
    imageUrl: prefForm.imageUrl,
    productIds,
  })
  drawer.value = ''
  Object.assign(prefForm, { name: '', subtitle: '', imageUrl: '' })
  prefProductIds.value = ''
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
.bar,
.tools {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}
.bar {
  justify-content: space-between;
}
.tools .el-input,
.tools .el-select {
  width: 230px;
  max-width: 100%;
}
.tools .el-button {
  margin-left: auto;
}
:deep(.el-tree-node__content) {
  height: 40px;
}
small {
  color: var(--hc-muted);
}
:deep(.el-tree svg) {
  color: var(--hc-primary);
}
:deep(.el-table .cell) {
  padding-block: 6px;
}
.shop-hint {
  margin: 0 0 12px;
  color: var(--hc-muted);
  font-size: 13px;
  line-height: 1.5;
}
</style>
