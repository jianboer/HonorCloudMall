<template>
  <div v-loading="loading" class="consult-admin">
    <el-row :gutter="16">
      <el-col :span="8">
        <el-card>
          <template #header>
            <div class="list-head">
              <span>咨询队列</span>
              <el-select v-model="filterStatus" clearable placeholder="状态" size="small" style="width:120px" @change="loadList">
                <el-option label="待回复" value="WAITING" />
                <el-option label="处理中" value="IN_PROGRESS" />
                <el-option label="已解决" value="RESOLVED" />
                <el-option label="已关闭" value="CLOSED" />
              </el-select>
            </div>
          </template>
          <el-table :data="threads" highlight-current-row size="small" @row-click="pick">
            <el-table-column prop="orderNo" label="订单" width="100" show-overflow-tooltip />
            <el-table-column label="状态" width="88">
              <template #default="{ row }">
                <el-tag size="small">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="lastPreview" label="摘要" show-overflow-tooltip />
          </el-table>
          <el-pagination
            v-model:current-page="page"
            size="small"
            layout="prev, pager, next"
            :total="total"
            :page-size="15"
            style="margin-top:8px"
            @current-change="loadList"
          />
        </el-card>
      </el-col>
      <el-col :span="16">
        <el-card v-if="detail">
          <template #header>
            <span>{{ detail.thread.subject }} · {{ detail.thread.orderNo }}</span>
          </template>
          <el-alert type="info" :closable="false" show-icon style="margin-bottom:12px">
            <template #title>
              订单 {{ detail.orderContext.orderStatus }} · {{ detail.orderContext.logisticsLatest }}
            </template>
            <p style="margin:4px 0 0">运单：{{ detail.orderContext.shippingCompany }} {{ detail.orderContext.trackingNo || '无' }}</p>
            <p style="margin:4px 0 0">收货：{{ detail.orderContext.receiverSummary }}</p>
          </el-alert>
          <div ref="boxRef" class="chat-box">
            <div
              v-for="m in detail.messages"
              :key="m.id"
              class="bubble-row"
              :class="m.senderRole === 'ADMIN' ? 'mine' : 'buyer'"
            >
              <span class="role">{{ m.senderRole === 'ADMIN' ? '客服' : '买家' }}</span>
              <div class="bubble">{{ m.content }}</div>
              <span class="time">{{ m.createdAt }}</span>
            </div>
          </div>
          <el-input v-model="reply" type="textarea" :rows="2" maxlength="2000" placeholder="回复买家" />
          <div class="ops">
            <el-button type="primary" :loading="sending" @click="sendReply">回复</el-button>
            <el-button @click="setStatus('RESOLVED')">标记已解决</el-button>
            <el-button @click="setStatus('CLOSED')">关闭会话</el-button>
          </div>
        </el-card>
        <el-empty v-else description="从左侧选择一条咨询" />
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const loading = ref(false)
const threads = ref([])
const detail = ref(null)
const filterStatus = ref('WAITING')
const page = ref(1)
const total = ref(0)
const activeId = ref(null)
const reply = ref('')
const sending = ref(false)
const boxRef = ref(null)

onMounted(loadList)

function statusLabel(s) {
  const map = {
    WAITING: '待回复',
    IN_PROGRESS: '处理中',
    RESOLVED: '已解决',
    CLOSED: '已关闭'
  }
  return map[s] || s
}

async function loadList() {
  loading.value = true
  try {
    const res = await http.get('/aftersale/admin/consults', {
      params: { status: filterStatus.value || undefined, page: page.value, size: 15 }
    })
    threads.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

async function pick(row) {
  activeId.value = row.id
  loading.value = true
  try {
    detail.value = await http.get(`/aftersale/admin/consults/${row.id}`)
    await nextTick()
    const el = boxRef.value
    if (el) el.scrollTop = el.scrollHeight
  } finally {
    loading.value = false
  }
}

async function sendReply() {
  const text = (reply.value || '').trim()
  if (!text || !activeId.value) return
  sending.value = true
  try {
    detail.value = await http.post(`/aftersale/admin/consults/${activeId.value}/messages`, { content: text })
    reply.value = ''
    loadList()
    await nextTick()
    const el = boxRef.value
    if (el) el.scrollTop = el.scrollHeight
    ElMessage.success('已回复')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    sending.value = false
  }
}

async function setStatus(status) {
  if (!activeId.value) return
  await http.post(`/aftersale/admin/consults/${activeId.value}/status`, { status })
  ElMessage.success('状态已更新')
  detail.value = await http.get(`/aftersale/admin/consults/${activeId.value}`)
  loadList()
}
</script>

<style scoped>
.list-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.chat-box {
  height: 280px;
  overflow-y: auto;
  margin-bottom: 12px;
  padding: 8px;
  background: #f8fafc;
  border-radius: 8px;
}
.bubble-row {
  margin-bottom: 10px;
  max-width: 90%;
}
.bubble-row.mine {
  margin-left: auto;
  text-align: right;
}
.bubble-row.buyer {
  text-align: left;
}
.role {
  font-size: 11px;
  color: #64748b;
}
.bubble {
  display: inline-block;
  padding: 8px 10px;
  border-radius: 8px;
  background: #fff;
  border: 1px solid #e2e8f0;
  text-align: left;
  white-space: pre-wrap;
}
.bubble-row.mine .bubble {
  background: #ecfdf5;
  border-color: #a7f3d0;
}
.time {
  display: block;
  font-size: 11px;
  color: #94a3b8;
}
.ops {
  margin-top: 8px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>