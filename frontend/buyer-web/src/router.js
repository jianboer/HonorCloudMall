import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
import Login from './views/Login.vue'
import ProductDetail from './views/ProductDetail.vue'
import Cart from './views/Cart.vue'
import Orders from './views/Orders.vue'
import Profile from './views/Profile.vue'
import Addresses from './views/Addresses.vue'
import Seckill from './views/Seckill.vue'
import Categories from './views/Categories.vue'
import Shops from './views/Shops.vue'
import Notifications from './views/Notifications.vue'
import Coupons from './views/Coupons.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: Home },
    { path: '/categories', component: Categories },
    { path: '/shops', component: Shops },
    { path: '/login', component: Login },
    { path: '/products/:id', component: ProductDetail },
    { path: '/cart', component: Cart },
    { path: '/orders', component: Orders },
    { path: '/profile', component: Profile },
    { path: '/addresses', component: Addresses },
    { path: '/seckill', component: Seckill },
    { path: '/notifications', component: Notifications },
    { path: '/coupons', component: Coupons }
  ]
})

export default router