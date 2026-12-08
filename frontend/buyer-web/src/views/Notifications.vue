<template>
  <el-card v-loading="loading">
    <template #header>消息中心</template>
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

onMounted(async () => {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  loading.value = true
  try {
    rows.value = await http.get('/users/notifications')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
})

async function read(id) {
  await http.post(`/users/notifications/${id}/read`)
  rows.value = await http.get('/users/notifications')
}
</script>