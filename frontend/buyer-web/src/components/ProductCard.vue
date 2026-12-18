<template>
  <el-card shadow="hover" class="hc-product-card" @click="$emit('click')">
    <div class="hc-product-card__cover">
      <StorePhoto v-if="$route.path==='/'" :name="name" :url="coverUrl" />
      <img v-else :src="coverUrl" alt="" loading="lazy" />
    </div>
    <h3 class="hc-product-card__name">{{ name }}</h3>
    <p v-if="subtitle" class="hc-product-card__sub">{{ subtitle }}</p>
    <p class="hc-product-card__price">
      <span class="currency">¥</span>{{ price }}
      <span v-if="sales != null" class="sales">销量 {{ sales }}</span>
    </p>
  </el-card>
</template>

<script setup>
import StorePhoto from './StorePhoto.vue'
defineProps({
  coverUrl: { type: String, default: '' },
  name: { type: String, required: true },
  subtitle: { type: String, default: '' },
  price: { type: [String, Number], required: true },
  sales: { type: [String, Number], default: null }
})
defineEmits(['click'])
</script>