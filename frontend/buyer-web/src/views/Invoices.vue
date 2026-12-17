<template>
  <el-card v-loading="loading">
    <template #header>我的发票</template>
    <el-button type="primary" style="margin-bottom:12px" @click="showApply = true">申请开票</el-button>
    <el-table :data="rows" size="small">
      <el-table-column prop="orderNo" label="订单号" width="160" />
      <el-table-column prop="title" label="抬头" />
      <el-table-column prop="amount" label="金额" width="90" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="issuedAt" label="开具时间" width="160" />
    </el-table>
    <el-dialog v-model="showApply" title="申请电子发票" width="420px">
      <el-form label-width="90px">
        <el-form-item label="订单ID"><el-input-number v-model="form.orderId" :min="1" /></el-form-item>
        <el-form-item label="抬头"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="税号"><el-input v-model="form.taxNo" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showApply = false">取消</el-button>
        <el-button type="primary" @click="apply">提交</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const showApply = ref(false)
const form = reactive({ orderId: null, title: '', taxNo: '' })

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  await load()
})

async function load() {
  loading.value = true
  try {
    rows.value = await http.get('/trade/invoices')
  } catch (e) {
    ElMessage.error(e.message)
  } finally { loading.value = false }
}

async function apply() {
  await http.post('/trade/invoices', form)
  ElMessage.success('已提交')
  showApply.value = false
  load()
}
</script>