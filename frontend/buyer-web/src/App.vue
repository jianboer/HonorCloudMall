<template>
  <el-container class="layout">
    <el-header height="56px" class="header">
      <div class="brand" @click="$router.push('/')">HonorCloudMall</div>
      <el-menu mode="horizontal" :ellipsis="false" router background-color="transparent">
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/categories">分类</el-menu-item>
        <el-menu-item index="/shops">店铺</el-menu-item>
        <el-menu-item index="/cart">购物车</el-menu-item>
        <el-menu-item index="/orders">我的订单</el-menu-item>
        <el-menu-item index="/seckill">秒杀</el-menu-item>
        <el-menu-item index="/coupons">领券中心</el-menu-item>
        <el-menu-item index="/member">会员</el-menu-item>
        <el-menu-item index="/invoices">发票</el-menu-item>
        <el-menu-item index="/wallet">钱包</el-menu-item>
        <el-menu-item index="/favorites">收藏</el-menu-item>
        <el-menu-item index="/footprints">足迹</el-menu-item>
        <el-menu-item index="/aftersales">售后</el-menu-item>
        <el-menu-item index="/profile">个人中心</el-menu-item>
        <el-menu-item index="/notifications">消息</el-menu-item>
        <el-menu-item index="/addresses">地址</el-menu-item>
        <el-menu-item index="/login">{{ token ? '已登录' : '登录' }}</el-menu-item>
      </el-menu>
    </el-header>
    <el-main><router-view /></el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
const token = computed(() => localStorage.getItem('token'))
</script>

<style scoped>
.layout { min-height: 100vh; background: #f5f7fb; }
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
}
.brand { font-weight: 700; font-size: 18px; cursor: pointer; color: #303133; }
</style>