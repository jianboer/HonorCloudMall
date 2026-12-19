import { onMounted, ref } from 'vue'
import http from '../api'
export function useAccountList(path) {
  const rows = ref([]),
    loading = ref(true),
    failed = ref(false)
  async function load() {
    loading.value = true
    failed.value = false
    try {
      rows.value =
        (typeof path === 'function' ? await path() : await http.get(path)) || []
    } catch {
      failed.value = true
    } finally {
      loading.value = false
    }
  }
  onMounted(load)
  return { rows, loading, failed, load }
}
