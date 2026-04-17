import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/',
    component: () => import('../views/Main.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '/dashboard',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue')
      },
      {
        path: '/user',
        name: 'User',
        component: () => import('../views/User.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: '/photographer',
        name: 'Photographer',
        component: () => import('../views/photographer/Index.vue'),
        meta: { title: '摄影师管理' }
      },
      {
        path: '/order',
        name: 'Order',
        component: () => import('../views/Order.vue'),
        meta: { title: '订单管理' }
      },
      {
        path: '/package',
        name: 'Package',
        component: () => import('../views/Package.vue'),
        meta: { title: '套餐管理' }
      },
      {
        path: '/category',
        name: 'Category',
        component: () => import('../views/Category.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: '/contentAudit',
        name: 'ContentAudit',
        component: () => import('../views/ContentAudit.vue'),
        meta: { title: '内容审核管理' }
      },
      {
        path: '/operation-location',
        name: 'OperationLocation',
        component: () => import('../views/OperationLocation.vue'),
        meta: { title: '运营位置管理' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const Authorization = localStorage.getItem('Authorization')
  if (to.meta.requiresAuth && !Authorization) {
    next('/login')
  } else {
    next()
  }
})

export default router
