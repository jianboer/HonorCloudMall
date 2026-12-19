<template>
  <div class="service-area" v-loading="loading">
    <ServiceHeader
      title="生日日历"
      subtitle="标记重要人的生日，临近时按身份推荐礼物与组合"
    />

    <div class="calendar-strip" aria-label="按月份查看生日">
      <button
        v-for="month in 12"
        :key="month"
        :class="{ picked: month === chosen }"
        :aria-pressed="month === chosen"
        @click="chosen = chosen === month ? null : month"
      >
        {{ month }}月<small
          >{{
            contacts.filter((c) => c.birthdayMonth === month).length
          }}
          人</small
        >
      </button>
    </div>
    <div v-if="chosen" class="service-tools">
      <strong>{{ chosen }} 月生日</strong
      ><span v-if="!monthList.length">本月还没有记录</span
      ><el-button v-for="c in monthList" :key="c.id" round @click="pickGift(c)"
        >{{ c.birthdayDay }} 日 · {{ c.personName }} · 选礼物</el-button
      ><el-button link @click="chosen = null">收起</el-button>
    </div>
    <el-row :gutter="20">
      <el-col :xs="24" :lg="10">
        <el-card shadow="never">
          <template #header>{{
            form.id ? '编辑联系人' : '添加联系人'
          }}</template>
          <el-form label-position="top">
            <el-form-item label="怎么称呼">
              <el-input
                v-model="form.personName"
                placeholder="如：小美、妈妈"
                maxlength="32"
              />
            </el-form-item>
            <el-form-item label="身份关系">
              <el-select v-model="form.relationType" style="width: 100%">
                <el-option
                  v-for="r in relations"
                  :key="r.code"
                  :label="r.label"
                  :value="r.code"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="生日">
              <div class="bday-row">
                <el-input-number
                  v-model="form.birthdayMonth"
                  :min="1"
                  :max="12"
                  controls-position="right"
                />
                <span>月</span>
                <el-input-number
                  v-model="form.birthdayDay"
                  :min="1"
                  :max="31"
                  controls-position="right"
                />
                <span>日</span>
              </div>
            </el-form-item>
            <el-form-item label="出生年（可选）">
              <el-input-number
                v-model="form.birthYear"
                :min="1940"
                :max="2025"
                controls-position="right"
              />
            </el-form-item>
            <el-form-item label="提前提醒天数">
              <el-input-number
                v-model="form.remindDays"
                :min="1"
                :max="30"
                controls-position="right"
              />
            </el-form-item>
            <el-form-item label="备注">
              <el-input
                v-model="form.note"
                type="textarea"
                :rows="2"
                placeholder="口味偏好、忌口等"
              />
            </el-form-item>
            <div class="form-actions">
              <el-button type="primary" :loading="saving" @click="save"
                >保存到日历</el-button
              >
              <el-button v-if="form.id" @click="resetForm">取消编辑</el-button>
            </div>
          </el-form>
        </el-card>

        <el-card shadow="never" style="margin-top: 16px">
          <template #header>全部生日 · {{ contacts.length }}</template>
          <el-empty
            v-if="!contacts.length"
            description="还没有联系人，先添加一位重要的人吧"
          />
          <div v-for="c in contacts" :key="c.id" class="contact-row">
            <div>
              <strong>{{ c.personName }}</strong>
              <el-tag
                size="small"
                effect="plain"
                round
                style="margin-left: 8px"
                >{{ relationLabel(c.relationType) }}</el-tag
              >
              <p>
                {{ c.birthdayMonth }}月{{ c.birthdayDay }}日 · 提前
                {{ c.remindDays }} 天提醒
              </p>
            </div>
            <div class="contact-actions">
              <el-button link type="primary" @click="edit(c)">编辑</el-button>
              <el-button link type="warning" @click="pickGift(c)"
                >选礼物</el-button
              >
              <el-button link type="danger" @click="remove(c)">删除</el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="14">
        <el-card shadow="never">
          <template #header>
            <div class="upcoming-head">
              <span>临近生日（30 天内）</span>
              <el-button link type="primary" @click="loadUpcoming"
                >刷新</el-button
              >
            </div>
          </template>
          <el-empty
            v-if="!upcoming.length"
            description="近期没有生日，可先添加联系人"
          />
          <div v-for="u in upcoming" :key="u.id" class="upcoming-card">
            <div class="upcoming-top">
              <div>
                <strong>{{ u.personName }}</strong>
                <el-tag
                  size="small"
                  type="danger"
                  effect="light"
                  round
                  style="margin-left: 8px"
                >
                  {{ u.isToday ? '今天生日' : `${u.daysUntil} 天后` }}
                </el-tag>
                <el-tag
                  size="small"
                  effect="plain"
                  round
                  style="margin-left: 6px"
                  >{{ u.relationLabel }}</el-tag
                >
              </div>
              <el-button type="warning" size="small" round @click="loadGifts(u)"
                >按身份荐礼</el-button
              >
            </div>
            <p class="hint">
              {{ u.birthdayMonth }}月{{ u.birthdayDay }}日 · {{ u.giftHint }}
            </p>
            <div class="kw-row">
              <el-tag
                v-for="k in u.giftKeywords"
                :key="k"
                size="small"
                round
                effect="plain"
                >{{ k }}</el-tag
              >
            </div>
          </div>
        </el-card>

        <el-card
          v-if="activePerson"
          shadow="never"
          style="margin-top: 16px"
          v-loading="giftLoading"
        >
          <template #header>
            送给 {{ activePerson.personName }}（{{
              activePerson.relationLabel ||
              relationLabel(activePerson.relationType)
            }}）
          </template>
          <div class="budget-box">
            <div class="budget-head">
              <span>送礼预算</span>
              <strong>¥{{ giftBudget }}</strong>
            </div>
            <div class="budget-presets">
              <el-button
                v-for="p in budgetPresets"
                :key="p"
                size="small"
                round
                :type="giftBudget === p ? 'warning' : 'default'"
                @click="setBudget(p)"
              >
                ¥{{ p }}
              </el-button>
            </div>
            <el-slider
              v-model="giftBudget"
              class="budget-slider"
              :min="50"
              :max="2000"
              :step="50"
              :show-tooltip="true"
              :format-tooltip="(v) => `¥${v}`"
              @change="onBudgetChange"
            />
            <div class="budget-range">
              <span>¥50</span>
              <span>¥2000</span>
            </div>
          </div>
          <p class="hint">{{ giftExplanation }}</p>

          <h4 v-if="giftBundles.length" class="sub-title">预算内礼盒方案</h4>
          <el-row v-if="giftBundles.length" :gutter="12">
            <el-col
              v-for="b in giftBundles"
              :key="b.code || b.id"
              :xs="24"
              :sm="12"
            >
              <div class="bundle-card">
                <strong>{{ bundleTitle(b) }}</strong>
                <p>{{ b.reason || b.subtitle || '精选组合心意礼' }}</p>
                <div class="bundle-foot">
                  <span class="price">¥{{ b.bundlePrice }}</span>
                  <el-button size="small" type="primary" @click="goBundle(b)"
                    >去选购</el-button
                  >
                </div>
              </div>
            </el-col>
          </el-row>

          <h4 class="sub-title">单品推荐</h4>
          <el-row :gutter="12">
            <el-col
              v-for="p in giftProducts"
              :key="p.productId"
              :xs="12"
              :sm="8"
            >
              <ProductCard
                :cover-url="p.coverUrl"
                :name="p.name"
                :subtitle="p.subtitle"
                :price="p.minPrice"
                :sales="p.salesCount"
                @click="router.push(`/products/${p.productId}`)"
              />
            </el-col>
          </el-row>
          <el-empty
            v-if="!giftLoading && !giftProducts.length && !giftBundles.length"
            description="暂无匹配礼物，试试其他身份"
          />
          <el-button
            v-if="activePerson"
            style="margin-top: 12px"
            type="danger"
            plain
            @click="router.push({ path: '/cart', query: { gift: '1' } })"
          >
            去结算并开启礼盒模式
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onUnmounted, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api'
import ServiceHeader from '../components/ServiceHeader.vue'
import ProductCard from '../components/ProductCard.vue'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const giftLoading = ref(false)
const relations = ref([])
const contacts = ref([])
const chosen = ref(null)
const monthList = computed(() =>
  contacts.value
    .filter((c) => c.birthdayMonth === chosen.value)
    .sort((a, b) => a.birthdayDay - b.birthdayDay),
)
const upcoming = ref([])
const activePerson = ref(null)
const giftProducts = ref([])
const giftBundles = ref([])
const giftExplanation = ref('')
const giftBudget = ref(300)
const budgetPresets = [100, 200, 300, 500, 800, 1200]
let budgetTimer = null
let giftRequest = 0
onUnmounted(() => clearTimeout(budgetTimer))

function setBudget(v) {
  giftBudget.value = v
  onBudgetChange()
}

function onBudgetChange() {
  if (!activePerson.value) return
  if (budgetTimer) clearTimeout(budgetTimer)
  budgetTimer = setTimeout(() => loadGifts(activePerson.value), 280)
}

const form = reactive({
  id: null,
  personName: '',
  relationType: 'MOTHER',
  birthdayMonth: 1,
  birthdayDay: 1,
  birthYear: null,
  remindDays: 7,
  note: '',
})

onMounted(async () => {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
  loading.value = true
  try {
    relations.value =
      (await http.get('/users/birthday-calendar/relations')) || []
    if (relations.value.length && !form.relationType) {
      form.relationType = relations.value[0].code
    }
    await Promise.all([loadContacts(), loadUpcoming()])
  } finally {
    loading.value = false
  }
})

function relationLabel(code) {
  return relations.value.find((r) => r.code === code)?.label || code
}

function isGarbledTitle(s) {
  if (!s || !String(s).trim()) return true
  const t = String(s).trim()
  const bad = (t.match(/[?\uFFFD]/g) || []).length
  return bad >= 3 && bad * 2 >= t.length
}

function bundleTitle(b) {
  if (!isGarbledTitle(b?.title)) return b.title
  const map = {
    office: '办公效率套装',
    care: '康养心意礼盒',
    fruit: '鲜果礼遇组合',
    digital: '数码陪伴礼盒',
  }
  if (b?.code && map[b.code]) return map[b.code]
  const label =
    activePerson.value?.relationLabel ||
    relationLabel(activePerson.value?.relationType) ||
    '心意'
  return `${label}礼物组合`
}

function goBundle(b) {
  if (b?.code && !String(b.code).startsWith('gift-')) {
    router.push('/innovation?tab=scene')
    return
  }
  const kw = (giftExplanation.value.match(/关键词：(.+)$/) || [])[1]
  router.push({
    path: '/search',
    query: { keyword: (kw || '礼盒').split('、')[0] },
  })
}

function resetForm() {
  form.id = null
  form.personName = ''
  form.relationType = relations.value[0]?.code || 'MOTHER'
  form.birthdayMonth = 1
  form.birthdayDay = 1
  form.birthYear = null
  form.remindDays = 7
  form.note = ''
}

function edit(c) {
  form.id = c.id
  form.personName = c.personName
  form.relationType = c.relationType
  form.birthdayMonth = c.birthdayMonth
  form.birthdayDay = c.birthdayDay
  form.birthYear = c.birthYear
  form.remindDays = c.remindDays
  form.note = c.note || ''
}

async function loadContacts() {
  contacts.value = (await http.get('/users/birthday-calendar')) || []
}

async function loadUpcoming() {
  upcoming.value =
    (await http.get('/users/birthday-calendar/upcoming', {
      params: { withinDays: 30 },
    })) || []
}

async function save() {
  if (saving.value) return
  const { birthdayDay: day, birthdayMonth: month, birthYear: year } = form
  if (!day || !month || day > new Date(year || 2000, month, 0).getDate())
    return ElMessage.warning('请检查生日的月份和日期')
  if (!form.personName.trim()) {
    ElMessage.warning('请填写称呼')
    return
  }
  saving.value = true
  try {
    await http.post('/users/birthday-calendar', { ...form })
    ElMessage.success('已保存到生日日历')
    resetForm()
    await Promise.all([loadContacts(), loadUpcoming()])
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(c) {
  try {
    await ElMessageBox.confirm(`确定删除「${c.personName}」吗？`, '删除确认', {
      type: 'warning',
    })
    await http.delete(`/users/birthday-calendar/${c.id}`)
    ElMessage.success('已删除')
    if (activePerson.value?.id === c.id) activePerson.value = null
    await Promise.all([loadContacts(), loadUpcoming()])
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.message || '删除失败')
  }
}

function pickGift(c) {
  loadGifts({
    id: c.id,
    personName: c.personName,
    relationType: c.relationType,
    relationLabel: relationLabel(c.relationType),
  })
}

async function loadGifts(person) {
  clearTimeout(budgetTimer)
  if (!person) return
  const request = ++giftRequest
  giftExplanation.value = ''
  activePerson.value = person
  giftLoading.value = true
  giftProducts.value = []
  giftBundles.value = []
  try {
    const res = await http.get('/search/recommend/gifts', {
      params: {
        relation: person.relationType || person.relationLabel,
        limit: 6,
        maxBudget: giftBudget.value,
      },
    })
    if (request !== giftRequest) return
    giftProducts.value = res?.products || []
    giftBundles.value = res?.bundles || []
    giftExplanation.value = res?.explanation || ''
  } catch (e) {
    if (request === giftRequest) ElMessage.error(e.message || '礼物推荐失败')
  } finally {
    if (request === giftRequest) giftLoading.value = false
  }
}
</script>

<style scoped>
.calendar-strip {
  display: grid;
  grid-template-columns: repeat(12, 1fr);
  gap: 6px;
  margin-bottom: 20px;
}
.calendar-strip button {
  border-radius: 10px;
  background: white;
  border: 1px solid #eee4db;
  padding: 14px 0;
  font: inherit;
  cursor: pointer;
}
.calendar-strip small {
  display: block;
  margin-top: 6px;
  color: var(--hc-muted);
}
.calendar-strip button:hover,
.calendar-strip .picked {
  background: var(--hc-primary-soft);
  border-color: var(--orange);
  color: var(--hc-primary-dark);
}
@media (max-width: 900px) {
  .calendar-strip {
    grid-template-columns: repeat(6, 1fr);
  }
}
.bday-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.form-actions {
  display: flex;
  gap: 8px;
}
.contact-row {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.contact-row p {
  margin: 4px 0 0;
  font-size: 13px;
  color: var(--hc-muted);
}
.contact-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}
.upcoming-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.upcoming-card {
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.upcoming-top {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}
.hint {
  margin: 6px 0;
  font-size: 13px;
  color: var(--hc-muted);
}
.kw-row {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.sub-title {
  margin: 12px 0 8px;
  font-size: 15px;
}
.budget-box {
  margin-bottom: 14px;
  padding: 14px 16px 12px;
  border-radius: 12px;
  background: linear-gradient(135deg, #fff7ed, #fff1f2);
  border: 1px solid #fed7aa;
  overflow: hidden;
}
.budget-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 14px;
}
.budget-head strong {
  color: #dc2626;
  font-size: 18px;
}
.budget-presets {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 12px;
}
.budget-slider {
  width: 100%;
  margin: 0 4px;
  padding: 0 8px;
  box-sizing: border-box;
}
.budget-slider :deep(.el-slider__runway) {
  margin: 12px 0;
}
.budget-range {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: var(--hc-muted);
  margin-top: -2px;
}
.bundle-card {
  padding: 12px;
  border-radius: 10px;
  border: 1px solid var(--el-border-color-lighter);
  margin-bottom: 12px;
}
.bundle-card p {
  margin: 6px 0 10px;
  font-size: 13px;
  color: var(--hc-muted);
}
.bundle-foot {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.price {
  color: #dc2626;
  font-weight: 700;
}
</style>
