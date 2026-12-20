<template>
  <section>
    <div class="bar">
      <h1 class="page-title">用户管理</h1>
      <el-button :icon="RefreshCw" :loading="loading" @click="load"
        >刷新</el-button
      ><el-button :icon="UserPlus" type="primary" @click="visible = true"
        >创建账号</el-button
      >
    </div>
    <el-card>
      <div class="filters">
        <el-input
          v-model="keyword"
          clearable
          :prefix-icon="Search"
          placeholder="搜索用户名、昵称或 ID"
          aria-label="搜索用户"
        />
        <el-select v-model="role" aria-label="角色"
          ><el-option label="全部角色" value="" /><el-option
            v-for="(label, key) in roles"
            :key="key"
            :label="label"
            :value="key"
        /></el-select>
        <el-select v-model="status" aria-label="账号状态"
          ><el-option label="全部状态" value="" /><el-option
            label="正常"
            :value="1" /><el-option label="禁用" :value="0"
        /></el-select>
        <el-button @click="reset">重置</el-button>
      </div>
      <el-alert v-if="error" type="error" :title="error" :closable="false" />
      <template v-else>
        <h3>
          <Users :size="18" />用户列表<el-tag v-if="!loading"
            >{{ filtered.length }} 人</el-tag
          >
        </h3>
        <el-table
          v-loading="loading"
          :data="filtered.slice((page - 1) * size, page * size)"
          row-key="id"
          empty-text="暂无匹配的用户"
        >
          <el-table-column label="用户名 / ID" min-width="180"
            ><template #default="{ row }"
              ><div class="identity">
                <i>{{ row.username?.slice(0, 1).toUpperCase() }}</i>
                <div>
                  <strong>{{ row.username }}</strong><small
                    >#{{ row.id }}</small
                  >
                </div>
              </div></template
            ></el-table-column
          >
          <el-table-column label="昵称" min-width="135"
            ><template #default="{ row }">{{
              row.nickname || '—'
            }}</template></el-table-column
          >
          <el-table-column label="角色" min-width="110"
            ><template #default="{ row }">{{
              roles[row.role] || row.role
            }}</template></el-table-column
          >
          <el-table-column label="状态" width="105"
            ><template #default="{ row }"
              ><el-tag :type="row.status === 1 ? 'success' : 'info'">{{
                row.status === 1 ? '正常' : '禁用'
              }}</el-tag></template
            ></el-table-column
          >
          <el-table-column label="操作" align="right" width="95"
            ><template #default="{ row }"
              ><el-button
                :disabled="busy"
                size="small"
                plain
                :type="row.status === 1 ? 'danger' : 'primary'"
                @click="toggle(row)"
                >{{ row.status === 1 ? '禁用' : '启用' }}</el-button
              ></template
            ></el-table-column
          >
        </el-table>
        <el-pagination
          v-if="filtered.length > size"
          v-model:current-page="page"
          background
          layout="prev,pager,next"
          :page-size="size"
          :total="filtered.length"
        />
      </template>
    </el-card>
    <el-drawer
      v-model="visible"
      title="创建账号"
      size="min(420px,100vw)"
      :show-close="!busy"
      :close-on-press-escape="!busy"
      :close-on-click-modal="false"
      @closed="clearForm"
    >
      <el-form
        label-position="top"
        :disabled="busy"
        @submit.prevent="createUser"
      >
        <el-form-item label="角色" required
          ><el-radio-group v-model="form.role"
            ><el-radio-button value="MERCHANT">商家</el-radio-button
            ><el-radio-button value="BUYER"
              >买家</el-radio-button
            ></el-radio-group
          ></el-form-item
        >
        <el-form-item label="用户名" required
          ><el-input
            v-model.trim="form.username"
            maxlength="32"
            placeholder="3 至 32 个字符"
            autocomplete="off"
        /></el-form-item>
        <el-form-item label="密码" required
          ><el-input
            v-model="form.password"
            type="password"
            show-password
            autocomplete="new-password"
            maxlength="32"
            placeholder="6 至 32 个字符"
        /></el-form-item>
        <el-form-item label="昵称"
          ><el-input
            v-model.trim="form.nickname"
            maxlength="32"
            placeholder="选填"
        /></el-form-item>
        <el-alert
          v-if="form.role === 'MERCHANT'"
          title="创建后，请在商品目录的店铺页绑定店主并上线。"
          type="info"
          :closable="false"
        />
        <div class="actions">
          <el-button @click="visible = false">取消</el-button
          ><el-button type="primary" native-type="submit" :loading="busy"
            >确认创建</el-button
          >
        </div>
      </el-form>
    </el-drawer>
  </section>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElDrawer,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElRadioButton,
  ElRadioGroup,
  ElSelect,
  ElTable,
  ElTableColumn,
  ElTag,
} from 'element-plus'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { RefreshCw, UserPlus, Users, Search } from '@lucide/vue'
import http from '../api'
const roles = { ADMIN: '管理员', MERCHANT: '商家', BUYER: '买家' }
const loading = ref(false),
  busy = ref(false),
  visible = ref(false),
  error = ref(''),
  users = ref([])
const keyword = ref(''),
  role = ref(''),
  status = ref(''),
  page = ref(1),
  size = 10
const filtered = computed(() =>
  users.value.filter(
    (u) =>
      (!role.value || u.role === role.value) &&
      (status.value === '' || u.status === status.value) &&
      [u.username, u.nickname, u.id]
        .join(' ')
        .toLowerCase()
        .includes(keyword.value.trim().replace(/^#/, '').toLowerCase()),
  ),
)
watch([keyword, role, status], () => (page.value = 1))
function reset() {
  keyword.value = ''
  role.value = ''
  status.value = ''
  page.value = 1
}
const initial = { username: '', password: '', nickname: '', role: 'MERCHANT' }
const form = reactive({ ...initial })
function clearForm() {
  Object.assign(form, initial)
}
onMounted(load)
let seq = 0
async function load() {
  const id = ++seq
  loading.value = true
  error.value = ''
  try {
    const data = await http.get('/users/admin/list')
    if (id !== seq) return
    users.value = data
    page.value = Math.max(
      1,
      Math.min(page.value, Math.ceil(filtered.value.length / size)),
    )
  } catch (e) {
    if (id === seq) error.value = e.message || '用户加载失败，请刷新'
  } finally {
    if (id === seq) loading.value = false
  }
}
async function createUser() {
  if (busy.value) return
  if (form.username.length < 3) return ElMessage.warning('用户名至少 3 个字符')
  if (!form.password.trim() || form.password.length < 6)
    return ElMessage.warning('密码至少 6 位且不能全为空格')
  busy.value = true
  try {
    const id = await http.post('/users/admin', {
      ...form,
      nickname: form.nickname || undefined,
    })
    ElMessage.success(
      form.role === 'MERCHANT'
        ? '商家账号 #' + id + ' 已创建，请前往商品目录绑定店主'
        : '买家账号 #' + id + ' 已创建',
    )
    visible.value = false
    clearForm()
    reset()
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
async function toggle(row) {
  if (busy.value) return
  const next = row.status === 1 ? 0 : 1,
    action = next ? '启用' : '禁用'
  busy.value = true
  try {
    await ElMessageBox.confirm(
      '确认' + action + '账号「' + row.username + '」(#' + row.id + ')？',
      '账号状态变更',
      {
        type: 'warning',
        cancelButtonText: '取消',
        confirmButtonText: '确认' + action,
      },
    )
    await http.post('/users/admin/' + row.id + '/status?status=' + next)
    ElMessage.success('已' + action)
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.bar,
.filters,
.identity,
h3,
.actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.bar,
.filters {
  flex-wrap: wrap;
  margin-bottom: 18px;
}
.bar h1 {
  margin-right: auto;
}
.bar :deep(.el-button + .el-button),
.actions :deep(.el-button + .el-button) {
  margin-left: 0;
}
.filters {
  border-bottom: 1px solid var(--hc-line);
  padding-bottom: 18px;
}
.filters .el-input {
  flex: 2 1 210px;
}
.filters .el-select {
  flex: 1 1 135px;
}
h3 {
  font-size: 15px;
}
h3 svg,
i {
  color: var(--hc-primary);
}
.identity {
  padding: 5px 0;
  overflow-wrap: anywhere;
}
i {
  display: grid;
  place-items: center;
  flex: none;
  width: 36px;
  height: 36px;
  font-weight: 700;
  font-style: normal;
  background: var(--hc-soft);
  border-radius: 50%;
}
small {
  display: block;
  color: var(--hc-muted);
}
.el-pagination,
.actions {
  margin-top: 20px;
  justify-content: flex-end;
}
</style>
