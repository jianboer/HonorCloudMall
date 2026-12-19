<template>
  <section class="missing">
    <strong>404</strong>
    <h1>找不到这个页面</h1>
    <p>请检查链接，或返回商城继续选购。</p>
    <RouterLink to="/">返回首页</RouterLink
    ><RouterLink to="/service">帮助中心</RouterLink>
  </section>
</template>
<style scoped>
.missing {
  text-align: center;
  background: white;
  padding: 80px 16px;
  border-radius: 14px;
}
.missing strong {
  font-size: 68px;
  color: var(--orange);
}
.missing a {
  display: inline-block;
  margin: 18px;
  color: var(--hc-primary-dark);
}
</style>
