<template>
  <el-card>
    <h2>HonorCloudMall 管理后台</h2>
    <p>微服务：身份 / 商品 / 库存 / 交易 / 营销 / 售后 + 网关</p>
    <el-descriptions :column="1" border style="margin-top: 16px">
      <el-descriptions-item label="网关">http://localhost:8080</el-descriptions-item>
      <el-descriptions-item label="Nacos">http://localhost:8848/nacos</el-descriptions-item>
      <el-descriptions-item label="RabbitMQ">http://localhost:15672 (guest/guest)</el-descriptions-item>
    </el-descriptions>
  </el-card>
</template>