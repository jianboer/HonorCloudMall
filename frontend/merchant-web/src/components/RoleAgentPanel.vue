<template>
  <el-card shadow="never" class="agent-card">
    <div class="agent-head">
      <div>
        <h3>{{ profile.agentName || title }}</h3>
        <p class="hint">{{ profile.focusSummary || '配置 Skill 与权限后，用自然语言让 Agent 查单、发货、看库存。' }}</p>
      </div>
      <div class="agent-actions-top">
        <el-button size="small" @click="openPermDlg">权限</el-button>
        <el-button size="small" @click="openProfileDlg">画像</el-button>
        <el-button size="small" type="primary" plain @click="openSkillDlg">+ Skill</el-button>
      </div>
    </div>
    <p v-if="passShopId && currentShopId" class="hint">当前店铺 shopId：{{ currentShopId }}</p>
    <div class="skill-row">
      <el-tag v-for="s in skills" :key="s.id" closable @close="removeSkill(s.id)">{{ s.title }}</el-tag>
    </div>
    <div class="chat-toolbar">
      <span class="hint">对话记录自动保存，离开后再回来可继续查看</span>
      <el-button v-if="history.length" size="small" link type="danger" @click="clearHistory">清空</el-button>
    </div>
    <div v-if="history.length" ref="chatLogRef" class="chat-log">
      <div v-for="turn in history" :key="turn.id" class="chat-turn">
        <div class="chat-bubble user">
          <div class="chat-meta">我 · {{ formatTime(turn.at) }}</div>
          <div class="chat-text">{{ turn.query }}</div>
        </div>
        <div class="chat-bubble agent">
          <div class="chat-meta">{{ profile.agentName || title }}</div>
          <div class="chat-text">{{ turn.reply || '（无回复）' }}</div>
          <el-collapse v-if="turn.steps?.length" class="chat-steps">
            <el-collapse-item :title="`工具步骤（${turn.steps.length}）`" :name="turn.id">
              <pre v-for="(s, i) in turn.steps" :key="i" class="step-pre">{{ s.tool }}
{{ s.arguments }}
{{ s.resultSummary }}</pre>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>
    </div>
    <el-input v-model="query" type="textarea" placeholder="例：汇总今日待发货并列出低库存 SKU" style="margin-top:8px" @input="persistDraft" />
    <el-button type="primary" style="margin-top:8px" :loading="running" @click="run">Agent 执行</el-button>

    <el-dialog v-model="profileDlg" title="Agent 画像" width="420px" append-to-body>
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="profileEdit.agentName" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="profileEdit.focusSummary" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button type="primary" @click="saveProfile">保存</el-button></template>
    </el-dialog>
    <el-dialog v-model="permDlg" title="工具权限" width="520px" append-to-body>
      <div v-loading="permLoading">
        <template v-if="permissions.length">
          <template v-for="group in permGroups" :key="group.name">
            <h4 class="perm-cat">{{ group.name }}</h4>
            <div v-for="p in group.items" :key="p.toolName" class="perm-row">
              <span>{{ p.label }}</span>
              <el-switch v-model="p.enabled" />
            </div>
          </template>
        </template>
        <p v-else class="hint">暂无权限项（请确认 migrate-v2.4 与 search-service）</p>
      </div>
      <template #footer><el-button type="primary" @click="savePerms">保存</el-button></template>
    </el-dialog>
    <el-dialog v-model="skillDlg" title="添加 Skill" width="440px" append-to-body>
      <el-form label-width="80px">
        <el-form-item label="模板">
          <el-select v-model="skillForm.skillCode" style="width:100%" @change="applyTpl">
            <el-option v-for="t in templates" :key="t.skillCode" :label="t.title" :value="t.skillCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="skillForm.title" /></el-form-item>
        <el-form-item v-if="skillForm.skillCode === 'CUSTOM'" label="说明">
          <el-input v-model="skillForm.note" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="skillDlg = false">取消</el-button>
        <el-button type="primary" :loading="skillSaving" @click="saveSkill">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http, { getMerchantShopId } from '../api'

const props = defineProps({
  apiPrefix: { type: String, required: true },
  title: { type: String, default: '店铺 Agent' },
  passShopId: { type: Boolean, default: true }
})

const HISTORY_LIMIT = 40
const chatLogRef = ref(null)
const history = ref([])
const profile = reactive({ agentName: '', focusSummary: '' })
const profileEdit = reactive({ agentName: '', focusSummary: '' })
const skills = ref([])
const templates = ref([])
const permissions = ref([])
const query = ref('')
const running = ref(false)

function storageKey(suffix) {
  const uid = localStorage.getItem('userId') || localStorage.getItem('username') || 'merchant'
  const scope = props.apiPrefix.replace(/\W+/g, '_')
  return `hc_role_agent_${scope}_${suffix}_${uid}`
}

function loadHistory() {
  try {
    const list = JSON.parse(localStorage.getItem(storageKey('history')) || '[]')
    history.value = Array.isArray(list) ? list : []
  } catch {
    history.value = []
  }
  try {
    query.value = localStorage.getItem(storageKey('draft')) || ''
  } catch { /* ignore */ }
}

function persistHistory() {
  try {
    localStorage.setItem(storageKey('history'), JSON.stringify(history.value.slice(-HISTORY_LIMIT)))
  } catch { /* quota */ }
}

function persistDraft() {
  try {
    localStorage.setItem(storageKey('draft'), query.value || '')
  } catch { /* ignore */ }
}

function formatTime(ts) {
  try { return new Date(ts).toLocaleString() } catch { return '' }
}

async function pushTurn(turn) {
  history.value.push(turn)
  if (history.value.length > HISTORY_LIMIT) history.value = history.value.slice(-HISTORY_LIMIT)
  persistHistory()
  await nextTick()
  if (chatLogRef.value) chatLogRef.value.scrollTop = chatLogRef.value.scrollHeight
}

function buildLlmHistory() {
  const out = []
  for (const turn of history.value.slice(-8)) {
    if (!turn?.query) continue
    out.push({ role: 'user', content: turn.query })
    if (turn.reply) out.push({ role: 'assistant', content: turn.reply })
  }
  return out
}

async function clearHistory() {
  try {
    await ElMessageBox.confirm('确定清空本机 Agent 对话记录？', '清空记录', { type: 'warning' })
  } catch { return }
  history.value = []
  persistHistory()
}
const profileDlg = ref(false)
const permDlg = ref(false)
const permLoading = ref(false)
const skillDlg = ref(false)
const skillSaving = ref(false)
const skillForm = reactive({ skillCode: 'SHIP_FIRST', title: '', note: '' })
const currentShopId = ref(getMerchantShopId())

const permGroups = computed(() => {
  const map = {}
  for (const p of permissions.value) {
    if (!map[p.category]) map[p.category] = []
    map[p.category].push(p)
  }
  return Object.entries(map).map(([name, items]) => ({ name, items }))
})

onMounted(async () => {
  loadHistory()
  await load()
  await nextTick()
  if (chatLogRef.value) chatLogRef.value.scrollTop = chatLogRef.value.scrollHeight
})

async function load() {
  try {
    templates.value = await http.get(`${props.apiPrefix}/templates`)
    const p = await http.get(`${props.apiPrefix}/profile`)
    profile.agentName = p.agentName
    profile.focusSummary = p.focusSummary || ''
    skills.value = await http.get(`${props.apiPrefix}/skills`)
  } catch (e) {
    ElMessage.error(e.message || 'Agent 加载失败')
  }
}

function openProfileDlg() {
  profileEdit.agentName = profile.agentName
  profileEdit.focusSummary = profile.focusSummary
  profileDlg.value = true
}

async function saveProfile() {
  try {
    const p = await http.post(`${props.apiPrefix}/profile`, profileEdit)
    profile.agentName = p.agentName
    profile.focusSummary = p.focusSummary || ''
    profileDlg.value = false
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error(e?.message || '保存失败')
  }
}

async function openPermDlg() {
  permDlg.value = true
  permLoading.value = true
  try {
    const list = await http.get(`${props.apiPrefix}/permissions`)
    permissions.value = Array.isArray(list) ? list : []
  } catch (e) {
    permissions.value = []
    ElMessage.warning(e?.message || '权限加载失败')
  } finally {
    permLoading.value = false
  }
}

async function savePerms() {
  try {
    await http.post(`${props.apiPrefix}/permissions`, {
      permissions: permissions.value.map((p) => ({ toolName: p.toolName, enabled: p.enabled }))
    })
    permDlg.value = false
    ElMessage.success('权限已保存')
  } catch (e) {
    ElMessage.error(e?.message || '保存权限失败')
  }
}

function openSkillDlg() {
  skillForm.skillCode = templates.value[0]?.skillCode || 'SHIP_FIRST'
  applyTpl()
  skillDlg.value = true
}

function applyTpl() {
  const t = templates.value.find((x) => x.skillCode === skillForm.skillCode)
  skillForm.title = (t?.title || skillForm.skillCode || '自定义 Skill').trim()
}

async function saveSkill() {
  const title = (skillForm.title || '').trim()
  if (!skillForm.skillCode) {
    ElMessage.warning('请选择 Skill 模板')
    return
  }
  if (!title) {
    ElMessage.warning('请填写名称')
    return
  }
  skillSaving.value = true
  try {
    const config = skillForm.skillCode === 'CUSTOM' ? { note: skillForm.note } : {}
    await http.post(`${props.apiPrefix}/skills`, {
      skillCode: skillForm.skillCode,
      title,
      config,
      enabled: true,
      sortOrder: 0
    })
    skillDlg.value = false
    skills.value = await http.get(`${props.apiPrefix}/skills`)
    ElMessage.success('Skill 已保存')
  } catch (e) {
    ElMessage.error(e?.message || '保存 Skill 失败（请确认已执行 migrate-v2.4.sql）')
  } finally {
    skillSaving.value = false
  }
}

async function removeSkill(id) {
  try {
    await http.delete(`${props.apiPrefix}/skills`, { params: { id } })
    skills.value = await http.get(`${props.apiPrefix}/skills`)
  } catch (e) {
    ElMessage.error(e?.message || '删除失败')
  }
}

async function run() {
  const q = query.value?.trim()
  if (!q) {
    ElMessage.warning('请输入指令')
    return
  }
  running.value = true
  try {
    currentShopId.value = getMerchantShopId()
    const body = { query: q, history: buildLlmHistory() }
    if (props.passShopId && currentShopId.value) body.shopId = currentShopId.value
    const res = await http.post(`${props.apiPrefix}/run`, body, { timeout: 300000 })
    if (res.agentName) profile.agentName = res.agentName
    await pushTurn({
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
      at: Date.now(),
      query: q,
      reply: res.reply || '',
      steps: (res.steps || []).map((s) => ({
        tool: s.tool,
        arguments: typeof s.arguments === 'string' ? s.arguments : JSON.stringify(s.arguments || {}),
        resultSummary: s.resultSummary
      }))
    })
    persistDraft()
  } catch (e) {
    ElMessage.error(e.message || 'Agent 执行失败')
    await pushTurn({
      id: `${Date.now()}-err`,
      at: Date.now(),
      query: q,
      reply: e.message || 'Agent 执行失败',
      steps: []
    })
  } finally {
    running.value = false
  }
}
</script>

<style scoped>
.agent-card { margin-top: 16px; }
.agent-head { display: flex; justify-content: space-between; gap: 12px; flex-wrap: wrap; }
.agent-head h3 { margin: 0 0 4px; }
.hint { font-size: 13px; color: var(--hc-muted, #666); }
.agent-actions-top { display: flex; gap: 8px; flex-wrap: wrap; }
.skill-row { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; }
.chat-toolbar { display: flex; justify-content: space-between; align-items: center; gap: 8px; margin-top: 10px; }
.chat-log {
  margin-top: 8px; max-height: 360px; overflow-y: auto; padding: 10px;
  border: 1px solid var(--el-border-color-lighter); border-radius: 10px; background: #fafafa;
}
.chat-turn { margin-bottom: 12px; }
.chat-bubble { padding: 8px 10px; border-radius: 10px; margin-bottom: 6px; }
.chat-bubble.user { background: #eff6ff; margin-left: 10%; }
.chat-bubble.agent { background: #fff; border: 1px solid var(--el-border-color-extra-light); margin-right: 6%; }
.chat-meta { font-size: 12px; color: var(--hc-muted, #666); margin-bottom: 4px; }
.chat-text { font-size: 14px; white-space: pre-wrap; word-break: break-word; }
.chat-steps { margin-top: 6px; }
.step-pre { font-size: 12px; white-space: pre-wrap; margin: 0 0 8px; }
.perm-cat { margin: 8px 0 4px; font-size: 14px; }
.perm-row { display: flex; justify-content: space-between; align-items: center; padding: 6px 0; }
</style>
