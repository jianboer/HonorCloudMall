<template>
  <div v-loading="loading">
    <PageHeader title="订单客服" subtitle="查看与平台客服的对话记录与处理进度" />
    <el-empty v-if="!threads.length" description="暂无咨询，可在订单详情点击「联系客服」" />
    <el-table v-else :data="threads" @row-click="openThread">
      <el-table-column prop="orderNo" label="订单号" width="180" />
      <el-table-column prop="subject" label="主题" show-overflow-tooltip />
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag size="small">{{ statusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastPreview" label="最近消息" show-overflow-tooltip />
      <el-table-column prop="lastMessageAt" label="更新时间" width="170" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'

const loading = ref(false)
const threads = ref([])
const router = useRouter()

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
    CLOSED: '已关闭'
  }
  return map[s] || s
}

function openThread(row) {
  router.push(`/consults/${row.id}`)
}
</script>