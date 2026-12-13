import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true },
  },
  {
    path: '/',
    component: () => import('@/layouts/AppLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '工作台', icon: 'dashboard', desc: '数据总览' },
      },
      {
        path: 'depts',
        name: 'depts',
        component: () => import('@/views/dept/index.vue'),
        meta: { title: '部门管理', icon: 'dept', desc: '组织架构' },
      },
      {
        path: 'emps',
        name: 'emps',
        component: () => import('@/views/emp/index.vue'),
        meta: { title: '员工管理', icon: 'emp', desc: '人员档案' },
      },
      {
        path: 'clazzs',
        name: 'clazzs',
        component: () => import('@/views/clazz/index.vue'),
        meta: { title: '班级管理', icon: 'clazz', desc: '开班计划' },
      },
      {
        path: 'students',
        name: 'students',
        component: () => import('@/views/student/index.vue'),
        meta: { title: '学员管理', icon: 'student', desc: '学员档案' },
      },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

router.beforeEach((to) => {
  const user = useUserStore()
  if (to.meta.public) {
    // 已登录时访问登录页，直接回工作台
    if (user.isLoggedIn && to.path === '/login') return { path: '/dashboard' }
    return true
  }
  if (!user.token) {
    return { path: '/login', query: to.fullPath === '/' ? {} : { redirect: to.fullPath } }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta?.title ? `${to.meta.title} · Tlias` : 'Tlias 智能学习辅助系统'
})

export default router
