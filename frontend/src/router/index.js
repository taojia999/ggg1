import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '仪表盘' }
      },
      {
        path: 'events',
        name: 'EventsManage',
        component: () => import('@/views/EventsManage.vue'),
        meta: { title: '活动管理' }
      },
      {
        path: 'events/create',
        name: 'EventCreate',
        component: () => import('@/views/EventCreate.vue'),
        meta: { title: '新增活动' }
      },
      {
        path: 'events/edit/:id',
        name: 'EventEdit',
        component: () => import('@/views/EventCreate.vue'),
        meta: { title: '编辑活动' }
      },
      {
        path: 'events/:id',
        name: 'EventDetail',
        component: () => import('@/views/EventDetail.vue'),
        meta: { title: '活动详情' }
      },
      {
        path: 'registrations',
        name: 'Registrations',
        component: () => import('@/views/Registrations.vue'),
        meta: { title: '报名审核' }
      },
      {
        path: 'users',
        name: 'UsersManage',
        component: () => import('@/views/UsersManage.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'analytics',
        name: 'DataAnalytics',
        component: () => import('@/views/DataAnalytics.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('@/views/Messages.vue'),
        meta: { title: '消息通知' }
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue'),
        meta: { title: '系统设置' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title} - 高校活动报名系统`
  
  const userStore = useUserStore()
  const token = localStorage.getItem('token')
  
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
