<template>
  <section>
    <h1 class="page-title">全员通知</h1>
    <div class="columns">
      <el-card>
        <template #header
          ><strong><PenLine :size="18" />编辑通知</strong></template
        >
        <el-form
          label-position="top"
          :disabled="sending"
          @submit.prevent="send"
        >
          <el-form-item label="通知标题" required
            ><el-input v-model="title" placeholder="输入通知标题" clearable
          /></el-form-item>
          <el-form-item label="通知内容" required
            ><el-input
              v-model="content"
              placeholder="输入通知正文"
              type="textarea"
              :rows="9"
          /></el-form-item>
          <div class="actions">
            <span>正文 {{ content.trim().length }} 字</span
            ><el-button
              type="primary"
              :icon="Send"
              native-type="submit"
              :loading="sending"
              :disabled="!title.trim() || !content.trim()"
              >发送通知</el-button
            >
          </div>
        </el-form>
      </el-card>
      <aside>
        <strong><Bell :size="18" />通知预览</strong>
        <article>
          <div class="meta"><Megaphone :size="17" />平台公告</div>
          <h3>{{ title.trim() || '通知标题' }}</h3>
          <p>{{ content.trim() || '输入正文后可在这里预览。' }}</p>
        </article>
        <div class="meta"><Users :size="17" />接收范围为全体用户</div>
        <el-alert
          v-if="result != null"
          type="success"
          :closable="false"
          :title="'上次已推送给 ' + result + ' 位用户'"
        />
      </aside>
    </div>
  </section>
</template>
<script setup>
import {
  ElAlert,
  ElButton,
  ElCard,
  ElForm,
  ElFormItem,
  ElInput,
  ElMessage,
  ElMessageBox,
} from 'element-plus'
import { ref } from 'vue'
import { PenLine, Send, Bell, Megaphone, Users } from '@lucide/vue'
import http from '../api'
const title = ref(''),
  content = ref(''),
  sending = ref(false),
  result = ref(null)
async function send() {
  const data = { title: title.value.trim(), content: content.value.trim() }
  if (sending.value || !data.title || !data.content) return
  sending.value = true
  try {
    await ElMessageBox.confirm(
      '将向全体用户发送「' + data.title + '」，请确认已核对正文。',
      '确认全员通知',
      {
        type: 'warning',
        confirmButtonText: '确认发送',
        cancelButtonText: '返回编辑',
        closeOnClickModal: false,
      },
    )
    result.value = await http.post('/users/admin/notifications/broadcast', data)
    ElMessage.success('已推送给 ' + result.value + ' 位用户')
    title.value = ''
    content.value = ''
  } catch (e) {
    if (e !== 'cancel' && e !== 'close')
      ElMessage.error(e.message || '发送失败，请核实发送结果')
  } finally {
    sending.value = false
  }
}
</script>
<style scoped>
h1 {
  margin-bottom: 18px;
}
.columns {
  display: grid;
  grid-template-columns: minmax(0, 3fr) minmax(0, 2fr);
  gap: 20px;
}
strong,
.meta,
.actions {
  display: flex;
  align-items: center;
  gap: 9px;
}
strong svg,
.meta svg {
  color: var(--hc-primary);
}
.actions,
.meta {
  font-size: 13px;
  color: var(--hc-muted);
}
.actions {
  justify-content: space-between;
}
.columns aside {
  background: var(--hc-soft);
  padding: 22px;
  border: 1px solid var(--hc-line);
  border-radius: var(--hc-radius);
}
article {
  background: var(--hc-surface);
  border-radius: 12px;
  padding: 20px;
  margin: 22px 0;
  box-shadow: var(--hc-shadow);
  overflow-wrap: anywhere;
}
p {
  margin: 0;
  white-space: pre-wrap;
  line-height: 1.8;
  font-size: 14px;
}
.el-alert {
  margin-top: 18px;
}
@media (max-width: 980px) {
  .columns {
    grid-template-columns: minmax(0, 1fr);
  }
}
</style>
