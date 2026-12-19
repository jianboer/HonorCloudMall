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
import Wallet from './views/Wallet.vue'
import Favorites from './views/Favorites.vue'
import Footprints from './views/Footprints.vue'
import AfterSales from './views/AfterSales.vue'
import OrderDetail from './views/OrderDetail.vue'
import Logistics from './views/Logistics.vue'
import Invoices from './views/Invoices.vue'
import Member from './views/Member.vue'
import PointsMall from './views/PointsMall.vue'
import BrandDetail from './views/BrandDetail.vue'
import SubjectDetail from './views/SubjectDetail.vue'
import BrandFollows from './views/BrandFollows.vue'
import ShopFollows from './views/ShopFollows.vue'
import SearchResults from './views/SearchResults.vue'
import ShopHome from './views/ShopHome.vue'
import Compare from './views/Compare.vue'
import CustomerService from './views/CustomerService.vue'
import GroupBuy from './views/GroupBuy.vue'
import ProductAlerts from './views/ProductAlerts.vue'
import InnovationHub from './views/InnovationHub.vue'
import OrderConsults from './views/OrderConsults.vue'
import OrderConsultChat from './views/OrderConsultChat.vue'
import FlashSale from './views/FlashSale.vue'
import BirthdayCalendar from './views/BirthdayCalendar.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/account',
      component: () => import('./components/AccountLayout.vue'),
      redirect: '/profile',
      beforeEnter: () => localStorage.getItem('token') ? true : '/login',
      children: [
        { path: '/profile', component: Profile },
        { path: '/addresses', component: Addresses },
        { path: '/product-alerts', component: ProductAlerts },
        { path: '/notifications', component: Notifications },
        { path: '/favorites', component: Favorites },
        { path: '/footprints', component: Footprints },
        { path: '/invoices', component: Invoices },
        { path: '/brand-follows', component: BrandFollows },
        { path: '/shop-follows', component: ShopFollows }
      ]
    },
    { path: '/', component: Home },
    { path: '/categories', component: Categories },
    { path: '/shops', component: Shops },
    { path: '/shops/:id', component: ShopHome },
    { path: '/search', component: SearchResults },
    { path: '/compare', component: Compare },
    { path: '/service', component: CustomerService },
    { path: '/login', component: Login },
    { path: '/products/:id', component: ProductDetail },
    { path: '/cart', component: Cart },
    { path: '/checkout', component: () => import('./views/Checkout.vue') },
    { path: '/orders', component: Orders },
    { path: '/seckill', component: Seckill },
    { path: '/flash', component: FlashSale },
    { path: '/group-buy', component: GroupBuy },
    { path: '/birthday-calendar', component: BirthdayCalendar },
    { path: '/innovation', component: InnovationHub },
    { path: '/coupons', component: Coupons },
    { path: '/wallet', component: Wallet },
    { path: '/aftersales', component: AfterSales },
    { path: '/consults', component: OrderConsults },
    { path: '/consults/:id', component: OrderConsultChat },
    { path: '/orders/:id', component: OrderDetail },
    { path: '/orders/:orderId/logistics', component: Logistics },
    { path: '/member', component: Member },
    { path: '/points-mall', component: PointsMall },
    { path: '/brands/:id', component: BrandDetail },
    { path: '/subjects/:id', component: SubjectDetail },
  ]
})

export default router
