import { createRouter, createWebHistory } from 'vue-router'
import Login from './views/Login.vue'
const Dashboard = () => import('./views/Dashboard.vue')
const Products = () => import('./views/Products.vue')
const Inventory = () => import('./views/Inventory.vue')
const Orders = () => import('./views/Orders.vue')
const Users = () => import('./views/Users.vue')
const Promotions = () => import('./views/Promotions.vue')
const AfterSale = () => import('./views/AfterSale.vue')
const Catalog = () => import('./views/Catalog.vue')
const ProductAudit = () => import('./views/ProductAudit.vue')
const Rbac = () => import('./views/Rbac.vue')
const Outbox = () => import('./views/Outbox.vue')
const Broadcast = () => import('./views/Broadcast.vue')
const Invoices = () => import('./views/Invoices.vue')
const Audit = () => import('./views/Audit.vue')
const OrderConsult = () => import('./views/OrderConsult.vue')

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/:pathMatch(.*)*', redirect: '/' },
    { path: '/login', component: Login },
    { path: '/', component: Dashboard },
    { path: '/products', component: Products },
    { path: '/catalog', component: Catalog },
    { path: '/audit', component: ProductAudit },
    { path: '/rbac', component: Rbac },
    { path: '/inventory', component: Inventory },
    { path: '/orders', component: Orders },
    { path: '/users', component: Users },
    { path: '/promotions', component: Promotions },
    { path: '/aftersale', component: AfterSale },
    { path: '/consult', component: OrderConsult },
    { path: '/outbox', component: Outbox },
    { path: '/broadcast', component: Broadcast },
    { path: '/invoices', component: Invoices },
    { path: '/audit-logs', component: Audit },
  ],
})

router.beforeEach((to, from, next) => {
  if (to.path !== '/login' && !localStorage.getItem('admin_token')) {
    next('/login')
    return
  }
  if (to.path === '/login') {
    next()
    return
  }
  try {
    const allowed = JSON.parse(localStorage.getItem('admin_menu_paths') || '[]')
    if (
      Array.isArray(allowed) &&
      allowed.length &&
      !allowed.includes(to.path) &&
      router.getRoutes().some((r) => r.path === allowed[0] && !r.redirect)
    ) {
      next(allowed[0] || '/')
      return
    }
  } catch {
    /* ignore */
  }
  next()
})

export default router
