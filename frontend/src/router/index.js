import { createRouter, createWebHistory } from 'vue-router'
import { ADMIN_ROLES } from '../stores/auth'

const routes = [
  { path: '/login', name: 'login', component: () => import('../views/LoginView.vue') },
  { path: '/register', name: 'register', component: () => import('../views/RegisterView.vue') },
  {
    // 学生端（登录用户均可进入，个体训练记录仅本人可见）
    path: '/',
    component: () => import('../views/student/StudentLayout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', name: 'home', component: () => import('../views/student/HomeView.vue') },
      { path: 'assess', name: 'assess', component: () => import('../views/student/AssessView.vue') },
      { path: 'plans', name: 'plans', component: () => import('../views/student/PlanListView.vue') },
      { path: 'plans/:id', name: 'plan-detail', component: () => import('../views/student/PlanDetailView.vue') },
      { path: 'knowledge', name: 'knowledge', component: () => import('../views/student/KnowledgeView.vue') },
      { path: 'profile', name: 'profile', component: () => import('../views/student/ProfileView.vue') }
    ]
  },
  {
    // 管理端（COUNSELOR/PSY_TEACHER/CONTENT_ADMIN/SYS_ADMIN，方法级权限由后端再细分）
    path: '/admin',
    component: () => import('../views/admin/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    children: [
      { path: 'dashboard', name: 'admin-dashboard', component: () => import('../views/admin/DashboardView.vue') },
      { path: 'scenarios', name: 'admin-scenarios', component: () => import('../views/admin/ScenarioView.vue') },
      { path: 'tasks', name: 'admin-tasks', component: () => import('../views/admin/TaskManageView.vue') },
      { path: 'knowledge', name: 'admin-knowledge', component: () => import('../views/admin/KnowledgeManageView.vue') },
      { path: 'users', name: 'admin-users', component: () => import('../views/admin/UserManageView.vue') },
      { path: 'rules', name: 'admin-rules', component: () => import('../views/admin/RuleView.vue') },
      { path: 'logs', name: 'admin-logs', component: () => import('../views/admin/LogView.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  // BASE_URL 由 Vite 注入：本地 dev 为 /，GitHub Pages 构建时为 /resilience-system/
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (!token && to.path !== '/login' && to.path !== '/register') return '/login'
  if (token && (to.path === '/login' || to.path === '/register')) return '/'
  // 管理端路由校验 4 类管理角色之一
  if (to.path.startsWith('/admin')) {
    let user = null
    try { user = JSON.parse(localStorage.getItem('user') || 'null') } catch (e) { user = null }
    if (!ADMIN_ROLES.includes(user?.role)) return '/'
  }
})

export default router
