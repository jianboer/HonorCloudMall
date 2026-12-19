<template>
  <section>
    <header class="account-heading">
      <h1>
        关注的{{ label }} <small>{{ rows.length }} 个</small>
      </h1>
      <router-link :to="shop ? '/shops' : '/categories'"
        >{{ shop ? '发现店铺' : '浏览品牌商品' }} →</router-link
      >
    </header>
    <el-skeleton v-if="loading" animated :rows="5" />
    <div v-else-if="rows.length" class="account-grid">
      <article
        v-for="item in rows"
        :key="item.id"
        class="account-box follow-entry"
      >
        <router-link :to="base + '/' + item.id"
          ><img
            :src="
              item.logoUrl && !item.logoUrl.includes('placehold.co')
                ? item.logoUrl
                : '/store/cloud.svg'
            "
            @error.once="$event.target.src = '/store/cloud.svg'"
            alt=""
          />
          <div>
            <h2>{{ item.name }}</h2>
            <p v-if="item.intro">{{ item.intro }}</p>
          </div></router-link
        >
        <footer>
          <el-popconfirm
            title="确定取消关注？"
            confirm-button-text="取消关注"
            cancel-button-text="保留"
            @confirm="remove(item.id)"
          >
            <template #reference
              ><el-button link>取消关注</el-button></template
            ></el-popconfirm
          >
          <el-button
            round
            plain
            type="primary"
            @click="$router.push(base + '/' + item.id)"
            >{{ shop ? '进店逛逛' : '进入品牌专区' }}</el-button
          >
        </footer>
      </article>
    </div>
    <el-empty
      v-else
      class="account-box"
      :description="failed ? '加载失败' : '还没有关注' + label"
      ><el-button
        @click="failed ? load() : $router.push(shop ? '/shops' : '/categories')"
        >{{ failed ? '重试' : '去逛逛' }}</el-button
      ></el-empty
    >
  </section>
</template>
<script setup>
import { ElMessage } from 'element-plus'
import { useAccountList } from '../utils/accountList'
import http from '../api'
const props = defineProps({ shop: Boolean })
const label = props.shop ? '店铺' : '品牌'
const base = props.shop ? '/shops' : '/brands'
const { rows, loading, failed, load } = useAccountList(base + '/followed')
async function remove(id) {
  try {
    await http.delete(base + '/' + id + '/follow')
    rows.value = rows.value.filter((item) => item.id !== id)
    ElMessage.success('已取消关注')
  } catch (e) {
    ElMessage.error(e.message)
  }
}
</script>
