import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    children: [
      {
        path: '',
        name: 'Home',
        component: () => import('@/views/Home.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'singers',
        name: 'Singers',
        component: () => import('@/views/Singers.vue'),
        meta: { title: '歌手列表' }
      },
      {
        path: 'singer/:id',
        name: 'SingerDetail',
        component: () => import('@/views/SingerDetail.vue'),
        meta: { title: '歌手详情' }
      },
      {
        path: 'recommend',
        name: 'Recommend',
        component: () => import('@/views/Recommend.vue'),
        meta: { title: '歌手推荐', requireAuth: true }
      },
      {
        path: 'music-recommend',
        name: 'MusicRecommend',
        component: () => import('@/views/MusicRecommend.vue'),
        meta: { title: '音乐推荐' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', requireAuth: true }
      },
      {
        path: 'admin',
        name: 'Admin',
        component: () => import('@/views/Admin.vue'),
        meta: { title: '管理后台', requireAuth: true, requireAdmin: true }
      },
      {
        path: 'preferences',
        name: 'PreferenceSetup',
        component: () => import('@/views/PreferenceSetup.vue'),
        meta: { title: '偏好设置', requireAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 歌手推荐系统` : '歌手推荐系统'
  
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user') || 'null')
  
  // 需要登录
  if (to.meta.requireAuth && !token) {
    ElMessage.warning('请先登录')
    next('/login')
    return
  }
  
  // 需要管理员权限
  if (to.meta.requireAdmin && user?.role !== 'ADMIN') {
    ElMessage.error('无权限访问')
    next('/')
    return
  }
  
  // 已登录用户访问登录页，跳转到首页
  if (to.path === '/login' && token) {
    next('/')
    return
  }
  
  next()
})

export default router

