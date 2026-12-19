<template>
  <div class="ops">
    <div class="op-head">
      <h1>商品评价</h1>
      <el-button :loading="loading" @click="load"
        ><RefreshCw :size="16" />刷新</el-button
      >
    </div>
    <div class="metrics">
      <button
        class="metric"
        v-for="[key, title, icon] in tabs"
        :key="key"
        :aria-pressed="state === key"
        @click="select(key)"
      >
        <component :is="icon" :size="21" />{{ title
        }}<strong>{{
          loading || error ? '—' : rows.filter((r) => match(r, key)).length
        }}</strong>
      </button>
    </div>
    <section class="panel" v-loading="loading">
      <div class="tools">
        <el-input
          v-model="query"
          placeholder="商品编号、用户、评价或回复"
          clearable
          aria-label="搜索评价"
          ><template #prefix><Search :size="16" /></template
        ></el-input>
        <el-select
          v-model="rating"
          clearable
          placeholder="全部星级"
          aria-label="评价星级"
          ><el-option
            v-for="n in 5"
            :key="n"
            :value="6 - n"
            :label="6 - n + ' 星'"
        /></el-select>
        <el-button @click="reset">重置</el-button
        ><small class="push">共 {{ filtered.length }} 条</small>
      </div>
      <el-empty v-if="error" :description="error"
        ><el-button @click="load">重试</el-button></el-empty
      >
      <el-empty
        v-else-if="!loading && !filtered.length"
        description="暂无符合条件的评价"
      />
      <article v-else v-for="r in visible" :key="r.id">
        <div class="meta inline">
          <b>{{ r.username || '匿名用户' }}</b><span
            class="stars"
            :aria-label="r.rating + ' 星'"
            ><Star
              v-for="n in 5"
              :key="n"
              :size="16"
              :fill="n <= r.rating ? 'currentColor' : 'none'" /></span
          ><small>商品 #{{ r.productId }}</small
          ><small>{{ date(r.createdAt) }}</small>
          <el-button
            class="push"
            v-if="!r.merchantReply"
            type="primary"
            plain
            size="small"
            @click="open(r)"
            ><Reply :size="15" />回复</el-button
          ><el-tag v-else class="push" type="success" round>已回复</el-tag>
        </div>
        <p>{{ r.content || '用户未填写文字评价' }}</p>
        <div class="inline" v-if="photos(r).length">
          <el-image
            v-for="(url, i) in photos(r)"
            :key="i"
            :src="url"
            fit="cover"
            loading="lazy"
            alt="买家晒图"
            :preview-src-list="photos(r)"
            :initial-index="i"
            preview-teleported
            ><template #error
              ><span class="muted">加载失败</span></template
            ></el-image
          >
        </div>
        <div class="answer" v-if="r.merchantReply">
          <b>商家回复</b> <small>{{ date(r.repliedAt) }}</small>
          <p>{{ r.merchantReply }}</p>
        </div>
      </article>
      <el-pagination
        v-if="filtered.length > 10"
        v-model:current-page="page"
        :total="filtered.length"
        :page-size="10"
        layout="prev,pager,next"
      />
    </section>
    <el-dialog
      v-model="dialog"
      title="回复评价"
      width="min(520px,94vw)"
      :show-close="!saving"
      :close-on-click-modal="false"
      :close-on-press-escape="!saving"
    >
      <div class="intro" v-if="current">
        <b>{{ current.username }} · 商品 #{{ current.productId }}</b>
        <p>{{ current.content || '用户未填写文字评价' }}</p>
      </div>
      <el-input
        v-model="reply"
        type="textarea"
        :rows="5"
        maxlength="512"
        show-word-limit
        :disabled="saving"
        aria-label="回复内容"
        placeholder="输入要公开展示的商家回复"
        @input="failure = ''"
      />
      <p v-if="failure" role="alert">{{ failure }}</p>
      <template #footer
        ><el-button :disabled="saving" @click="dialog = false">取消</el-button
        ><el-button
          type="primary"
          :loading="saving"
          :disabled="!reply.trim()"
          @click="send"
          >确认回复</el-button
        ></template
      >
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, computed, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  MessageSquare,
  Clock,
  CheckCircle,
  Star,
  Search,
  RefreshCw,
  Reply,
} from '@lucide/vue'
import { useShopList, safeUrl } from '../useShopList'
const { rows, loading, error, saving, failure, load, save } =
  useShopList('/merchant/reviews')
const route = useRoute(),
  router = useRouter()
const tabs = [
  ['all', '全部评价', MessageSquare],
  ['pending', '待回复', Clock],
  ['done', '已回复', CheckCircle],
]
const state = computed(() =>
  ['pending', 'done'].includes(route.query.reply) ? route.query.reply : 'all',
)
function select(key) {
  router.replace({ query: key === 'all' ? {} : { reply: key } })
}
const match = (r, key) =>
  key === 'all' || (key === 'done') === !!r.merchantReply
const query = ref(''),
  rating = ref(),
  page = ref(1),
  current = ref(null),
  dialog = ref(false),
  reply = ref('')
const date = (v) => v?.replace('T', ' ').slice(0, 16) || ''
const photos = (r) =>
  (r.imageUrls || '')
    .split(',')
    .map((s) => s.trim())
    .filter(safeUrl)
const filtered = computed(() =>
  rows.value.filter(
    (r) =>
      match(r, state.value) &&
      (!rating.value || r.rating === rating.value) &&
      [r.productId, r.username, r.content, r.merchantReply]
        .join(' ')
        .toLowerCase()
        .includes(query.value.trim().toLowerCase()),
  ),
)
const visible = computed(() =>
  filtered.value.slice((page.value - 1) * 10, page.value * 10),
)
watch([state, query, rating], () => (page.value = 1))
watch(
  rows,
  () =>
    (page.value = Math.min(
      page.value,
      Math.max(1, Math.ceil(filtered.value.length / 10)),
    )),
)
function reset() {
  query.value = ''
  rating.value = undefined
  select('all')
}
function open(row) {
  current.value = row
  reply.value = failure.value = ''
  dialog.value = true
}
async function send() {
  if (!reply.value.trim() || current.value.merchantReply) return
  if (
    await save(
      '/merchant/reviews/' + current.value.id + '/reply',
      { reply: reply.value.trim() },
      {},
      '已回复评价',
    )
  )
    dialog.value = false
}
</script>
<style scoped>
.metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 18px;
}
.metric {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 18px;
  font: inherit;
  font-weight: 600;
  color: inherit;
  cursor: pointer;
}
.metric svg,
.stars,
.answer b {
  color: var(--hc-accent);
}
.metric[aria-pressed='true'] {
  background: linear-gradient(115deg, var(--hc-accent), var(--hc-primary));
  color: white;
}
.metric[aria-pressed='true'] svg {
  color: white;
}
.metric strong {
  margin-left: auto;
  font-size: 24px;
}
article {
  border-top: 1px solid var(--hc-line);
  padding: 16px 0;
  overflow-wrap: anywhere;
}
article p,
.intro p {
  white-space: pre-wrap;
  margin-top: 10px;
  line-height: 1.7;
  overflow-wrap: anywhere;
}
.stars {
  display: flex;
  gap: 3px;
}
.answer {
  margin-top: 12px;
  background: var(--wash);
  border-radius: 10px;
  padding: 12px 16px;
}
.el-image {
  width: 78px;
  height: 78px;
  border-radius: 8px;
  margin-top: 12px;
}
</style>
