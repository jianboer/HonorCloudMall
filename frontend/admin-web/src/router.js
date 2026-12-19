import { createRouter, createWebHistory } from 'vue-router'
import Login from './views/Login.vue'
import Dashboard from './views/Dashboard.vue'
import Products from './views/Products.vue'
import Inventory from './views/Inventory.vue'
import Orders from './views/Orders.vue'
import Users from './views/Users.vue'
import Promotions from './views/Promotions.vue'
import AfterSale from './views/AfterSale.vue'
import Catalog from './views/Catalog.vue'
import ProductAudit from './views/ProductAudit.vue'
import Rbac from './views/Rbac.vue'
import Outbox from './views/Outbox.vue'
import Broadcast from './views/Broadcast.vue'
import Invoices from './views/Invoices.vue'
import Audit from './views/Audit.vue'
import OrderConsult from './views/OrderConsult.vue'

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
    { path: '/audit-logs', component: Audit }
  ]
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
    if (Array.isArray(allowed) && allowed.length && !allowed.includes(to.path) && router.getRoutes().some(r => r.path === allowed[0] && !r.redirect)) {
      next(allowed[0] || '/')
      return
    }
  } catch {
    /* ignore */
  }
  next()
})

export default router