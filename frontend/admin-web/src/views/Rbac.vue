<template>
  <div v-loading="loading">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card>
          <template #header>角色</template>
          <el-table :data="roles" highlight-current-row @current-change="onRole">
            <el-table-column prop="code" label="编码" />
            <el-table-column prop="name" label="名称" />
          </el-table>
          <el-form inline style="margin-top:12px">
            <el-input v-model="roleCode" placeholder="编码" style="width:100px" />
            <el-input v-model="roleName" placeholder="名称" style="width:100px" />
            <el-button type="primary" @click="addRole">新增</el-button>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card>
          <template #header>菜单授权 {{ currentRole ? currentRole.name : '' }}</template>
          <el-checkbox-group v-model="checkedMenus">
            <el-checkbox v-for="m in menus" :key="m.id" :label="m.id">
              [{{ m.scope }}] {{ m.title }} ({{ m.path }})
            </el-checkbox>
          </el-checkbox-group>
          <el-button type="primary" style="margin-top:12px" :disabled="!currentRole" @click="saveMenus">保存授权</el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const roles = ref([])
const menus = ref([])
const currentRole = ref(null)
const checkedMenus = ref([])
const roleCode = ref('')
const roleName = ref('')

onMounted(load)

async function load() {
  loading.value = true
  try {
    roles.value = await http.get('/users/admin/rbac/roles')
    menus.value = await http.get('/users/admin/rbac/menus')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

async function onRole(row) {
  currentRole.value = row
  if (!row) return
  checkedMenus.value = await http.get('/users/admin/rbac/role-menus', { params: { roleId: row.id } })
}

async function addRole() {
  await http.post('/users/admin/rbac/roles', null, { params: { code: roleCode.value, name: roleName.value } })
  roleCode.value = ''
  roleName.value = ''
  load()
}

async function saveMenus() {
  await http.post('/users/admin/rbac/role-menus', {
    roleId: currentRole.value.id,
    menuIds: checkedMenus.value
  })
  ElMessage.success('已保存')
}
</script>