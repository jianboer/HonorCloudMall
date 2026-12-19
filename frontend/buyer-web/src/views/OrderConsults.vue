<template>
  <div class="service-area" v-loading="loading">
    <ServiceHeader
      title="订单客服"
      subtitle="查看与平台客服的对话记录与处理进度"
    />
    <div class="service-tools">
      <el-input
        style="max-width: 360px"
        v-model="query"
        clearable
        placeholder="搜索订单号、主题或消息"
      /><el-button type="primary" @click="router.push('/orders')"
        >从订单发起咨询</el-button
      >
    </div>
    <el-empty
      v-if="!results.length"
      :description="threads.length ? '未找到匹配的咨询' : '暂无咨询记录'"
    />
    <button
      v-for="row in results"
      :key="row.id"
      class="thread-link"
      @click="openThread(row)"
    >
      <div>
        <strong>{{ row.subject || '订单咨询' }}</strong
        ><small
          >订单号 {{ row.orderNo }} · {{ dateText(row.lastMessageAt) }}</small
        ><small>{{ row.lastPreview }}</small>
      </div>
      <el-tag round>{{ statusLabel(row.status) }}</el-tag> 查看对话 →
    </button>
  </div>
</template>

<script setup>
import { dateText } from '../utils/orders'
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'
import ServiceHeader from '../components/ServiceHeader.vue'

const loading = ref(false)
const threads = ref([])
const router = useRouter()

const query = ref('')
const results = computed(() =>
  threads.value.filter((r) =>
    [r.orderNo, r.subject, r.lastPreview]
      .join(' ')
      .includes(query.value.trim()),
  ),
)
onMounted(load)

async function load() {
  loading.value = true
  try {
    threads.value = await http.get('/aftersale/consults/mine')
  } finally {
    loading.value = false
  }
}

function statusLabel(s) {
  const map = {
    WAITING: '待客服回复',
    IN_PROGRESS: '处理中',
    RESOLVED: '已解决',
    CLOSED: '已关闭',
  }
  return map[s] || s
}

function openThread(row) {
  router.push(`/consults/${row.id}`)
}
</script>
