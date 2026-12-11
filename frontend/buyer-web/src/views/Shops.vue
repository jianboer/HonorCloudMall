<template>
  <el-card v-loading="loading">
    <template #header>
      <div class="header-row">
        <span>店铺列表</span>
        <el-button v-if="loggedIn" link type="primary" @click="router.push('/shop-follows')">我关注的店铺</el-button>
      </div>
    </template>
    <el-input v-model="keyword" placeholder="搜索店铺" clearable style="max-width:280px;margin-bottom:12px" @keyup.enter="load" />
    <el-button type="primary" @click="load">搜索</el-button>
    <el-row :gutter="16" style="margin-top:16px">
      <el-col v-for="s in shops" :key="s.id" :span="8">
        <el-card shadow="hover" class="shop">
          <div class="shop-body" @click="enter(s.id)">
            <img :src="s.logoUrl || 'https://placehold.co/80'" class="logo" alt="" />
            <div class="shop-meta">
              <h3>{{ s.name }}</h3>
              <p class="intro">{{ s.intro || '暂无简介' }}</p>
            </div>
          </div>
          <el-button
            v-if="loggedIn"
            size="small"
            :type="followedIds.has(s.id) ? 'info' : 'primary'"
            @click.stop="toggleFollow(s.id)"
          >{{ followedIds.has(s.id) ? '已关注' : '关注' }}</el-button>
        </el-card>
      </el-col>
    </el-row>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const shops = ref([])
const keyword = ref('')
const loggedIn = ref(!!localStorage.getItem('token'))
const followedIds = ref(new Set())

onMounted(async () => {
  await load()
  if (loggedIn.value) await loadFollowed()
})

async function loadFollowed() {
  try {
    const list = await http.get('/shops/followed')
    followedIds.value = new Set((list || []).map((s) => s.id))
  } catch { /* ignore */ }
}

async function load() {
  loading.value = true
  try {
    const page = await http.get('/products/shops', { params: { page: 1, size: 30, keyword: keyword.value || undefined } })
    shops.value = page.records || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function enter(shopId) {
  router.push(`/shops/${shopId}`)
}

async function toggleFollow(shopId) {
  if (!localStorage.getItem('token')) { router.push('/login'); return }
  try {
    if (followedIds.value.has(shopId)) {
      await http.delete(`/shops/${shopId}/follow`)
      followedIds.value.delete(shopId)
      ElMessage.success('已取消关注')
    } else {
      await http.post(`/shops/${shopId}/follow`)
      followedIds.value.add(shopId)
      ElMessage.success('已关注')
    }
    followedIds.value = new Set(followedIds.value)
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>

<style scoped>
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.shop { margin-bottom: 12px; }
.shop-body {
  display: flex;
  gap: 12px;
  cursor: pointer;
  align-items: flex-start;
  min-height: 64px;
}
.logo {
  width: 64px;
  height: 64px;
  min-width: 64px;
  min-height: 64px;
  flex-shrink: 0;
  border-radius: 8px;
  object-fit: cover;
  background: #f1f5f9;
}
.shop-meta {
  min-width: 0;
  flex: 1;
}
.shop-meta h3 {
  margin: 0 0 4px;
  font-size: 16px;
  line-height: 1.3;
}
.intro {
  margin: 0;
  color: var(--hc-muted);
  font-size: 13px;
  line-height: 1.4;
  min-height: 1.4em;
}
</style>