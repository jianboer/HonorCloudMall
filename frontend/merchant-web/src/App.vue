<template>
  <el-container class="layout" v-if="showShell">
    <el-aside width="200px" class="aside">
      <div class="logo">商家中心</div>
      <el-menu router>
        <el-menu-item index="/">我的店铺</el-menu-item>
        <el-menu-item index="/products">本店商品</el-menu-item>
        <el-menu-item index="/orders">本店订单</el-menu-item>
        <el-menu-item index="/banners">店铺轮播</el-menu-item>
        <el-menu-item index="/hot">店铺热搜</el-menu-item>
        <el-menu-item index="/reviews">评价回复</el-menu-item>
      </el-menu>
    </el-aside>
    <el-main><router-view /></el-main>
  </el-container>
  <router-view v-else />
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
const route = useRoute()
const showShell = computed(() => route.path !== '/login')
</script>

<style scoped>
.layout { min-height: 100vh; }
.aside { background: #152535; color: #fff; min-height: 100vh; }
.logo { padding: 16px; font-weight: 700; color: #fff; }
.aside :deep(.el-menu) { border-right: none; background: transparent; }
</style>