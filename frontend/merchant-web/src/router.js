import { createRouter, createWebHistory } from 'vue-router'
const Login = () => import('./views/Login.vue')
const Dashboard = () => import('./views/Dashboard.vue')
const Products = () => import('./views/Products.vue')
const HotKeywords = () => import('./views/HotKeywords.vue')
const Orders = () => import('./views/Orders.vue')
const Banners = () => import('./views/Banners.vue')
const Reviews = () => import('./views/Reviews.vue')

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', component: Login },
    { path: '/', component: Dashboard },
    { path: '/products', component: Products },
    { path: '/hot', component: HotKeywords },
    { path: '/orders', component: Orders },
    { path: '/banners', component: Banners },
    { path: '/reviews', component: Reviews },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

router.beforeEach((to) => {
  if (to.path === '/login') return true
  if (!localStorage.getItem('merchant_token'))
    return { path: '/login', query: { next: to.fullPath }, replace: true }
  try {
    const paths = JSON.parse(
      localStorage.getItem('merchant_menu_paths') || '[]',
    )
    const allowed = Array.isArray(paths)
      ? paths.filter(
          (p) =>
            p !== '/login' &&
            router.getRoutes().some((r) => r.path === p && !r.redirect),
        )
      : []
    if (allowed.length && !allowed.includes(to.path)) return allowed[0]
  } catch {
    localStorage.removeItem('merchant_menu_paths')
  }
  return true
})
export default router
