<template>
  <el-card>
    <template #header>收货地址</template>
    <el-form :model="form" label-width="100px" style="max-width:520px">
      <el-form-item label="收货人"><el-input v-model="form.receiverName" /></el-form-item>
      <el-form-item label="电话"><el-input v-model="form.receiverPhone" /></el-form-item>
      <el-form-item label="详细地址"><el-input v-model="form.detail" type="textarea" /></el-form-item>
      <el-form-item><el-checkbox v-model="form.asDefault">设为默认</el-checkbox></el-form-item>
      <el-button type="primary" @click="save">保存地址</el-button>
    </el-form>
    <el-table :data="list" style="margin-top:24px">
      <el-table-column prop="receiverName" label="收货人" />
      <el-table-column prop="receiverPhone" label="电话" />
      <el-table-column label="地址">
        <template #default="{ row }">{{ row.province }}{{ row.city }}{{ row.district }}{{ row.detail }}</template>
      </el-table-column>
      <el-table-column prop="isDefault" label="默认" width="80" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const list = ref([])
const form = reactive({ receiverName: '', receiverPhone: '', detail: '', asDefault: true })

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  list.value = await http.get('/users/addresses')
})

async function save() {
  await http.post('/users/addresses', { ...form, province: '', city: '', district: '' })
  ElMessage.success('已保存')
  list.value = await http.get('/users/addresses')
}
</script>