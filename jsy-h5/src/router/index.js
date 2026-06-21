import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'Home', component: () => import('../views/Home.vue') },
  { path: '/category', name: 'Category', component: () => import('../views/Category.vue') },
  { path: '/detail/:id', name: 'Detail', component: () => import('../views/Detail.vue') },
  { path: '/cart', name: 'Cart', component: () => import('../views/Cart.vue') },
  { path: '/my', name: 'My', component: () => import('../views/My.vue') },
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/orders', name: 'Orders', component: () => import('../views/Orders.vue') },
  { path: '/checkout', name: 'Checkout', component: () => import('../views/Checkout.vue') },
  { path: '/address', name: 'Address', component: () => import('../views/Address.vue') },
  { path: '/sign', name: 'Sign', component: () => import('../views/Sign.vue') },
  { path: '/points', name: 'Points', component: () => import('../views/Points.vue') },
  { path: '/coupons', name: 'Coupons', component: () => import('../views/Coupons.vue') },
]

const router = createRouter({ history: createWebHistory(), routes })
export default router
