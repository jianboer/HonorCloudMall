<template>
  <div class="service-area">
    <ServiceHeader
      title="智慧服务"
      subtitle="以旧换新 · 保修管家 · 场景购 · 导购 Agent · 任务成长"
    />
    <el-tabs class="service-panel" v-model="tab" @tab-change="syncTab">
      <el-tab-pane label="以旧换新" name="tradein"
        ><p class="service-summary">{{ tips.tradein }}</p>
        <el-card>
          <el-form
            :model="tradeIn"
            label-width="100px"
            style="max-width: 480px"
          >
            <el-form-item label="旧机型"
              ><el-input
                v-model="tradeIn.deviceModel"
                placeholder="如：荣耀 Magic 手机"
            /></el-form-item>
            <el-form-item label="成色">
              <el-select v-model="tradeIn.conditionGrade" style="width: 100%">
                <el-option label="S 全新" value="S" />
                <el-option label="A 良好" value="A" />
                <el-option label="B 一般" value="B" />
                <el-option label="C 较差" value="C" />
              </el-select>
            </el-form-item>
            <el-form-item label="磕碰损坏"
              ><el-switch v-model="tradeIn.hasDamage"
            /></el-form-item>
            <el-button
              type="primary"
              :loading="quoting"
              :disabled="!tradeIn.deviceModel.trim()"
              @click="quoteTradeIn"
              >立即估价</el-button
            >
          </el-form>
          <el-alert
            v-if="lastQuote"
            type="success"
            :title="`回收估价 ¥${lastQuote.quoteAmount}，有效期至 ${lastQuote.expireAt}`"
            show-icon
            style="margin-top: 12px"
          />
          <el-button
            v-if="lastQuote"
            link
            type="primary"
            @click="router.push('/cart')"
            >去购物车选择抵扣 →</el-button
          >
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="保修管家" name="devices"
        ><p class="service-summary">{{ tips.devices }}</p>
        <el-table
          empty-text="暂无设备，确认收货后可查看保修档案"
          :data="devices"
          v-loading="loadingDevices"
        >
          <el-table-column prop="deviceName" label="设备" />
          <el-table-column prop="orderNo" label="订单" width="140" />
          <el-table-column label="保修至" width="120">
            <template #default="{ row }">{{ row.warrantyEnd || '—' }}</template>
          </el-table-column>
          <el-table-column label="绑定 SN/IMEI" min-width="200">
            <template #default="{ row }">
              <el-input
                v-model="bindForms[row.id].serialNo"
                placeholder="SN"
                size="small"
                style="width: 45%"
              />
              <el-input
                v-model="bindForms[row.id].imei"
                placeholder="IMEI"
                size="small"
                style="width: 45%; margin-left: 4px"
              />
              <el-button
                size="small"
                link
                type="primary"
                @click="bindDevice(row.id)"
                >保存</el-button
              >
            </template>
          </el-table-column>
        </el-table>
        <p class="hint">确认收货后将自动创建设备档案与 1 年质保。</p>
      </el-tab-pane>
      <el-tab-pane label="故障自检" name="diag"
        ><p class="service-summary">{{ tips.diag }}</p>
        <el-card v-if="diagNode">
          <p>
            <b>{{ diagNode.question }}</b>
          </p>
          <div class="opt-row">
            <el-button
              v-for="o in diagNode.options"
              :key="o.label"
              @click="pickDiag(o)"
              >{{ o.label }}</el-button
            >
          </div>
        </el-card>
        <el-input
          v-model="diagOrderNo"
          placeholder="关联订单号（提交售后用）"
          style="max-width: 280px; margin-top: 12px"
        />
        <el-alert
          v-if="diagResult"
          type="warning"
          :title="diagResult.faultType"
          :description="diagResult.suggestedReason"
          show-icon
          style="margin-top: 12px"
        />
        <el-button
          v-if="diagResult"
          type="primary"
          style="margin-top: 8px"
          @click="submitDiagAftersale"
          >确认并提交售后</el-button
        >
      </el-tab-pane>
      <el-tab-pane label="场景购" name="scene"
        ><p class="service-summary">{{ tips.scene }}</p>
        <el-empty v-if="!bundles.length" description="暂无可选套装" /><el-row
          :gutter="16"
        >
          <el-col v-for="b in bundles" :key="b.id" :xs="24" :sm="12">
            <el-card shadow="hover" class="scene-kit">
              <h3>{{ b.title }}</h3>
              <p class="hint">{{ b.subtitle }}</p>
              <p class="price">套装价 ¥{{ b.bundlePrice }}</p>
              <ul>
                <li v-for="it in b.items" :key="it.skuId">
                  {{ it.productName }} ×{{ it.quantity }}
                </li>
              </ul>
              <el-button type="primary" @click="addBundleToCart(b)"
                >一键加购</el-button
              >
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      <el-tab-pane label="导购 Agent" name="ai"
        ><p class="service-summary">{{ tips.ai }}</p>
        <el-card shadow="never" class="agent-card">
          <div class="agent-head">
            <div>
              <h3>{{ agentProfile.agentName || '荣耀导购 Agent' }}</h3>
              <p class="hint">
                {{
                  agentProfile.focusSummary ||
                  '登录后可保存 Skill，让推荐更符合你的购物习惯。'
                }}
              </p>
            </div>
            <div v-if="loggedIn" class="agent-head-actions">
              <el-button size="small" @click="openPermDlg">权限设置</el-button>
              <el-button size="small" @click="openProfileDlg"
                >编辑画像</el-button
              >
            </div>
          </div>
          <div v-if="loggedIn" class="skill-row">
            <span class="skill-label">我的 Skill</span>
            <el-tag
              v-for="s in agentSkills"
              :key="s.id"
              closable
              :type="s.enabled ? 'primary' : 'info'"
              @close="removeSkill(s.id)"
            >
              {{ s.title }}
            </el-tag>
            <el-button size="small" type="primary" plain @click="openSkillDlg"
              >+ 添加 Skill</el-button
            >
          </div>
          <el-alert
            v-else
            type="info"
            :closable="false"
            show-icon
            title="登录后可为 Agent 保存偏好 Skill（如看重价格、常逛品类）"
            style="margin-top: 8px"
          />
        </el-card>
        <div class="chat-toolbar">
          <span class="hint">对话记录会自动保存，离开后再回来可继续查看</span>
          <el-button
            v-if="agentHistory.length"
            size="small"
            link
            type="danger"
            @click="clearAgentHistory"
            >清空记录</el-button
          >
        </div>
        <div v-if="agentHistory.length" ref="chatLogRef" class="chat-log">
          <div v-for="turn in agentHistory" :key="turn.id" class="chat-turn">
            <div class="chat-bubble user">
              <div class="chat-meta">
                我 · {{ formatChatTime(turn.at) }} ·
                {{ turn.type === 'run' ? '执行' : '推荐' }}
              </div>
              <div class="chat-text">{{ turn.query }}</div>
            </div>
            <div class="chat-bubble agent">
              <div class="chat-meta">
                {{ agentProfile.agentName || '导购 Agent'
                }}<span v-if="turn.mode"> · {{ turn.mode }}</span>
              </div>
              <div class="chat-text">{{ turn.reply || '（无回复）' }}</div>
              <p v-if="turn.appliedSkills?.length" class="hint">
                应用 Skill：{{ turn.appliedSkills.join('、') }}
              </p>
              <el-collapse v-if="turn.steps?.length" class="chat-steps">
                <el-collapse-item
                  :title="`工具步骤（${turn.steps.length}）`"
                  :name="turn.id"
                >
                  <el-timeline>
                    <el-timeline-item
                      v-for="(s, i) in turn.steps"
                      :key="i"
                      :timestamp="s.tool"
                    >
                      <p class="hint">{{ s.arguments }}</p>
                      <pre class="step-result">{{ s.resultSummary }}</pre>
                    </el-timeline-item>
                  </el-timeline>
                </el-collapse-item>
              </el-collapse>
              <el-row
                v-if="turn.recommendations?.length"
                :gutter="12"
                style="margin-top: 8px"
              >
                <el-col
                  v-for="p in turn.recommendations"
                  :key="p.productId || p.id"
                  :xs="12"
                  :sm="8"
                >
                  <ProductCard
                    :cover-url="p.coverUrl"
                    :name="p.name"
                    :subtitle="p.subtitle"
                    :price="p.minPrice"
                    @click="router.push(`/products/${p.productId || p.id}`)"
                  />
                </el-col>
              </el-row>
            </div>
          </div>
        </div>
        <el-empty
          v-else
          description="还没有对话，输入需求后点推荐或执行"
          :image-size="72"
        />
        <div v-if="!aiQuery" class="prompt-list">
          <el-button
            v-for="prompt in [
              '推荐 2000 元以内的拍照手机',
              '通勤用的降噪耳机怎么选？',
              '帮我挑一台适合记笔记的平板',
            ]"
            :key="prompt"
            round
            @click="fillPrompt(prompt)"
            >{{ prompt }}</el-button
          >
        </div>
        <el-input
          v-model="aiQuery"
          type="textarea"
          :rows="3"
          placeholder="例：2000以内、拍照好、能打游戏的 / 把 sku 101 加入购物车并下单"
          style="margin-top: 12px"
          @input="persistAgentDraft"
        />
        <div class="agent-actions">
          <el-button type="primary" :loading="agentChatting" @click="askAi"
            >Agent 推荐</el-button
          >
          <el-button
            v-if="loggedIn"
            type="warning"
            :loading="agentRunning"
            @click="runAgent"
            >Agent 执行（可下单）</el-button
          >
          <el-button v-if="loggedIn && lastChatTurn" @click="learnSkill"
            >将上次需求存为 Skill</el-button
          >
        </div>
        <el-dialog
          v-model="profileDlg"
          title="Agent 画像"
          width="420px"
          append-to-body
        >
          <el-form label-width="80px">
            <el-form-item label="名称"
              ><el-input v-model="profileEdit.agentName"
            /></el-form-item>
            <el-form-item label="购物偏好"
              ><el-input
                v-model="profileEdit.focusSummary"
                type="textarea"
                placeholder="如：学生党、看重性价比、常买数码"
            /></el-form-item>
          </el-form>
          <template #footer>
            <el-button type="primary" @click="saveAgentProfile">保存</el-button>
          </template>
        </el-dialog>
        <el-dialog
          v-model="permDlg"
          title="Agent 工具权限"
          width="520px"
          append-to-body
        >
          <p class="hint">
            关闭后 Agent
            将无法调用对应工具。普通下单与模拟支付默认开启；秒杀/限时购等敏感操作默认关闭。
          </p>
          <div v-loading="permLoading">
            <el-empty
              v-if="!permLoading && !agentPermissions.length"
              description="暂无权限项，请确认已登录且 search-service 正常"
            />
            <template v-for="group in permGroups" :key="group.name">
              <h4 class="perm-cat">{{ group.name }}</h4>
              <div v-for="p in group.items" :key="p.toolName" class="perm-row">
                <div class="perm-text">
                  <span class="perm-label">{{ p.label }}</span>
                  <span class="hint">{{ p.description }}</span>
                </div>
                <el-switch v-model="p.enabled" />
              </div>
            </template>
          </div>
          <template #footer>
            <el-button @click="permDlg = false">取消</el-button>
            <el-button
              type="primary"
              :disabled="!agentPermissions.length"
              @click="saveAgentPermissions"
              >保存</el-button
            >
          </template>
        </el-dialog>
        <el-dialog
          v-model="skillDlg"
          title="添加 Skill"
          width="480px"
          append-to-body
        >
          <el-form label-width="90px">
            <el-form-item label="模板">
              <el-select
                v-model="skillForm.skillCode"
                style="width: 100%"
                @change="applyTemplate"
              >
                <el-option
                  v-for="t in skillTemplates"
                  :key="t.skillCode"
                  :label="t.title"
                  :value="t.skillCode"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="显示名"
              ><el-input v-model="skillForm.title"
            /></el-form-item>
            <el-form-item
              v-if="skillForm.skillCode === 'BUDGET_CAP'"
              label="预算上限"
            >
              <el-input-number v-model="skillForm.maxPrice" :min="1" />
            </el-form-item>
            <el-form-item
              v-if="skillForm.skillCode === 'CATEGORY_FOCUS'"
              label="品类/关键词"
            >
              <el-input
                v-model="skillForm.keyword"
                placeholder="如：耳机、平板"
              />
            </el-form-item>
            <el-form-item
              v-if="skillForm.skillCode === 'CUSTOM'"
              label="偏好说明"
            >
              <el-input v-model="skillForm.note" type="textarea" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="skillDlg = false">取消</el-button>
            <el-button type="primary" :loading="skillSaving" @click="saveSkill"
              >保存 Skill</el-button
            >
          </template>
        </el-dialog>
      </el-tab-pane>
      <el-tab-pane label="任务中心" name="tasks"
        ><p class="service-summary">{{ tips.tasks }}</p>
        <div v-if="growth" class="growth-bar">
          Lv.{{ growth.level }} · 成长值 {{ growth.growthValue }}
          <el-button
            size="small"
            type="warning"
            :disabled="growth.checkedInToday"
            @click="checkIn"
            >{{
              growth.checkedInToday ? '今日已签到' : '签到'
            }}</el-button><strong
            >可领取
            {{
              growth.tasks?.filter((t) => t.completed && !t.claimed).length || 0
            }}
            项</strong
          >
        </div>
        <el-table :data="growth?.tasks || []">
          <el-table-column prop="title" label="任务" />
          <el-table-column prop="growthReward" label="成长" width="80" />
          <el-table-column prop="pointsReward" label="积分" width="80" />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button
                v-if="row.completed && !row.claimed"
                link
                type="primary"
                @click="claim(row.taskCode)"
                >领奖</el-button
              >
              <span v-else-if="row.claimed" class="hint">已领取</span
              ><span v-else class="hint">待完成</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { watch, computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http, { clearAuth } from '../api'
import ServiceHeader from '../components/ServiceHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const loggedIn = ref(!!localStorage.getItem('token'))
const AGENT_HISTORY_LIMIT = 40
const chatLogRef = ref(null)
const agentHistory = ref([])
const agentChatting = ref(false)

function agentStorageKey(suffix) {
  const uid = localStorage.getItem('userId') || 'guest'
  return `hc_buyer_agent_${suffix}_${uid}`
}

function loadAgentHistory() {
  try {
    const raw = localStorage.getItem(agentStorageKey('history'))
    const list = raw ? JSON.parse(raw) : []
    agentHistory.value = Array.isArray(list) ? list : []
  } catch {
    agentHistory.value = []
  }
  try {
    aiQuery.value = localStorage.getItem(agentStorageKey('draft')) || ''
  } catch {
    /* ignore */
  }
}

function persistAgentHistory() {
  try {
    localStorage.setItem(
      agentStorageKey('history'),
      JSON.stringify(agentHistory.value.slice(-AGENT_HISTORY_LIMIT)),
    )
  } catch {
    /* quota */
  }
}

function persistAgentDraft() {
  try {
    localStorage.setItem(agentStorageKey('draft'), aiQuery.value || '')
  } catch {
    /* ignore */
  }
}

function formatChatTime(ts) {
  if (!ts) return ''
  try {
    return new Date(ts).toLocaleString()
  } catch {
    return String(ts)
  }
}

function slimRecommendations(list) {
  return (list || []).slice(0, 12).map((p) => ({
    productId: p.productId || p.id,
    id: p.id,
    name: p.name,
    subtitle: p.subtitle,
    coverUrl: p.coverUrl,
    minPrice: p.minPrice,
  }))
}

function slimSteps(steps) {
  return (steps || []).map((s) => ({
    tool: s.tool,
    arguments:
      typeof s.arguments === 'string'
        ? s.arguments
        : JSON.stringify(s.arguments || {}),
    resultSummary: s.resultSummary,
  }))
}

async function pushAgentTurn(turn) {
  agentHistory.value.push(turn)
  if (agentHistory.value.length > AGENT_HISTORY_LIMIT) {
    agentHistory.value = agentHistory.value.slice(-AGENT_HISTORY_LIMIT)
  }
  persistAgentHistory()
  await nextTick()
  const el = chatLogRef.value
  if (el) el.scrollTop = el.scrollHeight
}

/** 发给后端的多轮上下文（不含本轮即将发送的 query） */
function buildLlmHistory() {
  const out = []
  const recent = agentHistory.value.slice(-8)
  for (const turn of recent) {
    if (!turn?.query) continue
    out.push({ role: 'user', content: turn.query })
    if (turn.reply) out.push({ role: 'assistant', content: turn.reply })
  }
  return out
}

async function clearAgentHistory() {
  try {
    await ElMessageBox.confirm('确定清空本机保存的导购对话记录？', '清空记录', {
      type: 'warning',
    })
  } catch {
    return
  }
  agentHistory.value = []
  persistAgentHistory()
  ElMessage.success('对话记录已清空')
}

function requireLogin() {
  if (!localStorage.getItem('token')) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return false
  }
  return true
}

function handleAuthError(e) {
  const msg = e?.message || ''
  if (/登录|未登录|过期|401|X-User-Id|令牌无效/i.test(msg)) {
    clearAuth()
    loggedIn.value = false
    ElMessage.error(
      msg.includes('X-User-Id')
        ? '登录状态无效，请重新登录'
        : msg || '登录已过期，请重新登录',
    )
    router.push('/login')
    return true
  }
  return false
}

const tips = {
  tradein: '填写旧机信息，获取估价后可在购物车选择抵扣。',
  devices: '核对设备保修期限，绑定序列号或 IMEI。',
  diag: '按设备现象逐步排查，确认结果后可关联订单申请售后。',
  scene: '按使用场景挑选组合，加入购物车后再确认订单。',
  ai: '说说预算和用途，先获取推荐。执行操作前请核对权限。',
  tasks: '每日签到，完成任务后领取成长值和积分。',
}
const tab = ref('tradein')
watch(
  () => router.currentRoute.value.query.tab,
  (key) => {
    tab.value = Object.hasOwn(tips, key) ? key : 'tradein'
  },
  { immediate: true },
)
function syncTab(key) {
  const route = router.currentRoute.value
  if (route.path === '/innovation' && route.query.tab !== key)
    router.replace({ query: { ...route.query, tab: key } })
}
function fillPrompt(prompt) {
  aiQuery.value = prompt
  persistAgentDraft()
}
const tradeIn = reactive({
  deviceModel: '',
  conditionGrade: 'A',
  hasDamage: false,
})
const lastQuote = ref(null)
const devices = ref([])
const loadingDevices = ref(false)
const bindForms = reactive({})
const diagNode = ref(null)
const diagOrderNo = ref('')
const diagResult = ref(null)
const bundles = ref([])
const aiQuery = ref('')
const aiLastFilters = ref(null)
const agentRunning = ref(false)
const lastChatTurn = computed(() => {
  for (let i = agentHistory.value.length - 1; i >= 0; i -= 1) {
    if (agentHistory.value[i].type === 'chat') return agentHistory.value[i]
  }
  return null
})
const growth = ref(null)
const agentProfile = reactive({ agentName: '荣耀导购 Agent', focusSummary: '' })
const agentSkills = ref([])
const skillTemplates = ref([])
const profileDlg = ref(false)
const permDlg = ref(false)
const permLoading = ref(false)
const skillDlg = ref(false)
const skillSaving = ref(false)
const agentPermissions = ref([])
const FALLBACK_PERMS = [
  {
    toolName: 'search_products',
    label: '搜索商品',
    category: '浏览',
    description: '按关键词/价格搜索',
    enabled: true,
  },
  {
    toolName: 'get_product_detail',
    label: '商品与 SKU 详情',
    category: '浏览',
    description: '查看 skuId',
    enabled: true,
  },
  {
    toolName: 'list_cart',
    label: '查看购物车',
    category: '购物车',
    description: '购物车明细',
    enabled: true,
  },
  {
    toolName: 'add_to_cart',
    label: '加入购物车',
    category: '购物车',
    description: '加购 SKU',
    enabled: true,
  },
  {
    toolName: 'create_order_from_cart',
    label: '购物车下单',
    category: '下单',
    description: '创建待支付订单',
    enabled: true,
  },
  {
    toolName: 'buy_now',
    label: '立即购买',
    category: '下单',
    description: '直接下单',
    enabled: true,
  },
  {
    toolName: 'pay_order',
    label: '模拟支付',
    category: '支付',
    description: 'MOCK 支付',
    enabled: true,
  },
  {
    toolName: 'list_orders',
    label: '我的订单',
    category: '订单',
    description: '订单列表',
    enabled: true,
  },
]
const permGroups = computed(() => {
  const map = {}
  for (const p of agentPermissions.value) {
    if (!map[p.category]) map[p.category] = []
    map[p.category].push(p)
  }
  return Object.entries(map).map(([name, items]) => ({ name, items }))
})
const profileEdit = reactive({ agentName: '', focusSummary: '' })
const skillForm = reactive({
  skillCode: 'PRICE_FIRST',
  title: '',
  maxPrice: 2000,
  keyword: '手机',
  note: '',
})

onMounted(async () => {
  loadAgentHistory()
  diagNode.value = await http.get('/aftersale/diagnosis/start')
  bundles.value = await http.get('/products/scene-bundles')
  try {
    skillTemplates.value = await http.get('/search/agent/templates')
  } catch {
    skillTemplates.value = []
  }
  if (localStorage.getItem('token')) {
    loadDevices()
    loadGrowth()
    loadAgent()
  }
  await nextTick()
  const el = chatLogRef.value
  if (el) el.scrollTop = el.scrollHeight
})

const quoting = ref(false)
async function quoteTradeIn() {
  if (quoting.value || !tradeIn.deviceModel.trim()) return
  quoting.value = true
  try {
    await requestQuote()
  } finally {
    quoting.value = false
  }
}
async function requestQuote() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  lastQuote.value = await http.post('/trade/trade-in/quote', {
    deviceModel: tradeIn.deviceModel,
    conditionGrade: tradeIn.conditionGrade,
    hasDamage: tradeIn.hasDamage,
  })
  localStorage.setItem('trade_in_quote_id', String(lastQuote.value.id))
  ElMessage.success('估价成功，已暂存供购物车抵扣')
}

async function loadDevices() {
  loadingDevices.value = true
  try {
    devices.value = await http.get('/products/devices/mine')
    devices.value.forEach((d) => {
      bindForms[d.id] = { serialNo: d.serialNo || '', imei: d.imei || '' }
    })
  } finally {
    loadingDevices.value = false
  }
}

async function bindDevice(id) {
  const f = bindForms[id]
  await http.post(`/products/devices/${id}/bind`, {
    serialNo: f.serialNo,
    imei: f.imei,
  })
  ElMessage.success('已绑定')
}

async function pickDiag(opt) {
  if (opt.conclusion) {
    diagResult.value = await http.post('/aftersale/diagnosis/conclude', {
      orderNo: diagOrderNo.value || 'UNKNOWN',
      conclusionCode: opt.conclusion,
    })
    return
  }
  if (opt.nextId) {
    diagNode.value = await http.get(`/aftersale/diagnosis/nodes/${opt.nextId}`)
  }
}

async function submitDiagAftersale() {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  if (!diagOrderNo.value) {
    ElMessage.warning('请填写订单号')
    return
  }
  const d = diagResult.value.draft
  await http.post(
    '/aftersale/requests',
    { ...d, orderNo: diagOrderNo.value },
    { headers: { 'X-Idempotent-Key': crypto.randomUUID() } },
  )
  ElMessage.success('售后单已提交')
  router.push('/aftersales')
}

async function addBundleToCart(b) {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  for (const it of b.items || []) {
    await http.post('/trade/cart', {
      skuId: it.skuId,
      quantity: it.quantity || 1,
    })
  }
  ElMessage.success('套装已加入购物车')
  router.push('/cart')
}

async function loadAgent() {
  try {
    const p = await http.get('/search/agent/profile')
    agentProfile.agentName = p.agentName
    agentProfile.focusSummary = p.focusSummary || ''
    agentSkills.value = await http.get('/search/agent/skills')
  } catch {
    /* guest */
  }
}

function openProfileDlg() {
  profileEdit.agentName = agentProfile.agentName
  profileEdit.focusSummary = agentProfile.focusSummary
  profileDlg.value = true
}

async function openPermDlg() {
  if (!requireLogin()) return
  // 先打开弹窗，避免接口失败时看起来「点不开」
  permDlg.value = true
  permLoading.value = true
  try {
    const list = await http.get('/search/agent/permissions')
    agentPermissions.value =
      Array.isArray(list) && list.length
        ? list
        : FALLBACK_PERMS.map((p) => ({ ...p }))
  } catch (e) {
    if (handleAuthError(e)) {
      permDlg.value = false
      return
    }
    agentPermissions.value = FALLBACK_PERMS.map((p) => ({ ...p }))
    const tip = e?.message || '权限接口不可用'
    if (/migrate|表|Table|doesn't exist|不存在/i.test(tip)) {
      ElMessage.warning(
        `${tip}；请执行 deploy/mysql/migrate-v2.3.sql 并重启 search-service`,
      )
    } else {
      ElMessage.warning(
        `${tip}；已显示本地默认项，保存前请确认已登录且 search-service 正常`,
      )
    }
  } finally {
    permLoading.value = false
  }
}

async function saveAgentPermissions() {
  if (!requireLogin()) return
  try {
    await http.post('/search/agent/permissions', {
      permissions: agentPermissions.value.map((p) => ({
        toolName: p.toolName,
        enabled: !!p.enabled,
      })),
    })
    permDlg.value = false
    ElMessage.success('Agent 权限已保存')
  } catch (e) {
    if (handleAuthError(e)) return
    ElMessage.error(
      e?.message ||
        '保存失败（请确认已执行 migrate-v2.3.sql 并重启 search-service）',
    )
  }
}

function openSkillDlg() {
  if (!requireLogin()) return
  skillForm.skillCode = skillTemplates.value[0]?.skillCode || 'PRICE_FIRST'
  applyTemplate()
  skillDlg.value = true
}

function applyTemplate() {
  const t = skillTemplates.value.find(
    (x) => x.skillCode === skillForm.skillCode,
  )
  skillForm.title = (t?.title || skillForm.skillCode || '自定义 Skill').trim()
}

async function saveSkill() {
  if (!requireLogin()) return
  const title = (skillForm.title || '').trim()
  if (!skillForm.skillCode) {
    ElMessage.warning('请选择 Skill 模板')
    return
  }
  if (!title) {
    ElMessage.warning('请填写显示名')
    return
  }
  const config = {}
  if (skillForm.skillCode === 'BUDGET_CAP') config.maxPrice = skillForm.maxPrice
  if (skillForm.skillCode === 'CATEGORY_FOCUS')
    config.keyword = skillForm.keyword
  if (skillForm.skillCode === 'CUSTOM') config.note = skillForm.note
  skillSaving.value = true
  try {
    await http.post('/search/agent/skills', {
      skillCode: skillForm.skillCode,
      title,
      config,
      enabled: true,
      sortOrder: 0,
    })
    skillDlg.value = false
    agentSkills.value = await http.get('/search/agent/skills')
    ElMessage.success('Skill 已保存')
  } catch (e) {
    if (handleAuthError(e)) return
    ElMessage.error(
      e?.message || '保存 Skill 失败（请确认已执行 migrate-v2.2.sql）',
    )
  } finally {
    skillSaving.value = false
  }
}

async function removeSkill(id) {
  await http.delete('/search/agent/skills', { params: { id } })
  agentSkills.value = await http.get('/search/agent/skills')
}

async function saveAgentProfile() {
  if (!requireLogin()) return
  const name = (profileEdit.agentName || '').trim()
  if (!name) {
    ElMessage.warning('请填写 Agent 名称')
    return
  }
  try {
    const p = await http.post('/search/agent/profile', {
      agentName: name,
      focusSummary: (profileEdit.focusSummary || '').trim(),
    })
    agentProfile.agentName = p.agentName
    agentProfile.focusSummary = p.focusSummary || ''
    profileDlg.value = false
    ElMessage.success('画像已更新')
  } catch (e) {
    if (handleAuthError(e)) return
    ElMessage.error(e?.message || '画像保存失败')
  }
}

async function runAgent() {
  if (!requireLogin()) return
  const query = aiQuery.value?.trim()
  if (!query) {
    ElMessage.warning('请描述要做的事，例如：把 sku 101 加入购物车并下单支付')
    return
  }
  agentRunning.value = true
  try {
    const res = await http.post(
      '/search/agent/run',
      { query, history: buildLlmHistory() },
      { timeout: 300000 },
    )
    if (res.agentName) agentProfile.agentName = res.agentName
    await pushAgentTurn({
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
      at: Date.now(),
      type: 'run',
      query,
      reply: res.reply || '',
      mode: 'agent-tools',
      steps: slimSteps(res.steps),
      recommendations: [],
      appliedSkills: [],
      parsedFilters: null,
    })
    persistAgentDraft()
    ElMessage.success('Agent 已完成本轮执行，记录已保存')
  } catch (e) {
    if (handleAuthError(e)) {
      await pushAgentTurn({
        id: `${Date.now()}-err`,
        at: Date.now(),
        type: 'run',
        query,
        reply: e.message,
        mode: 'error',
        steps: [],
        recommendations: [],
        appliedSkills: [],
      })
      return
    }
    let msg = e?.message || 'Agent 执行失败'
    if (
      /timeout/i.test(msg) ||
      /Network Error/i.test(msg) ||
      /status code 504/i.test(msg)
    ) {
      msg = `${msg}。请缩短指令，并确认已配置 OPENAI_API_KEY、已重启 gateway/search-service`
    }
    await pushAgentTurn({
      id: `${Date.now()}-err`,
      at: Date.now(),
      type: 'run',
      query,
      reply: msg,
      mode: 'error',
      steps: [],
      recommendations: [],
      appliedSkills: [],
    })
    ElMessage.error(msg)
  } finally {
    agentRunning.value = false
  }
}

async function askAi() {
  const query = aiQuery.value?.trim()
  if (!query) {
    ElMessage.warning('请先描述您的需求')
    return
  }
  agentChatting.value = true
  try {
    const res = await http.post('/search/agent/chat', {
      query,
      history: buildLlmHistory(),
    })
    aiLastFilters.value = res.parsedFilters || null
    if (res.agentName) agentProfile.agentName = res.agentName
    await pushAgentTurn({
      id: `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`,
      at: Date.now(),
      type: 'chat',
      query,
      reply: res.explanation || '',
      mode: res.mode || 'chat',
      steps: [],
      recommendations: slimRecommendations(res.recommendations),
      appliedSkills: res.appliedSkills || [],
      parsedFilters: res.parsedFilters || null,
    })
    persistAgentDraft()
  } catch (e) {
    if (handleAuthError(e)) return
    ElMessage.error(e?.message || 'Agent 推荐失败')
    await pushAgentTurn({
      id: `${Date.now()}-err`,
      at: Date.now(),
      type: 'chat',
      query,
      reply: e?.message || '推荐失败',
      mode: 'error',
      steps: [],
      recommendations: [],
      appliedSkills: [],
    })
  } finally {
    agentChatting.value = false
  }
}

async function learnSkill() {
  if (!requireLogin()) return
  const turn = lastChatTurn.value
  const query = (turn?.query || aiQuery.value || '').trim()
  if (!query) {
    ElMessage.warning('没有可学习的推荐对话')
    return
  }
  try {
    await http.post('/search/agent/skills/learn', {
      query,
      parsedFilters: turn?.parsedFilters || aiLastFilters.value,
    })
    agentSkills.value = await http.get('/search/agent/skills')
    ElMessage.success('已从上次推荐对话学习 Skill')
  } catch (e) {
    if (handleAuthError(e)) return
    ElMessage.error(e?.message || '学习 Skill 失败')
  }
}

async function loadGrowth() {
  growth.value = await http.get('/users/growth/overview')
}

async function checkIn() {
  growth.value = await http.post('/users/growth/check-in')
  ElMessage.success('签到成功')
}

async function claim(code) {
  growth.value = await http.post(`/users/growth/tasks/${code}/claim`)
  ElMessage.success('奖励已发放')
}
</script>

<style scoped>
.prompt-list,
.growth-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 14px 0;
}
.scene-kit {
  margin-bottom: 16px;
  background: linear-gradient(120deg, #fff6ec, #fff);
}
.scene-kit h3 {
  margin: 0;
}
.scene-kit ul {
  padding-left: 18px;
  line-height: 2;
}
.scene-kit .price {
  color: var(--hc-primary-dark);
  font-size: 20px;
}
.growth-bar {
  background: #fff7ec;
  padding: 16px;
  border-radius: 10px;
}
.growth-bar strong {
  margin-left: auto;
  color: var(--hc-primary-dark);
}

.hint {
  font-size: 13px;
  color: var(--hc-muted);
}
.price {
  font-weight: 700;
  color: #dc2626;
}
.opt-row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}
.growth-bar {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.agent-card {
  margin-bottom: 4px;
}
.agent-head {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  justify-content: space-between;
}
.agent-head-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  flex-shrink: 0;
}
.perm-cat {
  margin: 12px 0 8px;
  font-size: 14px;
}
.perm-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 8px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.perm-text {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}
.perm-label {
  font-size: 14px;
  font-weight: 500;
}
.agent-head h3 {
  margin: 0 0 4px;
  font-size: 18px;
}
.skill-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
}
.skill-label {
  font-size: 13px;
  color: var(--hc-muted);
  margin-right: 4px;
}
.agent-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}
.chat-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-top: 12px;
}
.chat-log {
  margin-top: 8px;
  max-height: 420px;
  overflow-y: auto;
  padding: 12px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 12px;
  background: #fff;
}
.chat-turn {
  margin-bottom: 14px;
}
.chat-bubble {
  padding: 10px 12px;
  border-radius: 12px;
  margin-bottom: 8px;
}
.chat-bubble.user {
  background: var(--hc-primary-soft);
  margin-left: 12%;
}
.chat-bubble.agent {
  background: #faf7f4;
  margin-right: 8%;
  border: 1px solid var(--el-border-color-extra-light);
}
.chat-meta {
  font-size: 12px;
  color: var(--hc-muted);
  margin-bottom: 6px;
}
.chat-text {
  font-size: 14px;
  line-height: 1.55;
  white-space: pre-wrap;
  word-break: break-word;
}
.chat-steps {
  margin-top: 8px;
}
.step-result {
  margin: 4px 0 0;
  font-size: 12px;
  white-space: pre-wrap;
  color: var(--hc-muted);
}
</style>
