import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/modules/user'

const routes = [
  // 公共路由
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/test',
    name: 'Test',
    component: () => import('../views/Test.vue')
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/auth/Login.vue'),
    meta: { requiresGuest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/auth/Register.vue'),
    meta: { requiresGuest: true }
  },
  {
    path: '/resources',
    name: 'ResourceList',
    component: () => import('../views/resource/ResourceList.vue')
  },
  {
    path: '/resources/:id',
    name: 'ResourceDetail',
    component: () => import('../views/resource/ResourceDetail.vue')
  },
  {
    path: '/books',
    name: 'BookList',
    component: () => import('../views/book/BookList.vue')
  },
  {
    path: '/recommendations',
    name: 'Recommendations',
    component: () => import('../views/RecommendList.vue')
  },
  
  // 需要登录的路由
  {
    path: '/upload',
    name: 'ResourceUpload',
    component: () => import('../views/resource/ResourceUpload.vue'),
    meta: { requiresAuth: true }
  },
  
  // 管理员路由
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('../views/admin/AdminDashboard.vue')
      },
      {
        path: 'resources',
        name: 'AdminResources',
        component: () => import('../views/admin/AdminResourceList.vue')
      },
      {
        path: 'resources/:id',
        name: 'AdminResourceDetail',
        component: () => import('../views/admin/AdminResourceDetail.vue')
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('../views/admin/AdminUserList.vue')
      },
      {
        path: 'categories',
        name: 'AdminCategories',
        component: () => import('../views/admin/AdminCategoryList.vue')
      }
    ]
  },
  {
    path: '/user',
    name: 'User',
    component: () => import('../views/user/UserLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/user/Profile.vue')
      },
      {
        path: 'resources',
        name: 'MyResources',
        component: () => import('../views/user/MyResources.vue')
      },
      {
        path: 'collections',
        name: 'MyCollections',
        component: () => import('../views/user/MyCollections.vue')
      }
    ]
  },
  
  // 404路由
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const isLoggedIn = !!token
  const userRole = localStorage.getItem('role')
  
  // 检查是否需要登录
  if (to.matched.some(record => record.meta.requiresGuest)) {
    if (isLoggedIn) {
      next({ name: 'Home' })
    } else {
      next()
    }
  } else if (to.matched.some(record => record.meta.requiresAdmin)) {
    if (!isLoggedIn) {
      next({ name: 'Login' })
    } else if (userRole !== 'admin') {
      next({ name: 'Home' })
    } else {
      next()
    }
  } else if (to.matched.some(record => record.meta.requiresAuth)) {
    if (!isLoggedIn) {
      next({ name: 'Login' })
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router