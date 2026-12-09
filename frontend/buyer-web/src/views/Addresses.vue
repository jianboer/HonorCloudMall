<template>
  <el-card>
    <template #header>收货地址</template>
    <el-form :model="form" label-width="100px" style="max-width:520px" :rules="rules" ref="formRef">
      <el-form-item label="收货人" prop="receiverName">
        <el-input v-model="form.receiverName" />
      </el-form-item>
      <el-form-item label="电话" prop="receiverPhone">
        <el-input v-model="form.receiverPhone" maxlength="11" placeholder="11 位手机号" />
      </el-form-item>
      <el-form-item label="详细地址" prop="detail">
        <el-input v-model="form.detail" type="textarea" />
      </el-form-item>
      <el-form-item>
        <el-checkbox v-model="form.asDefault">设为默认</el-checkbox>
      </el-form-item>
      <el-button type="primary" :loading="saving" @click="save">保存地址</el-button>
    </el-form>
    <el-table :data="list" style="margin-top:24px">
      <el-table-column prop="receiverName" label="收货人" />
      <el-table-column prop="receiverPhone" label="电话" />
      <el-table-column label="地址">
        <template #default="{ row }">{{ row.province }}{{ row.city }}{{ row.district }}{{ row.detail }}</template>
      </el-table-column>
      <el-table-column label="默认" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.isDefault === 1" type="success" size="small">默认</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.isDefault !== 1" size="small" link type="primary" @click="setDefault(row.id)">
            设为默认
          </el-button>
          <el-button size="small" link type="danger" @click="remove(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'

const phoneRe = /^1[3-9]\d{9}$/

const router = useRouter()
const list = ref([])
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  receiverName: '',
  receiverPhone: '',
  detail: '',
  asDefault: true
})

const rules = {
  receiverName: [{ required: true, message: '收货人不能为空', trigger: 'blur' }],
  receiverPhone: [
    { required: true, message: '电话不能为空', trigger: 'blur' },
    { pattern: phoneRe, message: '请输入正确的 11 位手机号', trigger: 'blur' }
  ],
  detail: [{ required: true, message: '详细地址不能为空', trigger: 'blur' }]
}

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  await reload()
})

async function reload() {
  list.value = await http.get('/users/addresses')
}

async function save() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await http.post('/users/addresses', {
      ...form,
      province: '',
      city: '',
      district: ''
    })
    ElMessage.success('已保存')
    form.receiverName = ''
    form.receiverPhone = ''
    form.detail = ''
    await reload()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function setDefault(id) {
  try {
    await http.put(`/users/addresses/${id}/default`)
    ElMessage.success('已设为默认地址')
    await reload()
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

async function remove(id) {
  try {
    await ElMessageBox.confirm('确定删除该地址？', '提示')
    await http.delete(`/users/addresses/${id}`)
    ElMessage.success('已删除')
    await reload()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '删除失败')
  }
}
</script>