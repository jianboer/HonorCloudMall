<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="head">
        <span>消息中心</span>
        <el-button v-if="unreadCount" size="small" type="primary" link @click="readAll">全部标为已读</el-button>
      </div>
    </template>
    <el-empty v-if="!rows.length" description="暂无消息" />
    <el-timeline v-else>
      <el-timeline-item v-for="n in rows" :key="n.id" :timestamp="n.createdAt">
        <strong>{{ n.title }}</strong>
        <p>{{ n.content }}</p>
        <el-tag v-if="n.readFlag === 0" size="small" type="warning">未读</el-tag>
        <el-button v-if="n.readFlag === 0" link type="primary" @click="read(n.id)">标为已读</el-button>
      </el-timeline-item>
    </el-timeline>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const rows = ref([])
const unreadCount = ref(0)

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    await refresh()
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

async function refresh() {
  rows.value = await http.get('/users/notifications')
  unreadCount.value = rows.value.filter((n) => n.readFlag === 0).length
}

async function read(id) {
  await http.post(`/users/notifications/${id}/read`)
  await refresh()
}

async function readAll() {
  const pending = rows.value.filter((n) => n.readFlag === 0)
  await Promise.all(pending.map((n) => http.post(`/users/notifications/${n.id}/read`)))
  ElMessage.success('已全部标为已读')
  await refresh()
}
</script>

<style scoped>
.head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>