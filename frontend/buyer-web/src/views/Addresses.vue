<template>
  <section>
    <header class="account-heading">
      <h1>
        收货地址 <small>共 {{ list.length }} 个</small>
      </h1>
      <el-button type="primary" round @click="open"
        ><Plus :size="16" />新增地址</el-button
      >
    </header>
    <div v-loading="loading" class="account-grid">
      <article
        v-for="a in list"
        :key="a.id"
        class="account-box address-entry"
        :class="{ primary: a.isDefault }"
      >
        <header>
          <MapPin :size="18" /><strong>{{ a.receiverName }}</strong
          ><span>{{ a.receiverPhone }}</span
          ><small v-if="a.isDefault">默认地址</small>
        </header>
        <p>
          {{
            [a.province, a.city, a.district, a.detail].filter(Boolean).join(' ')
          }}
        </p>
        <footer>
          <el-button
            v-if="!a.isDefault"
            link
            type="primary"
            @click="setDefault(a.id)"
            >设为默认</el-button
          >
          <el-button link @click="remove(a.id)"
            ><Trash2 :size="15" />删除</el-button
          >
        </footer>
      </article>
    </div>
    <el-empty
      v-if="!loading && !list.length"
      class="account-box"
      :description="failed ? '地址加载失败' : '暂无收货地址'"
      ><el-button @click="failed ? reload() : open()">{{
        failed ? '重试' : '添加首个地址'
      }}</el-button></el-empty
    >
    <el-dialog
      v-model="visible"
      title="新增收货地址"
      width="510px"
      align-center
      destroy-on-close
    >
      <el-form
        :model="form"
        label-width="100px"
        @submit.prevent="save"
        :rules="rules"
        ref="formRef"
      >
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model.trim="form.receiverName" />
        </el-form-item>
        <el-form-item label="电话" prop="receiverPhone">
          <el-input
            v-model="form.receiverPhone"
            maxlength="11"
            placeholder="11 位手机号"
          />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input
            v-model.trim="form.detail"
            placeholder="省、市、区、街道及门牌号"
            type="textarea"
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.asDefault">设为默认</el-checkbox>
        </el-form-item>
        <el-button type="primary" :loading="saving" native-type="submit"
          >保存地址</el-button
        >
      </el-form>
    </el-dialog>
  </section>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'

import { MapPin, Plus, Trash2 } from '@lucide/vue'
const visible = ref(false),
  loading = ref(true),
  failed = ref(false)
function open() {
  Object.assign(form, {
    receiverName: '',
    receiverPhone: '',
    detail: '',
    asDefault: !list.value.length,
  })
  visible.value = true
}
const phoneRe = /^1[3-9]\d{9}$/

const router = useRouter()
const list = ref([])
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  receiverName: '',
  receiverPhone: '',
  detail: '',
  asDefault: true,
})

const rules = {
  receiverName: [
    { required: true, message: '收货人不能为空', trigger: 'blur' },
  ],
  receiverPhone: [
    { required: true, message: '电话不能为空', trigger: 'blur' },
    { pattern: phoneRe, message: '请输入正确的 11 位手机号', trigger: 'blur' },
  ],
  detail: [{ required: true, message: '详细地址不能为空', trigger: 'blur' }],
}

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  await reload()
})

async function reload() {
  loading.value = true
  failed.value = false
  try {
    list.value = await http.get('/users/addresses')
  } catch (e) {
    failed.value = true
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function save() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid || saving.value) return
  saving.value = true
  try {
    await http.post('/users/addresses', {
      ...form,
      province: '',
      city: '',
      district: '',
    })
    visible.value = false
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
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '删除失败')
  }
}
</script>
