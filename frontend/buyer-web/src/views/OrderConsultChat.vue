<template>
  <div v-loading="loading" class="consult-page">
    <el-page-header @back="router.push('/consults')" content="订单客服咨询" />

    <el-row v-if="detail" :gutter="16" style="margin-top:16px">
      <el-col :xs="24" :md="8">
        <el-card shadow="never" class="ctx-card">
          <template #header>订单信息</template>
          <el-descriptions :column="1" size="small" border>
            <el-descriptions-item label="订单号">{{ detail.orderContext.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="状态">{{ detail.orderContext.orderStatus }}</el-descriptions-item>
            <el-descriptions-item label="实付">¥{{ detail.orderContext.payAmount }}</el-descriptions-item>
            <el-descriptions-item label="物流">{{ detail.orderContext.shippingCompany }} {{ detail.orderContext.trackingNo || '—' }}</el-descriptions-item>
            <el-descriptions-item label="最新轨迹">{{ detail.orderContext.logisticsLatest }}</el-descriptions-item>
            <el-descriptions-item label="收货">{{ detail.orderContext.receiverSummary }}</el-descriptions-item>
          </el-descriptions>
          <p class="progress">
            处理进度：
            <el-tag size="small">{{ statusLabel(detail.thread.status) }}</el-tag>
          </p>
          <el-button link type="primary" @click="router.push(`/orders/${detail.thread.orderId}`)">查看订单详情</el-button>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="16">
        <el-card shadow="never" class="chat-card">
          <div ref="boxRef" class="chat-box">
            <div
              v-for="m in detail.messages"
              :key="m.id"
              class="bubble-row"
              :class="m.senderRole === 'BUYER' ? 'mine' : 'agent'"
            >
              <span class="role">{{ m.senderRole === 'BUYER' ? '我' : '客服' }}</span>
              <div class="bubble">{{ m.content }}</div>
              <span class="time">{{ m.createdAt }}</span>
            </div>
          </div>
          <template v-if="detail.thread.status !== 'CLOSED'">
            <el-input
              v-model="draft"
              type="textarea"
              :rows="3"
              maxlength="2000"
              show-word-limit
              placeholder="描述您的问题，如：物流显示签收但未收到"
            />
            <el-button type="primary" style="margin-top:8px" :loading="sending" @click="send">发送</el-button>
          </template>
          <el-alert v-else type="info" :closable="false" show-icon title="会话已关闭，如需继续请从订单详情重新发起。" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const sending = ref(false)
const detail = ref(null)
const draft = ref('')
const boxRef = ref(null)

onMounted(load)

function statusLabel(s) {
  const map = {
    WAITING: '待客服回复',
    IN_PROGRESS: '处理中',
    RESOLVED: '已解决',
    CLOSED: '已关闭'
  }
  return map[s] || s
}

async function load() {
  loading.value = true
  try {
    detail.value = await http.get(`/aftersale/consults/${route.params.id}`)
    await nextTick()
    scrollBottom()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function scrollBottom() {
  const el = boxRef.value
  if (el) el.scrollTop = el.scrollHeight
}

async function send() {
  const text = (draft.value || '').trim()
  if (!text) {
    ElMessage.warning('请输入消息')
    return
  }
  sending.value = true
  try {
    detail.value = await http.post(`/aftersale/consults/${route.params.id}/messages`, { content: text })
    draft.value = ''
    await nextTick()
    scrollBottom()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    sending.value = false
  }
}
</script>

<style scoped>
.consult-page {
  display: block;
}
.ctx-card .progress {
  margin: 12px 0 8px;
  font-size: 13px;
}
.chat-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
}
.chat-box {
  height: 360px;
  overflow-y: auto;
  padding: 8px 4px;
  margin-bottom: 12px;
  background: #f8fafc;
  border-radius: 8px;
}
.bubble-row {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  margin-bottom: 12px;
  max-width: 85%;
}
.bubble-row.mine {
  align-self: flex-end;
  align-items: flex-end;
  margin-left: auto;
}
.bubble-row.agent {
  align-self: flex-start;
}
.role {
  font-size: 11px;
  color: var(--hc-muted);
  margin-bottom: 2px;
}
.bubble {
  padding: 8px 12px;
  border-radius: 10px;
  background: #fff;
  border: 1px solid #e2e8f0;
  white-space: pre-wrap;
  word-break: break-word;
}
.bubble-row.mine .bubble {
  background: var(--hc-primary-soft);
  border-color: #bfdbfe;
}
.time {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 2px;
}
</style>