<template>
  <div>
    <PageHeader title="到货 / 降价提醒" subtitle="有货或降价时将通过站内消息通知您" />
    <el-card v-loading="loading" shadow="never">
      <el-table :data="rows" stripe empty-text="暂无提醒，可在商品详情页订阅">
        <el-table-column prop="productName" label="商品" min-width="160" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">{{ row.alertType === 'PRICE_DROP' ? '降价' : '到货' }}</template>
        </el-table-column>
        <el-table-column label="目标价" width="100">
          <template #default="{ row }">
            <span v-if="row.targetPrice">¥{{ row.targetPrice }}</span>
            <span v-else>—</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.notified ? 'info' : 'success'" size="small" round>
              {{ row.notified ? '已通知' : '待触发' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/products/${row.productId}`)">去看看</el-button>
            <el-button link type="danger" @click="unsub(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const loading = ref(false)
const rows = ref([])

onMounted(load)

async function load() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    rows.value = await http.get('/products/alerts/mine')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function unsub(row) {
  try {
    await ElMessageBox.confirm('确定取消该提醒？', '提示', { type: 'warning' })
    await http.delete(`/products/alerts/${row.productId}/${row.alertType}`)
    ElMessage.success('已取消')
    await load()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || String(e))
  }
}
</script>