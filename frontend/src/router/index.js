import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import ForgotPassword from '@/views/ForgotPassword.vue'
import Dashboard from '@/views/Dashboard.vue'
import DashboardHome from '@/views/DashboardHome.vue'
import UserProfile from '@/views/UserProfile.vue'
import ResidentsList from '@/views/ResidentsList.vue'
import ResidentForm from '@/views/ResidentForm.vue'
import Stats from '@/views/Stats.vue'
import { permissionManager } from '@/utils/permissionManager'

const routes = [
  { path: '/register', name: 'Register', component: Register },
  { path: '/login', name: 'Login', component: Login },
  { path: '/forgot-password', name: 'ForgotPassword', component: ForgotPassword },
  { 
    path: '/', 
    component: Dashboard, 
    meta: { requiresAuth: true },
    children: [
      { 
        path: '', 
        name: 'DashboardHome', 
        component: DashboardHome 
      },
      { 
        path: 'profile', 
        name: 'UserProfile', 
        component: UserProfile 
      },
      { 
        path: 'residents', 
        name: 'Residents', 
        component: ResidentsList, 
        meta: { roles: ['ROLE_ADMIN','ROLE_RESIDENT','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'residents/new', 
        name: 'ResidentNew', 
        component: ResidentForm, 
        meta: { roles: ['ROLE_ADMIN','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'residents/:id', 
        name: 'ResidentDetail', 
        component: () => import('@/views/ResidentDetail.vue'), 
        meta: { roles: ['ROLE_ADMIN','ROLE_RESIDENT','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'residents/:id/edit', 
        name: 'ResidentEdit', 
        component: () => import('@/views/ResidentEdit.vue'), 
        meta: { roles: ['ROLE_ADMIN','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'stats', 
        name: 'Stats', 
        component: Stats, 
        meta: { roles: ['ROLE_ADMIN','ROLE_RESIDENT','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'users', 
        name: 'Users', 
        component: () => import('@/views/UsersList.vue'), 
        meta: { roles: ['ROLE_ADMIN','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'health-reports', 
        name: 'HealthReports', 
        component: () => import('@/views/HealthReports.vue'), 
        meta: { roles: ['ROLE_ADMIN','ROLE_RESIDENT','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'health-notifications', 
        name: 'HealthNotifications', 
        component: () => import('@/views/HealthNotifications.vue'), 
        meta: { roles: ['ROLE_ADMIN','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'advanced-stats', 
        name: 'AdvancedStats', 
        component: () => import('@/views/AdvancedStats.vue'), 
        meta: { roles: ['ROLE_ADMIN','ROLE_SUPER_ADMIN'] } 
      },
      { 
        path: 'archive', 
        name: 'Archive', 
        component: () => import('@/views/Archive.vue'), 
        meta: { roles: ['ROLE_ADMIN','ROLE_SUPER_ADMIN'] } 
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  console.log('路由守卫检查 - 路径:', to.path, '需要认证:', to.matched.some(record => record.meta.requiresAuth), 'token存在:', !!token, '用户角色:', role)

  // 检查路由及其父路由是否需要认证
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)

  // 需要认证但没有token，跳转到登录页
  if (requiresAuth && !token) {
    console.log('需要认证但无token，跳转到登录页')
    return next({ name: 'Login' })
  }

  // 需要特定角色权限的路由检查
  if (to.meta && to.meta.roles && role) {
    const hasPermission = permissionManager.hasPermission(role, to.meta.roles)

    console.log('权限检查 - 当前角色:', role, '允许角色:', to.meta.roles, '是否有权限:', hasPermission)

    if (!hasPermission) {
      console.log('无权限访问，跳转到首页')
      // 无权限时跳转到首页
      return next({ name: 'DashboardHome' })
    }
  }

  // 如果已登录且访问登录、注册或忘记密码页，跳转到首页
  if (token && (to.name === 'Login' || to.name === 'Register' || to.name === 'ForgotPassword')) {
    console.log('已登录，跳转到首页')
    return next({ name: 'DashboardHome' })
  }

  next()
})

export default router
