<template>
  <section>
    <div class="bar">
      <h1 class="page-title">营销活动</h1>
      <el-button
        :icon="RefreshCw"
        :loading="loading"
        :disabled="saving"
        @click="load"
        >刷新</el-button
      >
      <el-button v-if="config" :icon="Plus" type="primary" @click="open">{{
        config.action
      }}</el-button>
    </div>
    <el-card>
      <el-tabs v-model="tab" :before-leave="() => !saving">
        <el-tab-pane
          v-for="(item, key) in types"
          :name="key"
          :key="key"
          :label="item.name"
        />
        <el-tab-pane name="settings" label="交易设置" />
      </el-tabs>
      <el-alert v-if="error" type="warning" :title="error" :closable="false" />
      <template v-else-if="config">
        <div class="summary">
          <component :is="config.icon" :size="19" />{{ config.heading
          }}<el-tag v-if="!loading">{{ rows.length }} 条</el-tag>
          <el-input
            v-model="keyword"
            clearable
            :prefix-icon="Search"
            :placeholder="config.search"
            :aria-label="config.search"
          />
        </div>
        <el-table :key="tab" v-loading="loading" :data="filtered">
          <template #empty
            ><el-empty
              :image-size="80"
              :description="
                keyword ? '没有匹配的活动' : '暂无' + config.heading
              "
          /></template>
          <el-table-column
            :label="tab === 'coupon' ? '优惠券名称 / 券码' : '活动名称'"
            min-width="175"
            ><template #default="{ row }"
              ><strong>{{ row.promotionTitle || row.title }}</strong
              ><small v-if="tab === 'coupon'">{{ row.code }}</small></template
            ></el-table-column
          >
          <el-table-column v-if="tab === 'coupon'" label="分类" min-width="90"
            ><template #default="{ row }">{{
              row.category || '通用'
            }}</template></el-table-column
          >
          <el-table-column
            v-if="sale"
            label="SKU ID"
            prop="skuId"
            min-width="100"
          />
          <el-table-column v-else label="使用门槛" min-width="105"
            ><template #default="{ row }">{{
              Number(row.minAmount) === 0
                ? '无门槛'
                : '满 ' + money(row.minAmount)
            }}</template></el-table-column
          >
          <el-table-column :label="config.priceLabel" min-width="110"
            ><template #default="{ row }"
              ><strong class="price">{{
                money(row[config.price])
              }}</strong></template
            ></el-table-column
          >
          <el-table-column
            v-if="sale"
            :label="tab === 'flash' ? '剩余库存' : '已售数量'"
            :prop="tab === 'flash' ? 'stockLeft' : 'soldCount'"
            min-width="100"
          />
          <el-table-column
            v-if="tab === 'coupon'"
            label="有效期"
            min-width="175"
            ><template #default="{ row }"
              >{{ date(row.startTime) || '不限开始时间'
              }}<small>{{
                row.endTime ? '至 ' + date(row.endTime) : '不限结束时间'
              }}</small></template
            ></el-table-column
          >
        </el-table>
      </template>
      <div v-else class="settings" v-loading="loading">
        <h3>平台退货地址</h3>
        <p>买家申请售后时可见，请核对收件人、联系方式和地址。</p>
        <el-input
          v-model="address"
          aria-label="平台退货地址"
          type="textarea"
          :rows="3"
          :disabled="saving"
        />
        <el-button
          type="primary"
          :disabled="loading || saving"
          @click="updateSetting(true)"
          >保存退货地址</el-button
        >
        <el-divider />
        <h3>自动确认收货</h3>
        <p>发货后超过设定天数，若买家仍未确认收货，系统将自动完成订单。</p>
        <el-input-number
          aria-label="自动确认天数"
          v-model="days"
          :min="1"
          :max="30"
          :precision="0"
          :disabled="saving"
        />
        天
        <el-button
          type="primary"
          :disabled="loading || saving"
          @click="updateSetting(false)"
          >保存天数</el-button
        >
      </div>
    </el-card>
    <el-drawer
      v-if="config"
      v-model="visible"
      :title="config.action"
      size="min(460px,100vw)"
      :close-on-click-modal="false"
      :show-close="!saving"
      :close-on-press-escape="!saving"
    >
      <el-form label-position="top" :disabled="saving" @submit.prevent="submit">
        <el-form-item label="活动标题" required
          ><el-input v-model.trim="form.title" placeholder="输入活动标题"
        /></el-form-item>
        <template v-if="tab === 'coupon'">
          <el-form-item label="券码" required
            ><el-input v-model.trim="form.code" placeholder="输入优惠券码"
          /></el-form-item>
          <el-form-item label="分类"
            ><el-input
              v-model.trim="form.category"
              placeholder="通用" /></el-form-item
        ></template>
        <template v-if="sale">
          <el-form-item label="SKU ID" required
            ><el-input-number
              v-model="form.skuId"
              :min="1"
              :precision="0"
              :controls="false"
          /></el-form-item>
          <el-form-item v-if="tab === 'flash'" label="商品 ID" required
            ><el-input-number
              v-model="form.productId"
              :min="1"
              :precision="0"
              :controls="false"
          /></el-form-item>
          <el-form-item label="活动库存" required
            ><el-input-number v-model="form.stockLimit" :min="1" :precision="0"
          /></el-form-item>
        </template>
        <el-form-item v-else label="使用门槛（元）" required
          ><el-input-number
            v-model="form.minAmount"
            :min="tab === 'coupon' ? 0 : 1"
            :precision="2"
        /></el-form-item>
        <el-form-item :label="config.priceLabel + '（元）'" required
          ><el-input-number
            v-model="form[config.price]"
            :min="sale ? 0 : 1"
            :precision="2"
        /></el-form-item>
        <template v-if="tab !== 'full'">
          <el-form-item
            v-for="(label, key) in dates"
            :key="key"
            :label="label"
            required
            ><el-date-picker
              v-model="form[key]"
              type="datetime"
              value-format="YYYY-MM-DDTHH:mm:ss"
          /></el-form-item>
        </template>
      </el-form>
      <template #footer
        ><el-button :disabled="saving" @click="visible = false">取消</el-button
        ><el-button type="primary" :loading="saving" @click="submit"
          >确认提交</el-button
        ></template
      >
    </el-drawer>
  </section>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElDatePicker,
  ElDivider,
  ElDrawer,
  ElEmpty,
  ElForm,
  ElFormItem,
  ElInput,
  ElInputNumber,
  ElMessage,
  ElMessageBox,
  ElTable,
  ElTableColumn,
  ElTabPane,
  ElTabs,
  ElTag,
} from 'element-plus'
import { computed, ref, watch } from 'vue'
import { Ticket, Tags, Zap, Clock, Search, RefreshCw, Plus } from '@lucide/vue'
import http from '../api'
const types = {
  coupon: {
    name: '优惠券',
    heading: '优惠券列表',
    icon: Ticket,
    search: '搜索标题或券码',
    action: '新建优惠券',
    path: 'coupons',
    suffix: '',
    price: 'discountAmount',
    priceLabel: '面额',
  },
  full: {
    name: '满减规则',
    heading: '满减规则',
    icon: Tags,
    search: '搜索活动标题',
    action: '新增满减',
    path: 'full-reduction',
    suffix: '/rules',
    price: 'reductionAmount',
    priceLabel: '减免金额',
  },
  seckill: {
    name: '秒杀',
    heading: '进行中的秒杀',
    icon: Zap,
    search: '搜索标题或 SKU ID',
    action: '发布秒杀',
    path: 'seckill',
    suffix: '/ongoing',
    price: 'seckillPrice',
    priceLabel: '秒杀价',
  },
  flash: {
    name: '限时购',
    heading: '进行中的限时购',
    icon: Clock,
    search: '搜索标题或 SKU ID',
    action: '发布限时购',
    path: 'flash',
    suffix: '/ongoing',
    price: 'flashPrice',
    priceLabel: '限时价',
  },
}
const dates = { startTime: '开始时间', endTime: '结束时间' }
const tab = ref('coupon'),
  config = computed(() => types[tab.value]),
  sale = computed(() => ['flash', 'seckill'].includes(tab.value))
const rows = ref([]),
  keyword = ref(''),
  loading = ref(false),
  error = ref(''),
  saving = ref(false),
  visible = ref(false),
  form = ref({}),
  address = ref(''),
  days = ref(null)
const filtered = computed(() =>
  rows.value.filter((r) =>
    [r.title, r.promotionTitle, r.code, r.skuId]
      .join(' ')
      .toLowerCase()
      .includes(keyword.value.trim().toLowerCase()),
  ),
)
const money = (n) => (n == null ? '—' : '¥' + Number(n).toFixed(2))
const date = (s) => s?.replace('T', ' ').slice(0, 19)
let seq = 0
watch(
  tab,
  () => {
    keyword.value = ''
    rows.value = []
    load()
  },
  { immediate: true },
)
async function load() {
  const id = ++seq,
    c = config.value
  loading.value = true
  error.value = ''
  try {
    if (c) {
      const data = await http.get('/promotions/' + c.path + c.suffix)
      if (id === seq) rows.value = data || []
    } else {
      const data = await Promise.all(
        ['return-address', 'order-auto-confirm-days'].map((k) =>
          http.get('/trade/settings/' + k),
        ),
      )
      if (id === seq) {
        address.value = data[0] || ''
        days.value = Number(data[1])
      }
    }
  } catch (e) {
    if (id === seq) error.value = e.message || '加载失败，请刷新重试'
  } finally {
    if (id === seq) loading.value = false
  }
}
function localTime(d) {
  return new Date(d.getTime() - d.getTimezoneOffset() * 60000)
    .toISOString()
    .slice(0, 19)
}
function open() {
  form.value = { title: '' }
  if (tab.value === 'coupon')
    Object.assign(form.value, { category: '通用', code: '', minAmount: 0 })
  if (tab.value !== 'full')
    Object.assign(form.value, {
      startTime: localTime(new Date()),
      endTime: localTime(
        new Date(Date.now() + (sale.value ? 1 : 30) * 86400000),
      ),
    })
  visible.value = true
}
async function submit() {
  if (saving.value) return
  const f = form.value,
    c = config.value
  if (!f.title || (tab.value === 'coupon' && !f.code))
    return ElMessage.warning('请填写活动标题和必填信息')
  if (
    sale.value &&
    ![
      f.skuId,
      f.stockLimit,
      ...(tab.value === 'flash' ? [f.productId] : []),
    ].every((n) => Number.isSafeInteger(n) && n > 0)
  )
    return ElMessage.warning('请填写有效的商品编号和库存')
  if (
    !Number.isFinite(f[c.price]) ||
    (!sale.value && !Number.isFinite(f.minAmount))
  )
    return ElMessage.warning('请填写完整金额')
  if (
    tab.value !== 'full' &&
    (!f.startTime || !f.endTime || f.endTime <= f.startTime)
  )
    return ElMessage.warning('结束时间必须晚于开始时间')
  saving.value = true
  try {
    const { title, startTime, endTime, ...item } = f
    await http.post(
      '/promotions/' + c.path + '/admin/save',
      tab.value === 'flash' ? { title, startTime, endTime, items: [item] } : f,
    )
    visible.value = false
    keyword.value = ''
    ElMessage.success('已提交' + c.name)
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}
async function updateSetting(isAddress) {
  if (saving.value) return
  const value = isAddress ? address.value.trim() : String(days.value)
  if (
    isAddress
      ? !value
      : !Number.isInteger(days.value) || days.value < 1 || days.value > 30
  )
    return ElMessage.warning('请填写有效设置')
  saving.value = true
  try {
    await ElMessageBox.confirm(
      isAddress
        ? '确认更新平台退货地址？'
        : '确认发货 ' + value + ' 天后自动确认收货？',
      '更新交易设置',
      { confirmButtonText: '确认保存', cancelButtonText: '取消' },
    )
    await http.post(
      '/trade/settings/admin/' +
        (isAddress ? 'return-address' : 'order-auto-confirm-days'),
      { value },
    )
    ElMessage.success('设置已更新')
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  } finally {
    saving.value = false
  }
}
</script>
<style scoped>
.bar,
.summary {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  margin-bottom: 18px;
}
.bar h1 {
  margin-right: auto;
}
.bar :deep(.el-button + .el-button) {
  margin-left: 0;
}
.summary {
  font-size: 15px;
  font-weight: 600;
}
.summary svg,
.price {
  color: var(--hc-primary);
}
.summary .el-input {
  max-width: 230px;
  margin-left: auto;
}
:deep(.cell) {
  padding-block: 6px;
  overflow-wrap: anywhere;
}
small,
p {
  display: block;
  color: var(--hc-muted);
  font-size: 13px;
}
.settings {
  max-width: 660px;
  padding-bottom: 15px;
}
.settings .el-button {
  margin: 12px;
}
.settings .el-textarea + .el-button {
  margin-left: 0;
}
:deep(.el-drawer .el-input-number),
:deep(.el-drawer .el-date-editor) {
  width: 100%;
}
</style>
