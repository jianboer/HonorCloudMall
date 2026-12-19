<script setup>
import { ref, computed, watch } from 'vue'
import { dateText } from '../utils/orders'
const props = defineProps({ rows: Array })
const page = ref(1),
  filter = ref('全部')
const visible = computed(() =>
  props.rows.filter(
    (r) =>
      filter.value === '全部' ||
      (filter.value === '收入' ? r.delta > 0 : r.delta < 0),
  ),
)
watch([filter, () => props.rows], () => (page.value = 1))
</script>
<template>
  <section class="reward-panel">
    <header class="reward-row">
      <h2>积分流水</h2>
      <el-segmented v-model="filter" :options="['全部', '收入', '支出']" />
    </header>
    <el-table
      :data="visible.slice((page - 1) * 8, page * 8)"
      empty-text="暂无相关积分记录"
    >
      <el-table-column label="时间" width="186"
        ><template #default="{ row }">{{
          dateText(row.createdAt)
        }}</template></el-table-column
      >
      <el-table-column prop="reason" label="变动原因" />
      <el-table-column label="关联单号"
        ><template #default="{ row }">{{
          row.refNo || '—'
        }}</template></el-table-column
      >
      <el-table-column label="积分变动" align="right" width="110"
        ><template #default="{ row }"
          ><b :class="row.delta > 0 ? 'earned' : 'cost'"
            >{{ row.delta > 0 ? '+' : '' }}{{ row.delta }}</b
          ></template
        ></el-table-column
      >
    </el-table>
    <el-pagination
      v-if="visible.length > 8"
      v-model:current-page="page"
      layout="prev,pager,next"
      :page-size="8"
      :total="visible.length"
    />
  </section>
</template>
