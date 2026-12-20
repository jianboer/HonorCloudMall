<template>
  <ProductList ref="list"
    ><template #action>
      <el-button type="primary" :icon="Plus" @click="open = true"
        >发布商品</el-button
      >
    </template></ProductList
  >
  <el-drawer
    v-model="open"
    title="发布商品"
    size="min(480px,100vw)"
    :close-on-click-modal="false"
    :before-close="close"
  >
    <el-form
      v-if="list"
      :model="form"
      label-position="top"
      :disabled="saving"
      @submit.prevent="save"
    >
      <h3>商品归属</h3>
      <el-form-item label="店铺" required
        ><el-select v-model="form.shopId" filterable placeholder="选择店铺"
          ><el-option
            v-for="s in list.options.shopId"
            :key="s.id"
            :value="s.id"
            :label="s.name + ' (#' + s.id + ')'" /></el-select
      ></el-form-item>
      <el-form-item label="类目" required
        ><el-select v-model="form.categoryId" filterable placeholder="选择类目"
          ><el-option
            v-for="c in list.options.categoryId"
            :key="c.id"
            :value="c.id"
            :label="c.name + ' (#' + c.id + ')'" /></el-select
      ></el-form-item>
      <el-form-item label="品牌"
        ><el-select
          v-model="form.brandId"
          filterable
          clearable
          placeholder="选择品牌（可选）"
          ><el-option
            v-for="b in list.options.brandId"
            :key="b.id"
            :value="b.id"
            :label="b.name" /></el-select
      ></el-form-item>
      <h3>商品信息</h3>
      <el-form-item label="商品名称" required
        ><el-input v-model="form.name" placeholder="输入商品名称"
      /></el-form-item>
      <el-form-item label="副标题"
        ><el-input v-model="form.subtitle" placeholder="简述商品卖点"
      /></el-form-item>
      <el-form-item label="封面地址"
        ><el-input v-model="form.coverUrl" placeholder="输入图片 URL"
      /></el-form-item>
      <h3>规格与定价</h3>
      <el-form-item label="SKU 名称" required
        ><el-input v-model="form.skuName"
      /></el-form-item>
      <el-form-item label="价格（元）" required
        ><el-input-number
          v-model="form.price"
          :min="0"
          :precision="2"
          :step="0.01"
      /></el-form-item>
    </el-form>
    <template #footer
      ><el-button :disabled="saving" @click="open = false">暂时收起</el-button
      ><el-button type="primary" :loading="saving" @click="save"
        >保存商品</el-button
      ></template
    >
  </el-drawer>
</template>
<script setup>
import {
  ElButton,
  ElDrawer,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElMessage,
  ElOption,
  ElSelect,
} from 'element-plus'
import { ref, reactive } from 'vue'
import { Plus } from '@lucide/vue'
import ProductList from './ProductList.vue'
import http from '../api'
const list = ref(),
  open = ref(false),
  saving = ref(false)
const initial = {
  shopId: null,
  categoryId: null,
  brandId: null,
  name: '',
  subtitle: '',
  coverUrl: '',
  skuName: '默认规格',
  price: null,
}
const form = reactive({ ...initial })
function close(done) {
  if (!saving.value) done()
}
async function save() {
  if (saving.value) return
  if (!form.shopId) return ElMessage.warning('请选择店铺')
  if (!form.categoryId) return ElMessage.warning('请选择类目')
  if (!form.name.trim()) return ElMessage.warning('请填写商品名称')
  if (!form.skuName.trim()) return ElMessage.warning('请填写 SKU 名称')
  if (!Number.isFinite(form.price) || form.price < 0)
    return ElMessage.warning('请填写有效价格')
  saving.value = true
  try {
    await http.post('/products/admin/save', {
      categoryId: form.categoryId,
      name: form.name.trim(),
      subtitle: form.subtitle.trim(),
      coverUrl: form.coverUrl.trim(),
      shopId: form.shopId,
      brandId: form.brandId || null,
      skus: [
        { skuName: form.skuName.trim(), price: form.price, attrsJson: '{}' },
      ],
    })
    ElMessage.success('商品已保存')
    open.value = false
    Object.assign(form, initial)
    list.value?.reset()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}
</script>
<style scoped>
h3 {
  margin: 0 0 16px;
  border-left: 3px solid var(--hc-primary);
  padding-left: 9px;
  font-size: 15px;
}
</style>
