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
    <el-input v-model="query" type="textarea" placeholder="例：汇总今日待发货并列出低库存 SKU" style="margin-top:8px" />
    <el-button type="primary" style="margin-top:8px" :loading="running" @click="run">Agent 执行</el-button>
    <el-card v-if="steps.length" shadow="never" class="agent-steps">
      <template #header>工具步骤</template>
      <el-timeline>
        <el-timeline-item v-for="(s, i) in steps" :key="i" :timestamp="s.tool">
          <pre class="step-pre">{{ s.arguments }}
{{ s.resultSummary }}</pre>
        </el-timeline-item>
      </el-timeline>
    </el-card>
    <p v-if="reply" class="hint reply">{{ reply }}</p>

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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { getMerchantShopId } from '../api'

const props = defineProps({
  apiPrefix: { type: String, required: true },
  title: { type: String, default: '店铺 Agent' },
  passShopId: { type: Boolean, default: true }
})

const profile = reactive({ agentName: '', focusSummary: '' })
const profileEdit = reactive({ agentName: '', focusSummary: '' })
const skills = ref([])
const templates = ref([])
const permissions = ref([])
const query = ref('')
const reply = ref('')
const steps = ref([])
const running = ref(false)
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

onMounted(load)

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
  if (!query.value?.trim()) {
    ElMessage.warning('请输入指令')
    return
  }
  running.value = true
  steps.value = []
  reply.value = ''
  try {
    currentShopId.value = getMerchantShopId()
    const body = { query: query.value.trim() }
    if (props.passShopId && currentShopId.value) body.shopId = currentShopId.value
    const res = await http.post(`${props.apiPrefix}/run`, body, { timeout: 300000 })
    reply.value = res.reply
    steps.value = res.steps || []
    if (res.agentName) profile.agentName = res.agentName
  } catch (e) {
    ElMessage.error(e.message || 'Agent 执行失败')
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
.agent-steps { margin-top: 12px; }
.step-pre { font-size: 12px; white-space: pre-wrap; margin: 0; }
.reply { margin-top: 8px; }
.perm-cat { margin: 8px 0 4px; font-size: 14px; }
.perm-row { display: flex; justify-content: space-between; align-items: center; padding: 6px 0; }
</style>
