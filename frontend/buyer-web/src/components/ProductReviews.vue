<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, PenLine } from '@lucide/vue'
import http from '../api'
const props = defineProps({ productId: [String, Number] })
const router = useRouter()
const list = ref([])
const rating = ref(5),
  content = ref(''),
  files = ref([])
const visible = ref(false),
  submitting = ref(false),
  loading = ref(true),
  failed = ref(false)
const average = computed(() =>
  list.value.length
    ? (
        list.value.reduce((sum, r) => sum + Number(r.rating), 0) /
        list.value.length
      ).toFixed(1)
    : null,
)
const path = '/products/' + props.productId + '/reviews'
function pictures(r) {
  return (r.imageUrls || '')
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)
}
async function load() {
  loading.value = true
  failed.value = false
  try {
    list.value = (await http.get(path)) || []
  } catch {
    failed.value = true
  } finally {
    loading.value = false
  }
}
const route = useRoute()
onMounted(() => {
  load()
  if (route.query.review === '1') write()
})
function write() {
  if (!localStorage.getItem('token')) return router.push('/login')
  visible.value = true
}
async function upload({ file }) {
  const body = new FormData()
  body.append('file', file)
  const path = await http.post('/products/upload', body, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
  return new URL(path, window.location.origin).href
}
async function submit() {
  if (submitting.value) return
  if (!rating.value || !content.value.trim())
    return ElMessage.warning('请选择评分并填写评价')
  if (files.value.some((f) => f.status !== 'success'))
    return ElMessage.warning('请等待图片上传完成')
  submitting.value = true
  try {
    await http.post(path, {
      rating: rating.value,
      content: content.value.trim(),
      imageUrls: files.value.map((f) => f.response).join(','),
    })
    visible.value = false
    content.value = ''
    files.value = []
    rating.value = 5
    ElMessage.success('评价已提交')
    await load()
  } catch (e) {
    ElMessage.error(e.message || '评价提交失败')
  } finally {
    submitting.value = false
  }
}
</script>
<template>
  <section class="reviews" v-loading="loading">
    <header>
      <h2>
        商品评价 <small v-if="!failed">（{{ list.length }}）</small>
      </h2>
      <template v-if="average"
        ><b>{{ average }}</b
        ><el-rate :model-value="Number(average)" disabled allow-half
      /></template>
      <el-button round plain type="primary" @click="write"
        ><PenLine :size="15" />　写评价</el-button
      >
    </header>
    <el-button v-if="failed" @click="load">评价加载失败，点击重试</el-button>
    <p v-else-if="!loading && !list.length" class="empty">
      暂无评价，购买后可分享使用感受
    </p>
    <article v-for="r in list" :key="r.id">
      <header>
        <strong>{{ r.username }}</strong><el-rate
          :model-value="r.rating"
          disabled
          size="small"
        /><time>{{ r.createdAt?.replace('T', ' ').slice(0, 16) }}</time>
      </header>
      <p>{{ r.content }}</p>
      <el-image
        v-for="(url, i) in pictures(r)"
        :key="i"
        :src="url"
        fit="cover"
        :preview-src-list="pictures(r)"
        :initial-index="i"
        preview-teleported
      />
      <p v-if="r.merchantReply" class="reply">
        商家回复　{{ r.merchantReply }}
      </p>
    </article>
    <el-dialog
      v-model="visible"
      title="发表商品评价"
      width="510px"
      align-center
    >
      <p>购买后可以评价，最多上传 6 张图片。</p>
      <el-rate v-model="rating" show-text />
      <el-input
        v-model="content"
        type="textarea"
        :rows="4"
        placeholder="分享你的使用感受"
      />
      <el-upload
        v-model:file-list="files"
        list-type="picture-card"
        :http-request="upload"
        accept="image/*"
        :limit="6"
        :on-error="() => ElMessage.error('图片上传失败')"
        ><Plus
      /></el-upload>
      <template #footer
        ><el-button @click="visible = false">取消</el-button
        ><el-button type="primary" :loading="submitting" @click="submit"
          >提交评价</el-button
        ></template
      >
    </el-dialog>
  </section>
</template>
<style scoped>
.reviews {
  padding: 22px 26px;
  background: white;
  border-radius: 12px;
}
header {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
h2 {
  font-size: 18px;
  margin: 0;
}
b {
  font-size: 22px;
  color: var(--orange);
}
time,
.empty,
small {
  color: var(--hc-muted);
  font-size: 13px;
  font-weight: 400;
}
header .el-button,
time {
  margin-left: auto;
}
article {
  border-top: 1px solid #f2eae2;
  margin-top: 16px;
  padding: 16px 0 0;
  font-size: 14px;
  overflow-wrap: anywhere;
}
article p {
  line-height: 1.8;
  margin: 8px 0;
  white-space: pre-wrap;
}
.reply {
  background: var(--hc-bg);
  padding: 10px 16px;
  border-radius: 8px;
}
.el-image {
  width: 78px;
  height: 78px;
  margin: 6px;
  border-radius: 8px;
}
.el-textarea {
  margin: 12px 0;
}
:deep(.el-upload--picture-card),
:deep(.el-upload-list__item) {
  width: 64px;
  height: 64px;
}
</style>
