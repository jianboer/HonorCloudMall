<template>
  <el-card v-loading="loading">
    <template #header>店铺信息</template>
    <div v-if="shop">
      <p><b>{{ shop.name }}</b></p>
      <p>{{ shop.intro }}</p>
      <p>状态：{{ shop.status === 1 ? '营业中' : '休息' }}</p>
    </div>
    <el-empty v-else description="未绑定店铺，请联系平台管理员创建并绑定 ownerUserId" />
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const shop = ref(null)

onMounted(async () => {
  loading.value = true
  try {
    shop.value = await http.get('/merchant/shop')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})
</script>