<template>
  <div class="ops">
    <div class="op-head">
      <h1>店铺轮播</h1>
      <el-button @click="load" :loading="loading" :disabled="saving"
        ><RefreshCw :size="16" />刷新</el-button
      >
    </div>
    <div class="op-grid">
      <section class="panel">
        <div class="panel-title">
          <h2>轮播预览</h2>
          <small>{{ draft ? '新增草稿' : '当前店铺' }}</small>
        </div>
        <div class="stage">
          <img
            v-if="current && safeUrl(current.imageUrl) && !broken"
            :key="current.imageUrl"
            :src="current.imageUrl"
            referrerpolicy="no-referrer"
            alt="轮播预览"
            @load="loaded = current.imageUrl"
            @error="broken = true"
          />
          <div v-else>
            <Images :size="36" />
            <p>
              {{
                broken
                  ? '图片暂时无法显示'
                  : draft
                    ? '填写图片地址后预览'
                    : '暂无轮播图片'
              }}
            </p>
          </div>
        </div>
        <div v-if="current" class="description">
          <b>{{ current.title || '未填写标题' }}</b>
          <p class="muted">{{ current.linkUrl || '未设置跳转链接' }}</p>
        </div>
        <div v-loading="loading" class="list">
          <div class="panel-title">
            <h2>展示列表</h2>
            <small>按排序值从小到大展示</small>
          </div>
          <el-empty v-if="error" :description="error"
            ><el-button @click="load">重试</el-button></el-empty
          >
          <el-empty
            v-else-if="!loading && !rows.length"
            description="店铺暂无轮播"
          />
          <button
            v-else
            v-for="(item, index) in rows"
            :key="item.id"
            :aria-pressed="!draft && active === index"
            @click="show(index)"
          >
            <span>排序 {{ item.sortOrder }}</span
            ><b>{{ item.title }}</b
            ><ChevronRight :size="18" />
          </button>
        </div>
      </section>
      <section class="panel">
        <div class="panel-title">
          <h2>新增轮播</h2>
          <el-button link type="primary" @click="draft = true"
            ><Eye :size="16" />预览草稿</el-button
          >
        </div>
        <el-form
          :disabled="saving"
          label-position="top"
          @submit.prevent="add"
          @input="edit"
        >
          <el-form-item label="轮播标题" required
            ><el-input
              v-model="form.title"
              maxlength="64"
              show-word-limit
              placeholder="例如 秋季上新"
          /></el-form-item>
          <el-form-item label="图片地址" required
            ><el-input
              v-model.trim="form.imageUrl"
              maxlength="512"
              placeholder="https://… 或站内图片路径"
          /></el-form-item>
          <el-form-item label="跳转链接"
            ><el-input
              v-model.trim="form.linkUrl"
              maxlength="512"
              placeholder="站内路径或完整网址"
          /></el-form-item>
          <el-form-item label="排序值"
            ><el-input-number
              v-model="form.sortOrder"
              :min="0"
              :max="2147483647"
              :precision="0"
              controls-position="right"
          /></el-form-item>
          <p v-if="failure" role="alert">{{ failure }}</p>
          <el-button
            type="primary"
            native-type="submit"
            class="action"
            :disabled="loading"
            :loading="saving"
            ><Plus :size="17" />添加轮播</el-button
          >
        </el-form>
      </section>
    </div>
  </div>
</template>
<script setup>
import { ref, computed, watch } from 'vue'
import { RefreshCw, Images, Plus, Eye, ChevronRight } from '@lucide/vue'
import { useShopList, safeUrl } from '../useShopList'
const { rows, loading, error, saving, failure, load, save } =
  useShopList('/merchant/banners')
const blank = () => ({ title: '', imageUrl: '', linkUrl: '/', sortOrder: 0 })
const form = ref(blank()),
  active = ref(0),
  draft = ref(false),
  broken = ref(false),
  loaded = ref('')
const current = computed(() =>
  draft.value ? form.value : rows.value[active.value],
)
watch(
  () => current.value?.imageUrl,
  () => {
    broken.value = false
    loaded.value = ''
  },
)
watch(rows, () => (active.value = 0))
function show(index) {
  active.value = index
  draft.value = false
}
function edit() {
  draft.value = true
  failure.value = ''
}
async function add() {
  const data = { ...form.value, title: form.value.title.trim() }
  if (!data.title) {
    failure.value = '请填写轮播标题'
    return
  }
  if (!safeUrl(data.imageUrl) || (data.linkUrl && !safeUrl(data.linkUrl))) {
    failure.value = '请使用以 / 开头的站内路径或有效的 HTTP、HTTPS 地址'
    return
  }
  if (!draft.value && current.value?.imageUrl !== data.imageUrl) {
    draft.value = true
    failure.value = '请核对草稿预览后再次提交'
    return
  }
  if (broken.value) {
    failure.value = '图片加载失败，请检查地址'
    return
  }
  if (loaded.value !== data.imageUrl) {
    failure.value = '图片加载中，请稍后重试'
    return
  }
  if (await save('/merchant/banners', data, {}, '轮播已添加')) {
    form.value = blank()
    show(0)
  }
}
</script>
<style scoped>
.stage {
  aspect-ratio: 800/220;
  display: grid;
  place-items: center;
  border-radius: 12px;
  overflow: hidden;
  background: linear-gradient(120deg, var(--hc-soft), var(--hc-bg));
  text-align: center;
  color: var(--hc-strong);
}
.stage img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  min-height: 0;
}
.description {
  margin: 14px 0;
  overflow-wrap: anywhere;
}
.list {
  border-top: 1px solid var(--hc-line);
  margin-top: 20px;
  padding-top: 20px;
}
.list button {
  width: 100%;
  background: var(--hc-bg);
  cursor: pointer;
  border: none;
  color: inherit;
  font: inherit;
  display: flex;
  align-items: center;
  gap: 12px;
  text-align: left;
  padding: 14px;
  border-radius: 9px;
  margin-bottom: 8px;
}
.list button[aria-pressed='true'],
.list button:hover {
  background: var(--hc-soft);
  color: var(--hc-strong);
}
.list button span {
  white-space: nowrap;
}
.list b {
  flex: 1;
  overflow-wrap: anywhere;
}
</style>
