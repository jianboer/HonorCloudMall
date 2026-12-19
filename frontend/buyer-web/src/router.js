import { createRouter, createWebHistory } from 'vue-router'
import Home from './views/Home.vue'
const Login = () => import('./views/Login.vue')
const ProductDetail = () => import('./views/ProductDetail.vue')
const Cart = () => import('./views/Cart.vue')
const Orders = () => import('./views/Orders.vue')
const Profile = () => import('./views/Profile.vue')
const Addresses = () => import('./views/Addresses.vue')
const Seckill = () => import('./views/Seckill.vue')
const Categories = () => import('./views/Categories.vue')
const Shops = () => import('./views/Shops.vue')
const Notifications = () => import('./views/Notifications.vue')
const Coupons = () => import('./views/Coupons.vue')
const Wallet = () => import('./views/Wallet.vue')
const Favorites = () => import('./views/Favorites.vue')
const Footprints = () => import('./views/Footprints.vue')
const AfterSales = () => import('./views/AfterSales.vue')
const OrderDetail = () => import('./views/OrderDetail.vue')
const Logistics = () => import('./views/Logistics.vue')
const Invoices = () => import('./views/Invoices.vue')
const Member = () => import('./views/Member.vue')
const PointsMall = () => import('./views/PointsMall.vue')
const BrandDetail = () => import('./views/BrandDetail.vue')
const SubjectDetail = () => import('./views/SubjectDetail.vue')
const BrandFollows = () => import('./views/BrandFollows.vue')
const ShopFollows = () => import('./views/ShopFollows.vue')
const SearchResults = () => import('./views/SearchResults.vue')
const ShopHome = () => import('./views/ShopHome.vue')
const Compare = () => import('./views/Compare.vue')
const CustomerService = () => import('./views/CustomerService.vue')
const GroupBuy = () => import('./views/GroupBuy.vue')
const ProductAlerts = () => import('./views/ProductAlerts.vue')
const InnovationHub = () => import('./views/InnovationHub.vue')
const OrderConsults = () => import('./views/OrderConsults.vue')
const OrderConsultChat = () => import('./views/OrderConsultChat.vue')
const FlashSale = () => import('./views/FlashSale.vue')
const BirthdayCalendar = () => import('./views/BirthdayCalendar.vue')

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/account',
      component: () => import('./components/AccountLayout.vue'),
      redirect: '/profile',
      beforeEnter: () => (localStorage.getItem('token') ? true : '/login'),
      children: [
        { path: '/profile', component: Profile },
        { path: '/addresses', component: Addresses },
        { path: '/product-alerts', component: ProductAlerts },
        { path: '/notifications', component: Notifications },
        { path: '/favorites', component: Favorites },
        { path: '/footprints', component: Footprints },
        { path: '/invoices', component: Invoices },
        { path: '/brand-follows', component: BrandFollows },
        { path: '/shop-follows', component: ShopFollows },
      ],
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
    {
      path: '/:pathMatch(.*)*',
      component: () => import('./views/NotFound.vue'),
    },
  ],
})

export default router
