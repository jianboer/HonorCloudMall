import { ref, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import http, { merchantShopParams } from './api'
import './styles/operations.css'

export function useShopList(path) {
  const rows = ref([]),
    loading = ref(false),
    error = ref(''),
    saving = ref(false),
    failure = ref('')
  const controller = new AbortController()
  const params = merchantShopParams()
  async function load() {
    if (loading.value || controller.signal.aborted) return
    loading.value = true
    error.value = ''
    try {
      const result = await http.get(path, { params, signal: controller.signal })
      rows.value = result || []
    } catch (e) {
      error.value = e.message || '加载失败，请重试'
    } finally {
      loading.value = false
    }
  }
  async function save(url, data, extra, success) {
    if (saving.value || loading.value) return false
    failure.value = ''
    if (merchantShopParams().shopId !== params.shopId) {
      failure.value = '当前店铺已更改，请刷新后重试'
      return false
    }
    saving.value = true
    try {
      await http.post(url, data, { params: { ...params, ...extra } })
      if (controller.signal.aborted) return false
      ElMessage.success(success)
      await load()
      return true
    } catch (e) {
      failure.value = e.message || '提交失败，请重试'
      return false
    } finally {
      saving.value = false
    }
  }
  onMounted(load)
  onBeforeUnmount(() => controller.abort())
  return { rows, loading, error, saving, failure, load, save }
}
export function safeUrl(value) {
  if (!value || /[\\\s]/.test(value)) return false
  if (/^\/(?!\/)/.test(value)) return true
  try {
    return /^https?:\/\//i.test(value) && !!new URL(value).host
  } catch {
    return false
  }
}
