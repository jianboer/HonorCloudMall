<template>
  <section>
    <header class="account-heading">
      <h1>商品提醒</h1>
      <router-link to="/notifications">查看消息 →</router-link>
    </header>
    <div class="account-tabs">
      <button
        v-for="(name, key) in {
          '': '全部',
          PRICE_DROP: '降价提醒',
          ARRIVAL: '到货提醒',
        }"
        :key="key"
        :aria-pressed="tab === key"
        @click="tab = key"
      >
        {{ name }}
      </button>
    </div>
    <el-skeleton v-if="loading" animated />
    <div v-else-if="filtered.length" class="account-box">
      <article
        v-for="r in filtered"
        :key="r.productId + r.alertType"
        class="reminder"
      >
        <router-link :to="'/products/' + r.productId"
          ><StorePhoto :name="r.productName || ''" /><b>{{
            r.productName || '查看商品'
          }}</b></router-link
        >
        <span>{{
          r.alertType === 'ARRIVAL'
            ? '到货提醒'
            : '降至 ' + money(r.targetPrice)
        }}</span>
        <el-tag round :type="r.notified ? 'info' : 'warning'">{{
          r.notified ? '已通知' : '待触发'
        }}</el-tag>
        <div>
          <el-button
            v-if="r.alertType === 'PRICE_DROP'"
            link
            type="primary"
            @click="dialog.open(r)"
            >修改目标价</el-button
          >
          <el-button link @click="unsub(r)">取消提醒</el-button>
        </div>
      </article>
    </div>
    <el-empty
      v-else
      class="account-box"
      :description="
        failed ? '提醒加载失败' : '暂无这类提醒，可在商品详情页订阅'
      "
      ><el-button @click="failed ? load() : $router.push('/categories')">{{
        failed ? '重试' : '去选购'
      }}</el-button></el-empty
    >
    <PriceReminder ref="dialog" @saved="load" />
  </section>
</template>
<script setup>
import { computed, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import StorePhoto from '../components/StorePhoto.vue'
import PriceReminder from '../components/PriceReminder.vue'
import { useAccountList } from '../utils/accountList'
import { money } from '../utils/cartLines'
import http from '../api'
const { rows, loading, failed, load } = useAccountList('/products/alerts/mine')
const tab = ref(''),
  dialog = ref(null)
const filtered = computed(() =>
  rows.value.filter((r) => !tab.value || r.alertType === tab.value),
)
async function unsub(row) {
  try {
    await ElMessageBox.confirm('确定取消该提醒？', '提示', { type: 'warning' })
    await http.delete(`/products/alerts/${row.productId}/${row.alertType}`)
    ElMessage.success('已取消')
    await load()
  } catch (e) {
    if (e !== 'cancel' && e !== 'close') ElMessage.error(e.message || String(e))
  }
}
</script>
