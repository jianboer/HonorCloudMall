<template>
  <div role="status" aria-label="正在加载商品" class="grid-loader">
    <el-skeleton v-for="n in 4" :key="n" animated>
      <template #template>
        <el-skeleton-item variant="image" style="width: 100%; height: 170px" />
        <el-skeleton-item variant="h3" style="width: 76%; margin: 16px 0 8px" />
        <el-skeleton-item variant="text" style="width: 45%" />
      </template>
    </el-skeleton>
  </div>
</template>
<style scoped>
.grid-loader {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  padding: 16px 0 30px;
}
</style>
