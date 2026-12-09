<template>
  <el-container class="layout" v-if="showShell">
    <el-aside width="200px" class="aside">
      <div class="logo">Honor Admin</div>
      <el-menu router>
        <el-menu-item index="/">概览</el-menu-item>
        <el-menu-item index="/products">商品管理</el-menu-item>
        <el-menu-item index="/catalog">平台目录</el-menu-item>
        <el-menu-item index="/audit">商品审核</el-menu-item>
        <el-menu-item index="/rbac">权限管理</el-menu-item>
        <el-menu-item index="/inventory">库存管理</el-menu-item>
        <el-menu-item index="/orders">订单发货</el-menu-item>
        <el-menu-item index="/invoices">发票</el-menu-item>
        <el-menu-item index="/users">用户管理</el-menu-item>
        <el-menu-item index="/promotions">营销</el-menu-item>
        <el-menu-item index="/aftersale">售后</el-menu-item>
        <el-menu-item index="/outbox">Outbox</el-menu-item>
        <el-menu-item index="/broadcast">全员通知</el-menu-item>
        <el-menu-item index="/audit">操作审计</el-menu-item>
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
.aside { background: #1f2d3d; color: #fff; min-height: 100vh; }
.logo { padding: 16px; font-weight: 700; color: #fff; }
.aside :deep(.el-menu) { border-right: none; background: transparent; }
</style>