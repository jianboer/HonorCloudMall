<template>
  <div>
    <PageHeader title="智慧服务" subtitle="以旧换新 · 保修管家 · 场景购 · AI 导购 · 任务成长" />
    <el-tabs v-model="tab">
      <el-tab-pane label="以旧换新" name="tradein">
        <el-card>
          <el-form :model="tradeIn" label-width="100px" style="max-width:480px">
            <el-form-item label="旧机型"><el-input v-model="tradeIn.deviceModel" placeholder="如：荣耀 Magic 手机" /></el-form-item>
            <el-form-item label="成色">
              <el-select v-model="tradeIn.conditionGrade" style="width:100%">
                <el-option label="S 全新" value="S" />
                <el-option label="A 良好" value="A" />
                <el-option label="B 一般" value="B" />
                <el-option label="C 较差" value="C" />
              </el-select>
            </el-form-item>
            <el-form-item label="磕碰损坏"><el-switch v-model="tradeIn.hasDamage" /></el-form-item>
            <el-button type="primary" @click="quoteTradeIn">立即估价</el-button>
          </el-form>
          <el-alert v-if="lastQuote" type="success" :title="`回收估价 ¥${lastQuote.quoteAmount}，有效期至 ${lastQuote.expireAt}`" show-icon style="margin-top:12px" />
          <p class="hint">下单时在购物车选择该估价单，将抵扣新机应付金额。</p>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="保修管家" name="devices">
        <el-table :data="devices" v-loading="loadingDevices">
          <el-table-column prop="deviceName" label="设备" />
          <el-table-column prop="orderNo" label="订单" width="140" />
          <el-table-column label="保修至" width="120">
            <template #default="{ row }">{{ row.warrantyEnd || '—' }}</template>
          </el-table-column>
          <el-table-column label="绑定 SN/IMEI" min-width="200">
            <template #default="{ row }">
              <el-input v-model="bindForms[row.id].serialNo" placeholder="SN" size="small" style="width:45%" />
              <el-input v-model="bindForms[row.id].imei" placeholder="IMEI" size="small" style="width:45%;margin-left:4px" />
              <el-button size="small" link type="primary" @click="bindDevice(row.id)">保存</el-button>
            </template>
          </el-table-column>
        </el-table>
        <p class="hint">确认收货后将自动创建设备档案与 1 年质保。</p>
      </el-tab-pane>
      <el-tab-pane label="故障自检" name="diag">
        <el-card v-if="diagNode">
          <p><b>{{ diagNode.question }}</b></p>
          <div class="opt-row">
            <el-button v-for="o in diagNode.options" :key="o.label" @click="pickDiag(o)">{{ o.label }}</el-button>
          </div>
        </el-card>
        <el-input v-model="diagOrderNo" placeholder="关联订单号（提交售后用）" style="max-width:280px;margin-top:12px" />
        <el-alert v-if="diagResult" type="warning" :title="diagResult.faultType" :description="diagResult.suggestedReason" show-icon style="margin-top:12px" />
        <el-button v-if="diagResult" type="primary" style="margin-top:8px" @click="submitDiagAftersale">确认并提交售后</el-button>
      </el-tab-pane>
      <el-tab-pane label="场景购" name="scene">
        <el-row :gutter="16">
          <el-col v-for="b in bundles" :key="b.id" :xs="24" :sm="12">
            <el-card shadow="hover">
              <h3>{{ b.title }}</h3>
              <p class="hint">{{ b.subtitle }}</p>
              <p class="price">套装价 ¥{{ b.bundlePrice }}</p>
              <ul><li v-for="it in b.items" :key="it.skuId">{{ it.productName }} ×{{ it.quantity }}</li></ul>
              <el-button type="primary" @click="addBundleToCart(b)">一键加购</el-button>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>
      <el-tab-pane label="AI 导购" name="ai">
        <el-input v-model="aiQuery" type="textarea" placeholder="例：2000以内、拍照好、能打游戏的" />
        <el-button type="primary" style="margin-top:8px" @click="askAi">智能推荐</el-button>
        <p v-if="aiMeta" class="hint">{{ aiMeta }}<span v-if="aiMode">（模式：{{ aiMode }}）</span></p>
        <el-empty v-if="aiSearched && !aiRecs.length" description="暂无匹配商品" />
        <el-row v-else-if="aiRecs.length" :gutter="12" style="margin-top:12px">
          <el-col v-for="p in aiRecs" :key="p.id" :xs="12" :sm="8">
            <ProductCard :cover-url="p.coverUrl" :name="p.name" :subtitle="p.subtitle" :price="p.minPrice" @click="router.push(`/products/${p.id}`)" />
          </el-col>
        </el-row>
      </el-tab-pane>
      <el-tab-pane label="任务中心" name="tasks">
        <div v-if="growth" class="growth-bar">
          Lv.{{ growth.level }} · 成长值 {{ growth.growthValue }}
          <el-button size="small" type="warning" :disabled="growth.checkedInToday" @click="checkIn">签到</el-button>
        </div>
        <el-table :data="growth?.tasks || []">
          <el-table-column prop="title" label="任务" />
          <el-table-column prop="growthReward" label="成长" width="80" />
          <el-table-column prop="pointsReward" label="积分" width="80" />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button v-if="row.completed && !row.claimed" link type="primary" @click="claim(row.taskCode)">领奖</el-button>
              <span v-else-if="row.claimed" class="hint">已领</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const tab = ref('tradein')
const tradeIn = reactive({ deviceModel: '', conditionGrade: 'A', hasDamage: false })
const lastQuote = ref(null)
const devices = ref([])
const loadingDevices = ref(false)
const bindForms = reactive({})
const diagNode = ref(null)
const diagOrderNo = ref('')
const diagResult = ref(null)
const bundles = ref([])
const aiQuery = ref('')
const aiRecs = ref([])
const aiMeta = ref('')
const aiMode = ref('')
const aiSearched = ref(false)
const growth = ref(null)

onMounted(async () => {
  diagNode.value = await http.get('/aftersale/diagnosis/start')
  bundles.value = await http.get('/products/scene-bundles')
  if (localStorage.getItem('token')) {
    loadDevices()
    loadGrowth()
  }
})

async function quoteTradeIn() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  lastQuote.value = await http.post('/trade/trade-in/quote', {
    deviceModel: tradeIn.deviceModel,
    conditionGrade: tradeIn.conditionGrade,
    hasDamage: tradeIn.hasDamage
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
  await http.post(`/products/devices/${id}/bind`, { serialNo: f.serialNo, imei: f.imei })
  ElMessage.success('已绑定')
}

async function pickDiag(opt) {
  if (opt.conclusion) {
    diagResult.value = await http.post('/aftersale/diagnosis/conclude', {
      orderNo: diagOrderNo.value || 'UNKNOWN',
      conclusionCode: opt.conclusion
    })
    return
  }
  if (opt.nextId) {
    diagNode.value = await http.get(`/aftersale/diagnosis/nodes/${opt.nextId}`)
  }
}

async function submitDiagAftersale() {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  if (!diagOrderNo.value) { ElMessage.warning('请填写订单号'); return }
  const d = diagResult.value.draft
  await http.post('/aftersale/requests', { ...d, orderNo: diagOrderNo.value }, { headers: { 'X-Idempotent-Key': crypto.randomUUID() } })
  ElMessage.success('售后单已提交')
  router.push('/aftersales')
}

async function addBundleToCart(b) {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  for (const it of b.items || []) {
    await http.post('/trade/cart', { skuId: it.skuId, quantity: it.quantity || 1 })
  }
  ElMessage.success('套装已加入购物车')
  router.push('/cart')
}

async function askAi() {
  if (!aiQuery.value?.trim()) {
    ElMessage.warning('请先描述您的需求')
    return
  }
  aiSearched.value = true
  const res = await http.post('/search/assistant/ask', { query: aiQuery.value.trim() })
  aiRecs.value = res.recommendations || []
  aiMeta.value = res.explanation
  aiMode.value = res.mode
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
.hint { font-size: 13px; color: var(--hc-muted); }
.price { font-weight: 700; color: #dc2626; }
.opt-row { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 12px; }
.growth-bar { margin-bottom: 12px; display: flex; align-items: center; gap: 12px; }
</style>