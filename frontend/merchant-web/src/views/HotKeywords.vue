<template>
  <el-card>
    <template #header>店铺热搜词</template>
    <el-input v-model="keyword" placeholder="关键词" style="width:240px;margin-right:8px" />
    <el-button type="primary" @click="add">添加</el-button>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams } from '../api'

const keyword = ref('')

async function add() {
  await http.post('/merchant/hot-keywords', null, { params: merchantShopParams({ keyword: keyword.value }) })
  keyword.value = ''
  ElMessage.success('已添加')
}
</script>