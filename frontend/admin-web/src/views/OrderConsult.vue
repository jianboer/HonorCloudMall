<template>
  <section>
    <div class="head">
      <h1 class="page-title">订单客服</h1>
      <el-button
        :icon="RefreshCw"
        :loading="loading"
        :disabled="busy"
        @click="refresh"
        >刷新</el-button
      >
    </div>
    <div class="workspace">
      <el-card>
        <template #header
          ><div class="head">
            <strong><MessagesSquare :size="18" />咨询队列</strong
            ><el-tag v-if="!error && !loading">{{ total }} 条</el-tag>
          </div></template
        >
        <el-select
          v-model="filter"
          aria-label="会话状态"
          :disabled="busy"
          @change="changePage(1)"
        >
          <el-option label="全部会话" value="all" /><el-option
            v-for="(label, key) in states"
            :key="key"
            :value="key"
            :label="label"
          />
        </el-select>
        <div class="queue" v-loading="loading">
          <el-alert
            v-if="error"
            :title="error"
            type="error"
            :closable="false"
          />
          <el-empty
            v-else-if="!threads.length && !loading"
            :image-size="70"
            description="暂无咨询"
          />
          <button
            v-for="row in threads"
            :key="row.id"
            :disabled="busy || loading"
            class="thread"
            :aria-pressed="active === row.id"
            @click="pick(row.id)"
          >
            <span class="head"
              ><b>{{ row.subject || '订单咨询' }}</b
              ><el-tag size="small" :type="colors[row.status] || 'info'">{{
                states[row.status] || row.status
              }}</el-tag></span
            >
            <span class="preview"
              ><em v-if="drafts[row.id]?.trim()">[草稿] </em
              >{{
                drafts[row.id]?.trim() || row.lastPreview || '暂无消息'
              }}</span
            >
            <small>{{ row.orderNo }}</small><small>{{
              date(row.lastMessageAt)
            }}</small>
          </button>
        </div>
        <el-pagination
          v-if="total > size"
          size="small"
          layout="prev,pager,next"
          :pager-count="5"
          :current-page="page"
          :disabled="busy || loading"
          :page-size="size"
          :total="total"
          @current-change="changePage"
        />
      </el-card>
      <el-card>
        <el-skeleton v-if="reading" :rows="8" animated />
        <el-result
          v-else-if="problem"
          icon="warning"
          title="会话读取失败"
          :sub-title="problem"
          ><template #extra
            ><el-button @click="pick(active)">重试</el-button></template
          ></el-result
        >
        <el-empty
          v-else-if="!detail"
          :image-size="105"
          description="选择一条咨询，查看订单和消息"
        />
        <template v-else>
          <div class="head">
            <strong>{{ detail.thread.subject || '订单咨询' }}</strong
            ><el-tag :type="colors[state] || 'info'">{{
              states[state] || state
            }}</el-tag>
          </div>
          <div class="context">
            <b>订单 {{ detail.thread.orderNo }}</b> ·
            {{
              orders[context.orderStatus] ||
              context.orderStatus ||
              '暂无订单状态'
            }}
            <div>
              <Truck :size="15" />{{
                [
                  context.shippingCompany,
                  context.trackingNo,
                  context.logisticsLatest,
                ]
                  .filter(Boolean)
                  .join(' · ') || '暂无物流信息'
              }}
            </div>
            <div>
              <MapPin :size="15" />{{
                context.receiverSummary || '暂无收货信息'
              }}
            </div>
          </div>
          <div class="chat" ref="box" role="log" aria-label="咨询记录">
            <div
              v-for="m in detail.messages"
              :key="m.id"
              :class="{ mine: m.senderRole === 'ADMIN' }"
            >
              <small
                >{{ senders[m.senderRole] || m.senderRole }} ·
                {{ date(m.createdAt) }}</small
              >
              <p>{{ m.content }}</p>
            </div>
          </div>
          <el-alert
            v-if="state === 'CLOSED'"
            title="会话已关闭，仅可查看历史消息"
            type="info"
            :closable="false"
          />
          <template v-else>
            <el-input
              v-model="drafts[active]"
              type="textarea"
              :rows="3"
              :disabled="busy"
              :maxlength="2000"
              show-word-limit
              placeholder="回复买家"
              aria-label="回复买家"
            />
            <div class="actions">
              <el-button
                v-if="state !== 'RESOLVED'"
                :disabled="busy"
                @click="setStatus('RESOLVED')"
                >标记已解决</el-button
              >
              <el-button
                type="danger"
                plain
                :disabled="busy"
                @click="setStatus('CLOSED')"
                >关闭会话</el-button
              >
              <el-button
                type="primary"
                :icon="Send"
                :disabled="busy || !drafts[active]?.trim()"
                @click="send"
                >发送回复</el-button
              >
            </div>
          </template>
        </template>
      </el-card>
    </div>
  </section>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElEmpty,
  ElInput,
  ElMessage,
  ElMessageBox,
  ElOption,
  ElPagination,
  ElResult,
  ElSelect,
  ElSkeleton,
  ElTag,
} from 'element-plus'
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { MessagesSquare, RefreshCw, Truck, MapPin, Send } from '@lucide/vue'
import http from '../api'
const base = '/aftersale/admin/consults'
const states = {
  WAITING: '待回复',
  IN_PROGRESS: '处理中',
  RESOLVED: '已解决',
  CLOSED: '已关闭',
}
const colors = {
  WAITING: 'warning',
  IN_PROGRESS: 'primary',
  RESOLVED: 'success',
}
const orders = {
  CREATED: '待支付',
  PAID: '待发货',
  SHIPPED: '已发货',
  COMPLETED: '已完成',
  REFUNDING: '退款中',
  REFUNDED: '已退款',
  CANCELLED: '已取消',
}
const senders = { ADMIN: '客服', BUYER: '买家', SYSTEM: '系统' }
const filter = ref('WAITING'),
  threads = ref([]),
  page = ref(1),
  size = 15,
  total = ref(0),
  loading = ref(false),
  error = ref('')
const active = ref(null),
  detail = ref(null),
  reading = ref(false),
  problem = ref(''),
  busy = ref(false),
  drafts = reactive({}),
  box = ref(null)
const state = computed(() => detail.value?.thread.status)
const context = computed(() => detail.value?.orderContext || {})
const date = (v) => (v ? String(v).replace('T', ' ').slice(0, 19) : '—')
let listSeq = 0,
  readSeq = 0
onMounted(() => load())
function changePage(n) {
  active.value = null
  detail.value = null
  problem.value = ''
  reading.value = false
  readSeq++
  threads.value = []
  load(n)
}
function refresh() {
  load()
  if (active.value != null) pick(active.value)
}
async function load(next = page.value) {
  const id = ++listSeq
  loading.value = true
  error.value = ''
  try {
    const res = await http.get(base, {
      params: {
        status: filter.value === 'all' ? undefined : filter.value,
        page: next,
        size,
      },
    })
    if (id !== listSeq) return
    if (next > 1 && !res.records.length)
      return load(Math.max(1, Math.min(next - 1, Math.ceil(res.total / size))))
    threads.value = res.records
    total.value = res.total
    page.value = next
  } catch (e) {
    if (id === listSeq) {
      threads.value = []
      total.value = 0
      error.value = e.message || '队列加载失败，请刷新'
    }
  } finally {
    if (id === listSeq) loading.value = false
  }
}
async function scroll() {
  await nextTick()
  if (box.value) box.value.scrollTop = box.value.scrollHeight
}
async function pick(id) {
  const request = ++readSeq
  active.value = id
  reading.value = true
  detail.value = null
  problem.value = ''
  try {
    const data = await http.get(base + '/' + id)
    if (request !== readSeq) return
    detail.value = data
  } catch (e) {
    if (request === readSeq) problem.value = e.message || '请稍后重试'
  } finally {
    if (request === readSeq) {
      reading.value = false
      scroll()
    }
  }
}
async function send() {
  const id = active.value,
    content = drafts[id]?.trim()
  if (!content || busy.value || !detail.value || state.value === 'CLOSED')
    return
  busy.value = true
  try {
    detail.value = await http.post(base + '/' + id + '/messages', { content })
    delete drafts[id]
    ElMessage.success('已回复')
    await Promise.all([scroll(), load()])
  } catch (e) {
    ElMessage.error(e.message || '回复失败，草稿已保留')
  } finally {
    busy.value = false
  }
}
async function setStatus(status) {
  if (busy.value || !detail.value || state.value === 'CLOSED') return
  const id = active.value,
    close = status === 'CLOSED'
  busy.value = true
  try {
    const title = close ? '关闭会话' : '标记已解决'
    const note = close
      ? '关闭后将无法继续回复。' +
        (drafts[id]?.trim() ? '未发送的草稿将被清除。' : '')
      : ''
    await ElMessageBox.confirm(
      '订单 ' + detail.value.thread.orderNo + '，确认' + title + '？' + note,
      title,
      {
        type: 'warning',
        confirmButtonText: '确认操作',
        cancelButtonText: '取消',
      },
    )
    await http.post(base + '/' + id + '/status', { status })
    if (close) delete drafts[id]
    ElMessage.success('会话' + states[status])
    await Promise.all([pick(id), load()])
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.head,
strong,
.actions,
.context div {
  display: flex;
  align-items: center;
  gap: 9px;
}
.head {
  justify-content: space-between;
}
section > .head {
  margin-bottom: 18px;
}
.workspace {
  display: grid;
  grid-template-columns: clamp(285px, 31%, 380px) minmax(0, 1fr);
  gap: 18px;
  align-items: start;
  overflow-wrap: anywhere;
}
strong svg,
em {
  color: var(--hc-primary);
  font-style: normal;
}
.queue {
  margin: 14px 0;
  max-height: 60vh;
  min-height: 90px;
  overflow: auto;
}
.thread {
  border: 1px solid var(--hc-line);
  border-radius: 10px;
  background: var(--hc-surface);
  font: inherit;
  color: inherit;
  font-size: 14px;
  text-align: left;
  cursor: pointer;
  padding: 12px;
  width: 100%;
  margin-bottom: 9px;
}
.thread:hover,
.thread[aria-pressed='true'] {
  background: var(--hc-soft);
  border-color: var(--el-color-primary-light-5);
}
.preview,
.thread b {
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}
.preview {
  display: block;
  margin: 9px 0;
}
small {
  display: block;
  font-size: 12px;
  color: var(--hc-muted);
  line-height: 1.6;
}
.context {
  padding: 14px;
  background: var(--hc-bg);
  margin: 16px 0 0;
  border-radius: 10px;
  font-size: 13px;
}
.context div {
  margin-top: 8px;
  color: var(--hc-muted);
}
.context svg {
  flex: none;
}
.chat {
  height: clamp(230px, 33vh, 435px);
  overflow: auto;
  padding: 16px 4px;
}
.chat p {
  display: inline-block;
  text-align: left;
  white-space: pre-wrap;
  max-width: 87%;
  font-size: 14px;
  line-height: 1.6;
  padding: 10px 14px;
  background: var(--hc-bg);
  border-radius: 3px 14px 14px;
  margin: 5px 0 16px;
}
.mine {
  text-align: right;
}
.mine p {
  background: var(--hc-soft);
  border-radius: 14px 3px 14px 14px;
  color: var(--hc-strong);
}
.actions {
  flex-wrap: wrap;
  margin-top: 12px;
}
.actions :deep(.el-button + .el-button) {
  margin-left: 0;
}
.actions :deep(.el-button:last-child) {
  margin-left: auto;
}
@media (max-width: 960px) {
  .workspace {
    grid-template-columns: minmax(0, 1fr);
  }
  .queue {
    max-height: 230px;
  }
}
</style>
