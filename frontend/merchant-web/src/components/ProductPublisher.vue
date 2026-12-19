<template>
  <el-drawer
    v-model="open"
    size="min(680px,96vw)"
    class="publisher"
    :show-close="!busy"
    :close-on-press-escape="!busy"
    :close-on-click-modal="false"
    @closed="preview = false"
  >
    <template #header
      ><div class="pub-title">
        <PackagePlus />{{ preview ? '发布前预览' : '发布商品'
        }}<small>{{ preview ? '2 / 2' : '1 / 2' }}</small>
      </div></template
    >
    <div class="publish-content">
      <div class="intro">
        <strong>{{ preview ? '请核对商品和规格' : '填写商品资料' }}</strong
        ><span>平台审核通过后，商品将在商城展示。</span>
      </div>
      <el-form
        v-if="!preview"
        label-position="top"
        @submit.prevent
        @input="error = ''"
      >
        <h3><ClipboardList />基本信息</h3>
        <el-form-item label="商品名称" required
          ><el-input
            v-model="form.name"
            maxlength="128"
            show-word-limit
            placeholder="填写品牌、品名和型号"
        /></el-form-item>
        <el-form-item label="副标题"
          ><el-input
            v-model="form.subtitle"
            maxlength="256"
            placeholder="选填，简要描述商品特点"
        /></el-form-item>
        <div class="pair">
          <el-form-item label="商品分类" required
            ><el-tree-select
              v-model="form.categoryId"
              :data="categories"
              node-key="id"
              :props="{ label: 'name', value: 'id' }"
              filterable
              check-strictly
              clearable
              placeholder="搜索或选择分类"
              :loading="loading"
          /></el-form-item>
          <el-form-item label="本店品牌"
            ><el-select
              v-model="form.brandId"
              filterable
              clearable
              placeholder="选填"
              ><el-option
                v-for="b in brands"
                :key="b.id"
                :value="b.id"
                :label="b.name" /></el-select
          ></el-form-item>
        </div>
        <div v-if="!loading && (warning || !categories.length)" class="notice">
          分类或品牌数据不完整
          <el-button link type="primary" @click="emit('reload')"
            >重新加载</el-button
          >
        </div>
        <h3><ImagePlus />商品封面</h3>
        <div class="cover-row">
          <div class="thumbnail">
            <img
              v-if="image && !broken"
              :key="image"
              :src="image"
              referrerpolicy="no-referrer"
              alt="封面预览"
              @error="broken = true"
            /><span v-else-if="broken">无法预览</span><ImageIcon v-else />
          </div>
          <div class="upload">
            <input
              hidden
              type="file"
              accept="image/*"
              ref="picker"
              @change="pick"
            />
            <el-button @click="picker.click()">{{
              file ? '更换图片' : '选择图片'
            }}</el-button>
            <el-button v-if="file || form.coverUrl" text @click="clearCover"
              >移除</el-button
            >
            <small>{{
              file
                ? file.name + ' · 提交时上传'
                : '图片不超过 5 MB，也可填写图片链接'
            }}</small>
            <el-input
              v-if="!file"
              v-model.trim="form.coverUrl"
              maxlength="512"
              aria-label="封面链接"
              placeholder="https://… 或 /uploads/…"
            />
          </div>
        </div>
        <h3>
          <Tags />规格与价格
          <el-button type="primary" link @click="addSku"
            ><Plus :size="16" />添加规格</el-button
          >
        </h3>
        <div v-for="(row, i) in form.skus" :key="row.key" class="sku">
          <el-input
            v-model="row.skuName"
            maxlength="128"
            :aria-label="'规格名称' + (i + 1)"
            placeholder="规格名称，如 黑色 128 GB"
          />
          <el-input
            v-model.trim="row.price"
            inputmode="decimal"
            :aria-label="'价格' + (i + 1)"
            placeholder="销售价"
            ><template #prefix>¥</template></el-input
          >
          <el-button
            :aria-label="'删除规格' + (i + 1)"
            text
            :disabled="form.skus.length === 1"
            @click="form.skus.splice(i, 1)"
            ><Trash2 :size="17"
          /></el-button>
        </div>
      </el-form>
      <template v-else>
        <div class="product-preview">
          <div class="thumbnail">
            <img
              v-if="image && !broken"
              :src="image"
              alt="商品封面"
              referrerpolicy="no-referrer"
              @error="broken = true"
            /><span v-else>{{ broken ? '无法预览' : '未设置封面' }}</span>
          </div>
          <div>
            <strong>{{ form.name }}</strong>
            <p>{{ form.subtitle }}</p>
            <b>¥{{ minimum }} 起</b>
          </div>
        </div>
        <p>分类　{{ categoryPath(categories).join(' / ') }}</p>
        <p>
          品牌　{{
            brands.find((b) => b.id === form.brandId)?.name || '未设置'
          }}
        </p>
        <el-table :data="form.skus"
          ><el-table-column prop="skuName" label="规格名称" /><el-table-column
            label="销售价"
            width="170"
            align="right"
            ><template #default="{ row }"
              >¥{{ Number(row.price).toFixed(2) }}</template
            ></el-table-column
          ></el-table
        >
      </template>
    </div>
    <template #footer>
      <p v-if="error" role="alert">{{ error }}</p>
      <div class="pub-actions">
        <span
          >{{ form.skus.length }} 个规格 · 最低价
          <b>{{ minimum ? '¥' + minimum : '—' }}</b></span
        >
        <el-button :disabled="busy" @click="back">{{
          preview ? '返回编辑' : '暂时收起'
        }}</el-button>
        <el-button
          type="primary"
          :loading="busy"
          :disabled="loading"
          @click="advance"
          >{{ preview ? '确认提交审核' : '预览商品' }}</el-button
        >
      </div></template
    >
  </el-drawer>
</template>
<script setup>
import { computed, ref, onBeforeUnmount, watch } from 'vue'
import {
  PackagePlus,
  ClipboardList,
  ImagePlus,
  Image as ImageIcon,
  Tags,
  Plus,
  Trash2,
} from '@lucide/vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams } from '../api'
const open = defineModel({ type: Boolean })
const props = defineProps({
  categories: Array,
  brands: Array,
  warning: String,
  loading: Boolean,
})
const emit = defineEmits(['published', 'reload'])
let key = 0
const blank = () => ({
  name: '',
  subtitle: '',
  categoryId: null,
  brandId: null,
  coverUrl: '',
  skus: [{ key: ++key, skuName: '默认规格', price: '' }],
})
const form = ref(blank()),
  preview = ref(false),
  busy = ref(false),
  error = ref('')
const picker = ref(),
  file = ref(null),
  local = ref(''),
  broken = ref(false),
  uploaded = ref('')
const image = computed(
  () =>
    local.value ||
    (/^(https?:\/\/|\/uploads\/)/i.test(form.value.coverUrl)
      ? form.value.coverUrl
      : ''),
)
watch(image, () => (broken.value = false))
const validPrice = (value) =>
  /^\d{1,10}(\.\d{1,2})?$/.test(value) && Number(value) > 0
const minimum = computed(() =>
  form.value.skus.every((s) => validPrice(s.price))
    ? Math.min(...form.value.skus.map((s) => Number(s.price))).toFixed(2)
    : null,
)
function addSku() {
  form.value.skus.push({ key: ++key, skuName: '', price: '' })
}
function categoryPath(nodes) {
  for (const n of nodes) {
    if (n.id === form.value.categoryId) return [n.name]
    const rest = categoryPath(n.children || [])
    if (rest.length) return [n.name, ...rest]
  }
  return []
}
function clearCover() {
  if (local.value) URL.revokeObjectURL(local.value)
  local.value = uploaded.value = form.value.coverUrl = error.value = ''
  file.value = null
  broken.value = false
}
onBeforeUnmount(clearCover)
function pick(event) {
  const f = event.target.files[0]
  event.target.value = ''
  if (!f) return
  if (!f.type.startsWith('image/') || !f.size || f.size > 5 * 1024 * 1024) {
    error.value = '请选择非空且不超过 5 MB 的图片'
    return
  }
  clearCover()
  file.value = f
  local.value = URL.createObjectURL(f)
}
function validate() {
  const f = form.value
  if (!f.name.trim()) return '请填写商品名称'
  if (!categoryPath(props.categories).length) return '请选择有效的商品分类'
  if (f.coverUrl && !image.value)
    return '请填写完整的 HTTP、HTTPS 图片地址或 /uploads/ 路径'
  if (broken.value) return '封面无法显示，请更换或移除图片'
  const names = new Set()
  for (const [i, row] of f.skus.entries()) {
    const name = row.skuName.trim().toLowerCase()
    if (!name) return '请填写第 ' + (i + 1) + ' 个规格的名称'
    if (names.has(name)) return '规格名称重复，请修改第 ' + (i + 1) + ' 个规格'
    names.add(name)
    if (!validPrice(row.price))
      return '第 ' + (i + 1) + ' 个价格须大于 0，整数最多 10 位，小数最多 2 位'
  }
  return ''
}
function back() {
  error.value = ''
  if (preview.value) preview.value = false
  else open.value = false
}
async function advance() {
  if (busy.value || props.loading) return
  error.value = validate()
  if (error.value) return
  if (!preview.value) {
    preview.value = true
    return
  }
  busy.value = true
  const params = merchantShopParams()
  try {
    if (file.value && !uploaded.value) {
      const body = new FormData()
      body.append('file', file.value)
      uploaded.value = await http.post('/products/upload', body)
      if (!uploaded.value) throw Error('上传未返回图片地址，请重试')
    }
    const f = form.value
    await http.post(
      '/merchant/products',
      {
        name: f.name.trim(),
        subtitle: f.subtitle.trim(),
        categoryId: f.categoryId,
        brandId: f.brandId ?? null,
        coverUrl: uploaded.value || f.coverUrl,
        skus: f.skus.map((s) => ({
          skuName: s.skuName.trim(),
          price: Number(s.price),
          attrsJson: '{}',
        })),
      },
      { params },
    )
    ElMessage.success('商品已提交，等待平台审核')
    open.value = false
    clearCover()
    form.value = blank()
    emit('published')
  } catch (e) {
    error.value = e.message || '提交失败，请稍后重试'
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.pub-title,
.pub-actions,
h3,
.cover-row,
.product-preview {
  display: flex;
  align-items: center;
  gap: 12px;
}
.pub-title {
  font-weight: 700;
  color: var(--hc-text);
  font-size: 20px;
}
.pub-title svg,
h3 svg,
b {
  color: var(--hc-primary);
}
small,
.intro span,
.product-preview p {
  display: block;
  color: var(--hc-muted);
  font-size: 13px;
  font-weight: 400;
  margin: 6px 0;
}
.intro,
.product-preview {
  background: linear-gradient(110deg, var(--hc-soft), var(--hc-bg));
  padding: 16px;
  border-radius: 12px;
}
h3 {
  font-size: 16px;
  margin: 22px 0 14px;
  gap: 8px;
}
h3 svg {
  width: 19px;
}
h3 .el-button {
  margin-left: auto;
}
.pair,
.sku {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.pair .el-form-item {
  margin-bottom: 0;
}
.sku {
  grid-template-columns: minmax(0, 1.6fr) minmax(110px, 1fr) 38px;
  margin-bottom: 10px;
}
.upload {
  flex: 1;
  min-width: 0;
}
.thumbnail {
  width: 108px;
  aspect-ratio: 1;
  border: 1px dashed var(--hc-line);
  border-radius: 12px;
  display: grid;
  place-items: center;
  background: var(--hc-bg);
  color: var(--hc-muted);
  flex-shrink: 0;
  overflow: hidden;
}
.thumbnail img {
  width: 108px;
  height: 108px;
  object-fit: contain;
}
.publish-content {
  overflow-wrap: anywhere;
  font-size: 14px;
}
.product-preview {
  margin: 16px 0;
  background: var(--hc-bg);
}
.product-preview b {
  font-size: 22px;
}
.product-preview strong {
  font-size: 18px;
}
.pub-actions {
  flex-wrap: wrap;
  font-size: 14px;
}
.pub-actions span {
  margin-right: auto;
}
.pub-actions .el-button {
  margin: 0;
}
.notice,
[role='alert'] {
  color: #ab3211;
  text-align: left;
  font-size: 14px;
  margin: 10px 0;
}
:global(.publisher .el-drawer__header) {
  margin: 0;
  padding: 20px;
  border-bottom: 1px solid var(--hc-line);
}
:global(.publisher .el-drawer__footer) {
  border-top: 1px solid var(--hc-line);
  padding: 12px 20px;
}
</style>
