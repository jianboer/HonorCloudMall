<template>
  <section>
    <header class="browse-heading">
      <h1>
        发现店铺<small>共 {{ total }} 家</small>
      </h1>
      <el-button
        v-if="loggedIn"
        link
        type="primary"
        @click="router.push('/shop-follows')"
        >我关注的店铺 →</el-button
      >
    </header>
    <form class="browse-controls" @submit.prevent="search">
      <el-input
        v-model="keyword"
        placeholder="输入店铺名称"
        clearable
        @clear="search"
      />
      <el-button type="primary" native-type="submit">搜店铺</el-button>
    </form>
    <div class="shops" v-loading="loading">
      <article v-for="s in shops" :key="s.id">
        <router-link :to="'/shops/' + s.id"
          ><img
            :src="
              s.logoUrl && !s.logoUrl.includes('placehold.co')
                ? s.logoUrl
                : '/store/cloud.svg'
            "
            @error.once="$event.target.src = '/store/cloud.svg'"
            class="logo"
            alt=""
          />
          <div>
            <h2>{{ s.name }}</h2>
            <p>{{ s.intro }}</p>
          </div></router-link
        >
        <footer>
          <el-button link @click="toggleFollow(s.id)">{{
            followedIds.has(s.id) ? '已关注' : '+ 关注'
          }}</el-button>
          <el-button round plain type="primary" @click="enter(s.id)"
            >进店逛逛 →</el-button
          >
        </footer>
      </article>
    </div>
    <el-empty v-if="!loading && !shops.length" description="没有找到相关店铺"
      ><el-button @click="clearSearch">查看全部店铺</el-button></el-empty
    >
    <el-pagination
      v-if="total > 12"
      class="browse-pages"
      v-model:current-page="current"
      :page-size="12"
      :total="total"
      layout="prev, pager, next"
      @current-change="load"
    />
  </section>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api'

const router = useRouter()
const loading = ref(false)
const current = ref(1),
  total = ref(0),
  query = ref('')
function clearSearch() {
  keyword.value = ''
  search()
}
function search() {
  query.value = keyword.value.trim()
  current.value = 1
  load()
}
let seq = 0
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
  } catch {
    /* ignore */
  }
}

async function load() {
  const request = ++seq
  loading.value = true
  try {
    const page = await http.get('/products/shops', {
      params: {
        page: current.value,
        size: 12,
        keyword: query.value || undefined,
      },
    })
    if (request !== seq) return
    total.value = Number(page.total)
    shops.value = page.records || []
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    if (request === seq) loading.value = false
  }
}

function enter(shopId) {
  router.push(`/shops/${shopId}`)
}

async function toggleFollow(shopId) {
  if (!localStorage.getItem('token')) {
    router.push('/login')
    return
  }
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
.el-input {
  max-width: 380px;
}
.shops {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 16px;
}
article {
  padding: 22px;
  background: white;
  border-radius: 12px;
  border: 1px solid #f2e8df;
  transition: border-color 0.2s;
}
article:hover {
  border-color: #ffb380;
}
article a,
footer {
  display: flex;
  gap: 18px;
  align-items: center;
  color: inherit;
  text-decoration: none;
}
.logo {
  width: 66px;
  height: 66px;
  object-fit: contain;
  border-radius: 10px;
}
h2 {
  font-size: 17px;
  margin: 0;
}
p {
  margin: 8px 0 0;
  font-size: 13px;
  color: var(--hc-muted);
}
footer {
  border-top: 1px dashed #eee2d7;
  padding-top: 14px;
  margin-top: 18px;
  justify-content: space-between;
}
</style>
