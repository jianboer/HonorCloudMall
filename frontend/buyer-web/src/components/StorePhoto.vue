<script setup>
import { computed, ref, watch } from 'vue'
import { ShoppingBag } from '@lucide/vue'
const props = defineProps({ name: String, url: String })
const failed = ref(false)
watch(
  () => props.url,
  () => (failed.value = false),
)
const keys = [
  '键盘',
  '电饭煲',
  '耳机',
  '红富士',
  '保温杯',
  '家用榨汁机',
  '手机',
  '平板',
  '办公椅',
  '四件套',
  '水果刀',
  '原汁机',
  '苹果',
  '鼠标',
  '台灯',
  '毛巾',
]
const tile = computed(() => keys.findIndex((k) => props.name?.includes(k)))
</script>
<template>
  <img
    v-if="url && !url.includes('placehold.co') && !failed"
    class="store-photo"
    loading="lazy"
    :src="url"
    :alt="name"
    @error="failed = true"
  />
  <span
    v-else-if="tile >= 0"
    class="store-photo sprite"
    role="img"
    :aria-label="name"
    :style="{
      backgroundPosition:
        ((tile % 4) * 100) / 3 + '% ' + (Math.floor(tile / 4) * 100) / 3 + '%',
    }"
  />
  <ShoppingBag v-else class="store-photo" />
</template>
<style scoped>
.store-photo {
  display: block;
  aspect-ratio: 1;
  width: 100%;
  object-fit: contain;
  margin: auto;
  color: #ffc59f;
}
.sprite {
  background: url('/store/goods.png') no-repeat;
  background-size: 400% 400%;
}
</style>
