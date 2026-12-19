<template>
  <div class="cover">
    <img
      v-if="real"
      :src="product.coverUrl"
      loading="lazy"
      :alt="product.name"
      @error="failed = true"
    />
    <template v-else-if="tile >= 0"
      ><div
        class="sprite"
        :style="{
          backgroundPosition:
            ((tile % 4) * 100) / 3 +
            '% ' +
            (Math.floor(tile / 4) * 100) / 3 +
            '%',
        }"
      />
      <small>示意图</small></template
    >
    <template v-else><ImageOff :size="20" /><small>暂无图</small></template>
  </div>
</template>
<script setup>
import { ref, computed, watch } from 'vue'
import { ImageOff } from '@lucide/vue'
const props = defineProps({ product: { type: Object, required: true } })
const failed = ref(false)
watch(
  () => props.product.coverUrl,
  () => (failed.value = false),
)
const real = computed(
  () =>
    props.product.coverUrl &&
    !props.product.coverUrl.includes('placehold.co') &&
    !failed.value,
)
const names = [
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
const tile = computed(() =>
  names.findIndex((n) => props.product.name?.includes(n)),
)
</script>
<style scoped>
.cover {
  position: relative;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  width: 58px;
  aspect-ratio: 1;
  background: var(--hc-bg);
  color: var(--hc-muted);
  border-radius: 10px;
  overflow: hidden;
}
img,
.sprite {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: contain;
}
.sprite {
  background: url('../assets/goods.png') no-repeat;
  background-size: 400% 400%;
}
small {
  position: absolute;
  right: 0;
  bottom: 0;
  font-size: 10px;
  line-height: 16px;
  border-radius: 5px 0 0;
  background: #30251dd9;
  color: white;
  padding: 0 4px;
}
</style>
