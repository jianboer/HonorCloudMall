import { createRouter, createWebHistory } from 'vue-router'
import Login from './views/Login.vue'
import Dashboard from './views/Dashboard.vue'
import Products from './views/Products.vue'
import HotKeywords from './views/HotKeywords.vue'
import Orders from './views/Orders.vue'
import Banners from './views/Banners.vue'
import Reviews from './views/Reviews.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', component: Login },
    { path: '/', component: Dashboard },
    { path: '/products', component: Products },
    { path: '/hot', component: HotKeywords },
    { path: '/orders', component: Orders },
    { path: '/banners', component: Banners },
    { path: '/reviews', component: Reviews }
  ]
})

router.beforeEach((to, from, next) => {
  if (to.path !== '/login' && !localStorage.getItem('merchant_token')) next('/login')
  else next()
})

export default router