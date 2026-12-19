<template>
  <el-card v-loading="loading">
    <template #header>商品评价</template>
    <el-radio-group style="margin-bottom:16px" :model-value="pending?'pending':'all'" @change="key=>$router.replace({query:key==='pending'?{reply:'pending'}:{}})">
<el-radio-button value="all">全部评价</el-radio-button>
<el-radio-button value="pending">待回复</el-radio-button>
</el-radio-group>
<el-table :data="visibleRows" :empty-text="pending?'暂无待回复评价':'暂无商品评价'">
      <el-table-column prop="productId" label="商品ID" width="90" />
      <el-table-column prop="username" label="用户" width="100" />
      <el-table-column prop="rating" label="评分" width="70" />
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column prop="imageUrls" label="晒图" width="120" show-overflow-tooltip />
      <el-table-column prop="merchantReply" label="回复" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="!row.merchantReply" link type="primary" @click="reply(row)">回复</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { useRoute } from 'vue-router'
import { computed,onMounted, onUnmounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http, { merchantShopParams } from '../api'

const route=useRoute()
const pending=computed(()=>route.query.reply==='pending')
const visibleRows=computed(()=>pending.value?rows.value.filter(r=>!r.merchantReply):rows.value)
const loading = ref(false)
const rows = ref([])

onMounted(() => {
  load()
  window.addEventListener('merchant-shop-changed', load)
})
onUnmounted(() => window.removeEventListener('merchant-shop-changed', load))

async function load() {
  loading.value = true
  try {
    rows.value = await http.get('/merchant/reviews', { params: merchantShopParams() })
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function reply(row) {
  const { value } = await ElMessageBox.prompt('回复内容', `评价 #${row.id}`)
  await http.post(`/merchant/reviews/${row.id}/reply`, { reply: value }, { params: merchantShopParams() })
  ElMessage.success('已回复')
  load()
}
</script>
