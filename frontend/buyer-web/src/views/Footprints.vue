<template>
  <section>
    <header class="account-heading">
      <h1>浏览足迹</h1>
      <router-link to="/compare"
        >查看对比（{{ selected.length }} / 4）→</router-link
      >
    </header>
    <div class="account-tabs">
      <button :aria-pressed="!hesitating" @click="hesitating = false">
        全部足迹</button
      ><button :aria-pressed="hesitating" @click="hesitating = true">
        犹豫清单（{{ hz.rows.value.length }}）
      </button>
    </div>
    <template v-if="hesitating">
      <p class="account-hint">近 14 天内浏览过至少两次的商品</p>
      <el-skeleton v-if="hz.loading.value" animated />
      <div v-else-if="hz.rows.value.length" class="account-grid">
        <article
          class="account-box consideration"
          v-for="p in hz.rows.value"
          :key="p.id"
        >
          <router-link :to="'/products/' + p.id"
            ><StorePhoto :url="p.coverUrl" :name="p.name" />
            <div>
              <h2>{{ p.name }}</h2>
              <p>{{ p.decisionHint }}</p>
              <b>{{ money(p.minPrice) }}</b
              >　看过 {{ p.viewCount }} 次
            </div></router-link
          >
          <footer>
            <el-button round @click="toggle(p.id)">{{
              selected.includes(p.id) ? '移出对比' : '加入对比'
            }}</el-button
            ><el-button plain round type="primary" @click="dialog.open(p)"
              >设降价提醒</el-button
            ><el-button link @click="$router.push('/products/' + p.id)"
              >去选购</el-button
            >
          </footer>
        </article>
      </div>
      <el-empty
        v-else
        class="account-box"
        :description="hz.failed.value ? '加载失败' : '暂无反复浏览的商品'"
        ><el-button v-if="hz.failed.value" @click="hz.load"
          >重试</el-button
        ></el-empty
      >
    </template>
    <template v-else>
      <el-skeleton v-if="loading" animated />
      <div v-else-if="rows.length" class="saved-grid">
        <article v-for="p in rows" :key="p.id">
          <ProductCard
            :name="p.name"
            :cover-url="p.coverUrl"
            :price="p.minPrice"
            :sales="p.salesCount"
            :subtitle="p.subtitle"
            @click="$router.push('/products/' + p.id)"
          />
        </article>
      </div>
      <el-empty
        v-else
        class="account-box"
        :description="failed ? '足迹加载失败' : '还没有浏览记录'"
        ><el-button @click="failed ? load() : $router.push('/categories')">{{
          failed ? '重试' : '去选购'
        }}</el-button></el-empty
      >
    </template>
    <PriceReminder ref="dialog" />
  </section>
</template>
<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getCompareIds, toggleCompare } from '../utils/compare'
import { money } from '../utils/cartLines'
import { useAccountList } from '../utils/accountList'
import ProductCard from '../components/ProductCard.vue'
import StorePhoto from '../components/StorePhoto.vue'
import PriceReminder from '../components/PriceReminder.vue'
const { rows, loading, failed, load } = useAccountList('/products/footprints')
const hz = useAccountList('/products/footprints/hesitation?limit=8')
const hesitating = ref(false),
  selected = ref(getCompareIds()),
  dialog = ref(null)
function toggle(id) {
  if (toggleCompare(id) === 'full') ElMessage.warning('最多同时对比 4 款商品')
  selected.value = getCompareIds()
}
</script>
