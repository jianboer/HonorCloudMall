<template>
  <section>
    <div class="bar">
      <h1 class="page-title">角色权限</h1>
      <el-button
        :icon="RefreshCw"
        :loading="loading"
        :disabled="busy"
        @click="refresh"
        >刷新</el-button
      ><el-button
        type="primary"
        :icon="Plus"
        :disabled="busy || loading"
        @click="dialog = true"
        >新增角色</el-button
      >
    </div>
    <el-alert v-if="error" type="error" :title="error" :closable="false" />
    <div v-else class="layout" v-loading="loading">
      <el-card>
        <template #header
          ><strong
            ><ShieldCheck :size="18" />角色列表
            <el-tag>{{ roles.length }}</el-tag></strong
          ></template
        >
        <el-input
          v-model="keyword"
          :prefix-icon="Search"
          clearable
          placeholder="查找角色名称或编码"
        />
        <button
          v-for="r in matches"
          :key="r.id"
          class="role"
          :disabled="busy"
          :aria-pressed="r.id === current?.id"
          @click="select(r)"
        >
          <span
            >{{ r.name }}<small>{{ r.code }}</small></span
          ><ChevronRight :size="16" />
        </button>
        <el-empty
          v-if="!matches.length"
          :image-size="60"
          description="暂无匹配角色"
        />
      </el-card>
      <el-card>
        <template #header
          ><strong
            ><ListChecks :size="18" />菜单授权
            <el-tag v-if="current">{{ current.name }}</el-tag></strong
          ></template
        >
        <el-empty v-if="!current" description="请选择角色" />
        <el-skeleton v-else-if="fetching" :rows="6" animated />
        <el-result
          v-else-if="problem"
          icon="warning"
          title="授权加载失败"
          :sub-title="problem"
          ><template #extra
            ><el-button @click="read(current)">重试</el-button></template
          ></el-result
        >
        <template v-else>
          <div class="summary">
            已选 {{ checked.length }} 项
            <span v-if="dirty"
              >新增 {{ added.length }} 项，移除 {{ removed.length }} 项</span
            >
          </div>
          <el-checkbox-group v-model="checked" :disabled="busy">
            <div v-for="group in groups" :key="group.scope" class="group">
              <div class="scope">
                <b>{{ scopes[group.scope] || group.scope }}</b
                ><el-button
                  link
                  type="primary"
                  :disabled="busy"
                  @click="toggle(group)"
                  >{{ all(group) ? '取消全选' : '本组全选' }}</el-button
                >
              </div>
              <div class="grid">
                <el-checkbox
                  v-for="menu in group.items"
                  :key="menu.id"
                  :value="menu.id"
                  ><span>{{ menu.title }}</span
                  ><small>{{ menu.path }}</small></el-checkbox
                >
              </div>
            </div>
          </el-checkbox-group>
          <div class="actions">
            <el-button
              :disabled="!dirty || busy"
              @click="checked = [...original]"
              >撤销修改</el-button
            ><el-button type="primary" :disabled="!dirty || busy" @click="save"
              >保存授权</el-button
            >
          </div>
        </template>
      </el-card>
    </div>
    <el-dialog
      v-model="dialog"
      title="新增角色"
      width="min(420px,92vw)"
      :close-on-click-modal="false"
      :show-close="!busy"
      :close-on-press-escape="!busy"
      @closed="resetRole"
    >
      <el-form label-position="top" :disabled="busy" @submit.prevent="add">
        <el-form-item label="角色编码" required
          ><el-input v-model.trim="code" placeholder="输入唯一编码"
        /></el-form-item>
        <el-form-item label="角色名称" required
          ><el-input v-model.trim="name" placeholder="输入角色名称"
        /></el-form-item>
        <div class="actions">
          <el-button @click="dialog = false">取消</el-button
          ><el-button type="primary" native-type="submit" :loading="busy"
            >确认新增</el-button
          >
        </div>
      </el-form>
    </el-dialog>
  </section>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElCheckbox,
  ElCheckboxGroup,
  ElDialog,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElResult,
  ElSkeleton,
  ElTag,
} from 'element-plus'
import { computed, ref, onMounted } from 'vue'
import { onBeforeRouteLeave } from 'vue-router'
import {
  ShieldCheck,
  RefreshCw,
  Plus,
  Search,
  ListChecks,
  ChevronRight,
} from '@lucide/vue'
import http from '../api'
const base = '/users/admin/rbac/'
const roles = ref([]),
  menus = ref([]),
  current = ref(null),
  checked = ref([]),
  original = ref([])
const loading = ref(false),
  fetching = ref(false),
  busy = ref(false),
  error = ref(''),
  problem = ref('')
const keyword = ref(''),
  dialog = ref(false),
  code = ref(''),
  name = ref('')
const matches = computed(() =>
  roles.value.filter((r) =>
    (r.name + ' ' + r.code)
      .toLowerCase()
      .includes(keyword.value.trim().toLowerCase()),
  ),
)
const scopes = {
  PLATFORM: '管理端',
  ADMIN: '管理端',
  MERCHANT: '卖家端',
  BUYER: '买家端',
}
const groups = computed(() =>
  Array.from(new Set(menus.value.map((m) => m.scope)), (scope) => ({
    scope,
    items: menus.value.filter((m) => m.scope === scope),
  })),
)
const added = computed(() =>
  checked.value.filter((id) => !original.value.includes(id)),
)
const removed = computed(() =>
  original.value.filter((id) => !checked.value.includes(id)),
)
const dirty = computed(() => added.value.length + removed.value.length > 0)
const all = (g) => g.items.every((m) => checked.value.includes(m.id))
function toggle(g) {
  const ids = g.items.map((m) => m.id)
  checked.value = all(g)
    ? checked.value.filter((id) => !ids.includes(id))
    : [...new Set([...checked.value, ...ids])]
}
async function discard() {
  if (!dirty.value) return true
  try {
    await ElMessageBox.confirm(
      '「' + current.value.name + '」的菜单授权尚未保存，确定放弃修改？',
      '未保存的授权',
      {
        confirmButtonText: '放弃修改',
        cancelButtonText: '继续编辑',
        type: 'warning',
      },
    )
    return true
  } catch {
    return false
  }
}
onBeforeRouteLeave((to) => to.path === '/login' || discard())
let seq = 0
async function read(role) {
  const id = ++seq
  current.value = role
  original.value = []
  checked.value = []
  problem.value = ''
  fetching.value = true
  try {
    const data = await http.get(base + 'role-menus', {
      params: { roleId: role.id },
    })
    if (id !== seq) return
    if (!Array.isArray(data)) throw Error('未能读取菜单列表')
    original.value = data
    checked.value = [...data]
  } catch (e) {
    if (id === seq) problem.value = e.message || '请稍后重试'
  } finally {
    if (id === seq) fetching.value = false
  }
}
async function select(role) {
  if (current.value?.id === role.id || !(await discard())) return
  await read(role)
}
async function load(preferred) {
  loading.value = true
  error.value = ''
  try {
    const [rs, ms] = await Promise.all([
      http.get(base + 'roles'),
      http.get(base + 'menus'),
    ])
    roles.value = rs
    menus.value = ms
    const role = rs.find((r) => r.code === preferred) || rs[0]
    if (role) await read(role)
    else {
      seq++
      current.value = null
      original.value = []
      checked.value = []
    }
  } catch (e) {
    error.value = e.message || '加载失败，请刷新'
  } finally {
    loading.value = false
  }
}
onMounted(() => load())
async function refresh() {
  if (await discard()) await load(current.value?.code)
}
function resetRole() {
  code.value = ''
  name.value = ''
}
async function add() {
  if (busy.value) return
  if (!code.value || !name.value) return ElMessage.warning('请填写编码和名称')
  if (
    roles.value.some((r) => r.code.toUpperCase() === code.value.toUpperCase())
  )
    return ElMessage.warning('角色编码已存在')
  if (!(await discard())) return
  busy.value = true
  try {
    const key = code.value
    await http.post(base + 'roles', null, {
      params: { code: key, name: name.value },
    })
    dialog.value = false
    keyword.value = ''
    ElMessage.success('已新增角色')
    await load(key)
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
function describe(ids) {
  return ids
    .map((id) => {
      const m = menus.value.find((m) => m.id === id)
      return m ? (scopes[m.scope] || m.scope) + ' / ' + m.title : '#' + id
    })
    .join('、')
}
async function save() {
  if (busy.value || fetching.value || problem.value || !dirty.value) return
  busy.value = true
  try {
    const changes = ['确认更新「' + current.value.name + '」的菜单授权？']
    if (added.value.length) changes.push('新增 ' + describe(added.value))
    if (removed.value.length) changes.push('移除 ' + describe(removed.value))
    if (!checked.value.length) changes.push('将清空该角色的全部菜单授权。')
    await ElMessageBox.confirm(changes.join(' '), '核对权限变更', {
      type: 'warning',
      confirmButtonText: '确认保存',
      cancelButtonText: '返回编辑',
      customClass: 'menu-confirm',
    })
    await http.post(base + 'role-menus', {
      roleId: current.value.id,
      menuIds: [...checked.value],
    })
    original.value = [...checked.value]
    ElMessage.success('授权已保存')
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.bar,
strong,
.scope,
.actions,
.role,
.summary {
  display: flex;
  align-items: center;
  gap: 10px;
}
.bar {
  flex-wrap: wrap;
  margin-bottom: 18px;
}
.bar h1 {
  margin-right: auto;
}
.bar :deep(.el-button + .el-button) {
  margin-left: 0;
}
.layout {
  display: grid;
  grid-template-columns: minmax(210px, 26%) minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}
strong svg,
.summary span {
  color: var(--hc-primary);
}
.role {
  width: 100%;
  border: 1px solid transparent;
  border-radius: 9px;
  background: transparent;
  padding: 11px;
  text-align: left;
  cursor: pointer;
  font: inherit;
  font-size: 14px;
  color: inherit;
  margin-top: 8px;
  justify-content: space-between;
  overflow-wrap: anywhere;
}
.role:hover,
.role[aria-pressed='true'] {
  background: var(--hc-soft);
  color: var(--hc-strong);
}
.role[aria-pressed='true'] {
  border-color: var(--el-color-primary-light-7);
  font-weight: 600;
}
small {
  display: block;
  color: var(--hc-muted);
  margin-top: 3px;
  font-size: 12px;
}
.scope,
.summary {
  justify-content: space-between;
  font-size: 14px;
}
.scope {
  background: var(--hc-bg);
  border-radius: 8px;
  padding: 6px 12px;
  margin: 16px 0 8px;
}
.grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(min(175px, 100%), 1fr));
  gap: 5px;
}
.grid .el-checkbox {
  height: auto;
  padding: 8px;
  margin: 0;
}
.grid :deep(.el-checkbox__label) {
  white-space: normal;
  overflow-wrap: anywhere;
}
.actions {
  justify-content: flex-end;
  margin-top: 20px;
}
:global(.menu-confirm .el-message-box__message) {
  max-height: 45vh;
  overflow: auto;
  overflow-wrap: anywhere;
}
@media (max-width: 900px) {
  .layout {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
