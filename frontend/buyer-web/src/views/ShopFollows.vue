<template>
  <div v-loading="loading">
    <PageHeader title="关注的店铺" subtitle="快速进入已关注店铺选购商品" />
    <el-row :gutter="16">
      <el-col v-for="s in shops" :key="s.id" :xs="24" :sm="12" :md="8">
        <el-card shadow="hover" class="shop-card">
          <div class="shop-body" @click="enter(s.id)">
            <img :src="s.logoUrl && !s.logoUrl.includes('placehold.co') ? s.logoUrl : '/store/cloud.svg'" @error.once="$event.target.src='/store/cloud.svg'" class="logo" alt="" />
            <div>
              <h3>{{ s.name }}</h3>
              <p class="intro">{{ s.intro || '暂无简介' }}</p>
            </div>
          </div>
          <el-button size="small" type="info" @click.stop="unfollow(s.id)">取消关注</el-button>
        </el-card>
      </el-col>
    </el-row>
    <el-empty v-if="!loading && !shops.length" description="还没有关注店铺，去店铺列表看看吧">
      <el-button type="primary" @click="$router.push('/shops')">去店铺列表</el-button>
    </el-empty>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'
import PageHeader from '../components/PageHeader.vue'

const router = useRouter()
const loading = ref(false)
const shops = ref([])

onMounted(load)

async function load() {
  loading.value = true
  try {
    shops.value = await http.get('/shops/followed')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

function enter(shopId) {
  router.push(`/shops/${shopId}`)
}

async function unfollow(shopId) {
  try {
    await http.delete(`/shops/${shopId}/follow`)
    ElMessage.success('已取消关注')
    await load()
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>

<style scoped>
.shop-card {
  margin-bottom: 16px;
}
.shop-body {
  display: flex;
  gap: 12px;
  cursor: pointer;
  margin-bottom: 12px;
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
.intro {
  color: var(--hc-muted);
  font-size: 13px;
  margin: 4px 0 0;
  min-height: 1.4em;
  line-height: 1.4;
}
</style>