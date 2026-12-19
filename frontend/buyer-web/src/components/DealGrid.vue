<template>
  <div class="deal-grid">
    <article v-for="p in items" :key="p.itemId ?? p.id" class="deal">
      <router-link
        v-if="p.productId"
        :to="'/products/' + p.productId"
        class="deal-cover"
        ><StorePhoto :name="p.productName" :url="p.coverUrl"
      /></router-link>
      <div v-else class="deal-cover"><StorePhoto :name="p.productName" /></div>
      <div class="deal-info">
        <div class="deal-time">
          <Timer :size="16" />{{ remaining(p.endTime) }}
        </div>
        <h2>{{ p.productName }}</h2>
        <p>
          {{ p.promotionTitle || p.title }} ·
          {{ p.skuName || '规格 ' + p.skuId }}
        </p>
        <div class="deal-price">
          <strong>{{
            money(p.seckillPrice ?? p.flashPrice ?? p.groupPrice)
          }}</strong
          ><del v-if="p.originalPrice">{{ money(p.originalPrice) }}</del>
        </div>
        <p v-if="p.requiredMembers">
          {{ p.requiredMembers }} 人成团 · 开团后
          {{ p.hoursToExpire || 24 }} 小时内有效
        </p>
        <p v-else-if="p.left != null">剩余 {{ p.left }} 件</p>
        <div class="reward-row">
          <el-button
            type="primary"
            round
            :disabled="busy || ended(p.endTime) || p.left === 0"
            @click="$emit('action', p)"
            >{{
              ended(p.endTime) ? '已结束' : p.left === 0 ? '已售罄' : label
            }}</el-button
          >
          <router-link v-if="p.productId" :to="'/products/' + p.productId"
            >商品详情 →</router-link
          >
        </div>
      </div>
    </article>
  </div>
</template>
<script setup>
import { ref, onUnmounted } from 'vue'
import { Timer } from '@lucide/vue'
import StorePhoto from './StorePhoto.vue'
import { money } from '../utils/cartLines'
defineProps({ items: Array, label: String, busy: Boolean })
defineEmits(['action'])
const now = ref(Date.now())
const timer = setInterval(() => (now.value = Date.now()), 1000)
onUnmounted(() => clearInterval(timer))
function ended(end) {
  return end && Date.parse(end) <= now.value
}
function remaining(end) {
  const diff = Math.ceil((Date.parse(end) - now.value) / 1000)
  if (!Number.isFinite(diff)) return '活动进行中'
  if (diff <= 0) return '活动已结束'
  const days = Math.floor(diff / 86400)
  return (
    '距结束 ' +
    (days ? days + ' 天 ' : '') +
    [Math.floor(diff / 3600) % 24, Math.floor(diff / 60) % 60, diff % 60]
      .map((n) => String(n).padStart(2, '0'))
      .join(':')
  )
}
</script>
