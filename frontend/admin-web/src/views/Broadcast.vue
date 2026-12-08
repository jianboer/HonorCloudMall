<template>
  <el-card>
    <template #header>全员通知</template>
    <el-form :model="form" label-width="80px" style="max-width:560px">
      <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
      <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
      <el-button type="primary" @click="send">发送</el-button>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api'

const form = reactive({ title: '平台公告', content: '' })

async function send() {
  const count = await http.post('/users/admin/notifications/broadcast', form)
  ElMessage.success(`已推送 ${count} 位用户`)
}
</script>