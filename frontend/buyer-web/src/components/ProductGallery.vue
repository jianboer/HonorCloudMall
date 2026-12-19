<script setup>
import { ref } from 'vue'
import { ZoomIn, ChevronLeft, ChevronRight } from '@lucide/vue'
import StorePhoto from './StorePhoto.vue'

defineProps({ product: { type: Object, required: true } })
const views = [
  { name: '商品全图', scale: 1, y: '50%' },
  { name: '上部细节', scale: 1.85, y: '12%' },
  { name: '下部细节', scale: 1.85, y: '88%' },
]
const active = ref(0)
const preview = ref(false)
const focus = ref('')
function showPreview() {
  preview.value = true
  focus.value = ''
}
function move(event) {
  const box = event.currentTarget.getBoundingClientRect()
  focus.value = [
    (event.clientX - box.left) / box.width,
    (event.clientY - box.top) / box.height,
  ]
    .map((v) => v * 100 + '%')
    .join(' ')
}
function step(direction) {
  active.value = (active.value + direction + views.length) % views.length
}
function crop(view) {
  return {
    transform: 'scale(' + view.scale + ')',
    transformOrigin: '50% ' + view.y,
  }
}
</script>
<template>
  <section class="gallery" aria-label="商品图片">
    <button
      class="stage"
      aria-label="查看商品大图"
      @mousemove="move"
      @mouseleave="focus = ''"
      @click="showPreview"
    >
      <span
        :style="{
          transform: focus ? 'scale(1.85)' : 'none',
          transformOrigin: focus,
        }"
      >
        <StorePhoto
          :name="product.name"
          :url="product.coverUrl"
          :style="crop(views[active])"
        />
      </span>
      <ZoomIn :size="19" />
    </button>
    <div class="strip">
      <button
        v-for="(view, i) in views"
        :key="view.name"
        :aria-pressed="active === i"
        :aria-label="view.name"
        :title="view.name"
        @click="active = i"
      >
        <StorePhoto
          :name="product.name"
          :url="product.coverUrl"
          :style="crop(view)"
        />
      </button>
      <small
        >{{ views[active].name }}　{{ active + 1 }} / {{ views.length }}</small
      >
    </div>
    <slot />
    <el-dialog
      v-model="preview"
      :title="product.name + ' · ' + views[active].name"
      width="min(760px, 90vw)"
      align-center
      append-to-body
    >
      <div class="viewer">
        <button aria-label="上一张" @click="step(-1)"><ChevronLeft /></button>
        <div>
          <StorePhoto
            :name="product.name"
            :url="product.coverUrl"
            :style="crop(views[active])"
          />
        </div>
        <button aria-label="下一张" @click="step(1)"><ChevronRight /></button>
      </div>
    </el-dialog>
  </section>
</template>
<style scoped>
.gallery {
  min-width: 0;
  align-self: start;
}
button {
  border: 0;
  cursor: pointer;
  background: white;
  color: var(--hc-muted);
  padding: 0;
  display: grid;
  place-items: center;
}
.stage,
.strip button,
.viewer div {
  overflow: hidden;
  border-radius: 10px;
  aspect-ratio: 1;
}
.stage {
  width: 100%;
  cursor: zoom-in;
  position: relative;
  box-shadow: 0 0 0 1px #f6efe9;
}
.stage > span {
  display: block;
  width: 100%;
  transition: transform 0.18s;
}
.stage > svg {
  position: absolute;
  bottom: 12px;
  right: 12px;
  padding: 8px;
  background: #ffffffed;
  border-radius: 50%;
  box-sizing: content-box;
}
.strip,
.viewer {
  display: flex;
  align-items: center;
  gap: 12px;
}
.strip {
  margin: 16px 0;
}
.strip button {
  width: clamp(52px, 4.5vw, 72px);
  border: 1px solid var(--el-border-color);
}
.strip button[aria-pressed='true'],
.strip button:hover {
  border: 2px solid var(--orange);
}
small {
  color: var(--hc-muted);
  font-size: 12px;
  margin-left: auto;
}
.viewer {
  justify-content: space-between;
}
.viewer div {
  width: min(75vh, 80%);
}
.viewer button {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: var(--hc-bg);
}
.viewer button:hover {
  color: var(--orange);
}
</style>
