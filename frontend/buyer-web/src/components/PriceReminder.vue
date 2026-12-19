<template>
  <el-dialog v-model="visible" title="设置降价提醒" width="405px" align-center>
    <p>{{ item?.name || item?.productName }}</p>
    <p v-if="item?.minPrice">当前最低价 {{ money(item.minPrice) }}</p>
    <el-input-number
      v-model="price"
      aria-label="目标价"
      :min="0.01"
      :max="999999"
      :precision="2"
      :controls="false"
      placeholder="目标价（元）"
    />
    <template #footer
      ><el-button @click="visible = false">取消</el-button
      ><el-button
        type="primary"
        :loading="saving"
        :disabled="!price"
        @click="save"
        >确认提醒</el-button
      ></template
    >
  </el-dialog>
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { money } from '../utils/cartLines'
import http from '../api'
const emit = defineEmits(['saved'])
const visible = ref(false),
  saving = ref(false),
  item = ref(null),
  price = ref(null)
function open(product) {
  item.value = product
  price.value =
    Number(product.targetPrice) ||
    Math.round(Number(product.minPrice) * 90) / 100 ||
    null
  visible.value = true
}
defineExpose({ open })
async function save() {
  if (saving.value || !price.value) return
  saving.value = true
  try {
    await http.post(
      '/products/alerts/' + (item.value.productId ?? item.value.id),
      { alertType: 'PRICE_DROP', targetPrice: price.value },
    )
    visible.value = false
    ElMessage.success('已设置降价提醒')
    emit('saved')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}
</script>
