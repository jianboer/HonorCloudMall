<template>
  <el-dialog v-model="visible" title="申请售后" width="480px" destroy-on-close @closed="onClosed">
    <el-form label-position="top">
      <el-form-item label="请选择售后原因（可多选）" required>
        <el-checkbox-group v-model="selectedReasons" class="reason-group">
          <el-checkbox v-for="r in reasonOptions" :key="r" :label="r">{{ r }}</el-checkbox>
        </el-checkbox-group>
        <el-input
          v-if="selectedReasons.includes('其他')"
          v-model="otherText"
          type="textarea"
          :rows="2"
          maxlength="200"
          show-word-limit
          placeholder="选择「其他」时可补充说明"
          style="margin-top: 8px"
        />
      </el-form-item>
      <el-form-item label="退款类型">
        <el-radio-group v-model="refundType">
          <el-radio value="FULL">全额退款</el-radio>
          <el-radio value="PARTIAL">部分退款</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="refundType === 'PARTIAL'" label="退款金额">
        <el-input-number v-model="refundAmount" :min="0.01" :precision="2" :step="1" style="width: 100%" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="submit">提交申请</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import http, { newIdempotentKey } from '../api'

const visible = ref(false)
const submitting = ref(false)
const orderNo = ref('')
const reasonOptions = ref(['其他'])
const selectedReasons = ref([])
const otherText = ref('')
const refundType = ref('FULL')
const refundAmount = ref(null)

let pendingResolve = null
let pendingReject = null
let submittedOk = false

async function loadReasons() {
  try {
    const list = await http.get('/aftersale/return-reasons')
    reasonOptions.value = Array.isArray(list) && list.length ? list : ['其他']
  } catch {
    reasonOptions.value = ['其他']
  }
}

function buildReason() {
  let parts = [...selectedReasons.value]
  if (parts.includes('其他') && otherText.value.trim()) {
    parts = parts.filter((p) => p !== '其他')
    parts.push(`其他：${otherText.value.trim()}`)
  }
  return parts.join('、')
}

function reset() {
  selectedReasons.value = []
  otherText.value = ''
  refundType.value = 'FULL'
  refundAmount.value = null
  orderNo.value = ''
  pendingResolve = null
  pendingReject = null
  submittedOk = false
}

function onClosed() {
  if (!submittedOk) {
    pendingReject?.('cancel')
  }
  reset()
}

async function submit() {
  if (!selectedReasons.value.length) {
    ElMessage.warning('请至少勾选一项售后原因')
    return
  }
  if (refundType.value === 'PARTIAL' && (!refundAmount.value || refundAmount.value <= 0)) {
    ElMessage.warning('请填写部分退款金额')
    return
  }
  submitting.value = true
  try {
    const payload = {
      orderNo: orderNo.value,
      reason: buildReason(),
      refundType: refundType.value
    }
    if (refundType.value === 'PARTIAL') {
      payload.refundAmount = refundAmount.value
    }
    await http.post('/aftersale/requests', payload, {
      headers: { 'X-Idempotent-Key': newIdempotentKey() }
    })
    submittedOk = true
    visible.value = false
    pendingResolve?.()
  } catch (e) {
    ElMessage.error(e.message || '提交失败')
  } finally {
    submitting.value = false
  }
}

/** @returns {Promise<void>} */
function open(no) {
  orderNo.value = no
  visible.value = true
  loadReasons()
  return new Promise((resolve, reject) => {
    pendingResolve = resolve
    pendingReject = reject
  })
}

defineExpose({ open })
</script>

<style scoped>
.reason-group {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
}

.reason-group :deep(.el-checkbox) {
  margin-right: 0;
  height: auto;
}
</style>