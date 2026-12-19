<template>
  <section>
    <header class="account-heading">
      <h1>消息中心</h1>
      <el-button
        :disabled="!unread.length || busy"
        round
        type="primary"
        plain
        @click="mark(unread)"
        ><CheckCheck :size="16" />全部标为已读</el-button
      >
    </header>
    <div class="account-tabs">
      <button :aria-pressed="!onlyUnread" @click="onlyUnread = false">
        全部消息</button
      ><button :aria-pressed="onlyUnread" @click="onlyUnread = true">
        未读（{{ unread.length }}）
      </button>
    </div>
    <el-skeleton v-if="loading" animated />
    <div class="account-box" v-else-if="visible.length">
      <article
        v-for="n in visible.slice((page - 1) * 10, page * 10)"
        :key="n.id"
        class="notice"
        :class="{ unread: !n.readFlag }"
      >
        <component :is="n.readFlag ? MailOpen : Mail" :size="20" />
        <div>
          <b>{{ n.title }}</b>
          <p>{{ n.content }}</p>
          <time>{{ dateText(n.createdAt) }}</time>
        </div>
        <el-button
          v-if="!n.readFlag"
          :disabled="busy"
          link
          type="primary"
          @click="mark([n])"
          >标为已读</el-button
        >
      </article>
      <el-pagination
        v-if="visible.length > 10"
        v-model:current-page="page"
        :total="visible.length"
        :page-size="10"
        layout="prev,pager,next"
      />
    </div>
    <el-empty
      v-else
      class="account-box"
      :description="
        failed ? '消息加载失败' : onlyUnread ? '没有未读消息' : '暂无消息'
      "
      ><el-button v-if="failed" @click="load">重试</el-button></el-empty
    >
  </section>
</template>
<script setup>
import { ref, computed, watch } from 'vue'
import { Mail, MailOpen, CheckCheck } from '@lucide/vue'
import { ElMessage } from 'element-plus'
import { useAccountList } from '../utils/accountList'
import { dateText } from '../utils/orders'
import http from '../api'
const { rows, loading, failed, load } = useAccountList('/users/notifications')
const page = ref(1),
  busy = ref(false),
  onlyUnread = ref(false)
const unread = computed(() => rows.value.filter((n) => !n.readFlag))
const visible = computed(() => (onlyUnread.value ? unread.value : rows.value))
watch(onlyUnread, () => (page.value = 1))
async function mark(items) {
  if (busy.value) return
  busy.value = true
  const batch = [...items]
  let errors = 0
  try {
    for (let i = 0; i < batch.length; i += 5) {
      await Promise.all(
        batch.slice(i, i + 5).map(async (n) => {
          try {
            await http.post('/users/notifications/' + n.id + '/read')
            n.readFlag = 1
          } catch {
            errors++
          }
        }),
      )
    }
    page.value = Math.max(
      1,
      Math.min(page.value, Math.ceil(visible.value.length / 10)),
    )
    window.dispatchEvent(
      new CustomEvent('mall-unread', { detail: unread.value.length }),
    )
    if (errors) ElMessage.warning(errors + ' 条消息未能标记，请重试')
    else ElMessage.success('已标为已读')
  } finally {
    busy.value = false
  }
}
</script>
