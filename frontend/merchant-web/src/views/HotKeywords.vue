<template>
  <div class="ops">
    <div class="op-head">
      <h1>店铺热搜词</h1>
      <el-button :loading="loading" :disabled="saving" @click="load"
        ><RefreshCw :size="16" />刷新</el-button
      >
    </div>
    <div class="op-grid">
      <section class="panel" v-loading="loading">
        <div class="panel-title">
          <h2>在用关键词</h2>
          <small v-if="!error">共 {{ rows.length }} 个</small>
        </div>
        <el-empty v-if="error" :description="error"
          ><el-button @click="load">重试</el-button></el-empty
        >
        <template v-else>
          <el-input
            v-model="query"
            placeholder="查找店铺关键词"
            clearable
            aria-label="查找关键词"
            ><template #prefix><Search :size="16" /></template
          ></el-input>
          <div class="words">
            <div class="word" v-for="item in matches" :key="item.id">
              <Hash :size="16" />{{ item.keyword }}
            </div>
          </div>
          <el-empty
            v-if="!loading && !matches.length"
            :description="
              rows.length ? '未找到匹配的关键词' : '当前店铺暂无热搜词'
            "
          />
        </template>
      </section>
      <section class="panel">
        <div class="intro">
          <h2 class="inline"><Flame :size="21" />添加热搜词</h2>
          <p class="muted">可使用商品名、品类或使用场景，例如「降噪耳机」。</p>
        </div>
        <el-form @submit.prevent="add" label-position="top"
          ><el-form-item label="关键词" required
            ><el-input
              v-model="keyword"
              maxlength="64"
              show-word-limit
              placeholder="输入一个关键词"
              :disabled="saving"
              @input="failure = ''"
          /></el-form-item>
          <p role="alert" v-if="duplicate || failure">
            {{ duplicate ? '店铺中已有该关键词' : failure }}
          </p>
          <el-button
            native-type="submit"
            type="primary"
            class="action"
            :loading="saving"
            :disabled="!keyword.trim() || duplicate || loading || !!error"
            ><Plus :size="17" />添加关键词</el-button
          ></el-form
        >
      </section>
    </div>
  </div>
</template>
<script setup>
import { computed, ref } from 'vue'
import { RefreshCw, Search, Hash, Flame, Plus } from '@lucide/vue'
import { useShopList } from '../useShopList'
const { rows, loading, error, saving, failure, load, save } =
  useShopList('/home/hot-keywords')
const keyword = ref(''),
  query = ref('')
const norm = (s) => s.trim().toLowerCase()
const matches = computed(() =>
  rows.value.filter((r) => norm(r.keyword).includes(norm(query.value))),
)
const duplicate = computed(() =>
  rows.value.some((r) => norm(r.keyword) === norm(keyword.value)),
)
async function add() {
  if (!keyword.value.trim() || duplicate.value || error.value) return
  if (
    await save(
      '/merchant/hot-keywords',
      null,
      { keyword: keyword.value.trim() },
      '关键词已添加',
    )
  ) {
    keyword.value = ''
    query.value = ''
  }
}
</script>
<style scoped>
.words {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-top: 18px;
}
.word {
  display: flex;
  align-items: center;
  gap: 6px;
  color: var(--hc-strong);
  border-radius: 9px;
  background: var(--hc-soft);
  padding: 10px 14px;
  overflow-wrap: anywhere;
  min-width: 0;
}
.intro h2 {
  margin-bottom: 8px;
  color: var(--hc-strong);
}
</style>
