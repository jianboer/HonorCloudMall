<template>
  <div v-loading="loading">
    <el-card style="margin-bottom:16px">
      <template #header>创建账号</template>
      <p class="hint">商家中心仅支持登录，新商家须由平台在此创建，再到「商品目录 → 店铺」绑定店主并上线。</p>
      <el-form :model="form" inline label-width="72px" class="create-form">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" placeholder="3–32 位" style="width:160px" />
        </el-form-item>
        <el-form-item label="密码" required>
          <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" style="width:160px" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="可选" style="width:140px" />
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="form.role" style="width:120px">
            <el-option label="商家" value="MERCHANT" />
            <el-option label="买家" value="BUYER" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="createUser">创建</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template #header>全部用户</template>
      <el-table :data="users">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="role" label="角色" width="100" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="toggle(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const users = ref([])
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  role: 'MERCHANT'
})

onMounted(load)

async function load() {
  loading.value = true
  try {
    users.value = await http.get('/users/admin/list')
  } finally {
    loading.value = false
  }
}

async function createUser() {
  const username = (form.username || '').trim()
  if (username.length < 3) {
    ElMessage.warning('用户名至少 3 个字符')
    return
  }
  if (!form.password || form.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  try {
    const id = await http.post('/users/admin', {
      username,
      password: form.password,
      nickname: (form.nickname || '').trim() || undefined,
      role: form.role
    })
    ElMessage.success(form.role === 'MERCHANT' ? `商家账号已创建（#${id}），可到店铺管理绑定店主` : `账号已创建 #${id}`)
    form.username = ''
    form.password = ''
    form.nickname = ''
    form.role = 'MERCHANT'
    load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}

async function toggle(row) {
  const next = row.status === 1 ? 0 : 1
  await http.post(`/users/admin/${row.id}/status?status=${next}`)
  ElMessage.success('已更新')
  load()
}
</script>

<style scoped>
.hint {
  margin: 0 0 12px;
  color: var(--hc-muted);
  font-size: 13px;
  line-height: 1.5;
}
.create-form {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-end;
  gap: 4px;
}
</style>