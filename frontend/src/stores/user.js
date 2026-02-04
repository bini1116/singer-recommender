import { defineStore } from 'pinia'
import { login, register, getCurrentUser } from '@/api/auth'
import { checkPreferencesStatus } from '@/api/user'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null')
  }),

  getters: {
    // 是否已登录
    isLoggedIn: (state) => !!state.token,
    
    // 是否是管理员
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },

  actions: {
    // 用户登录
    async login(loginForm) {
      try {
        const res = await login(loginForm)
        const { token, user } = res.data

        this.token = token
        this.user = user

        // 保存到localStorage
        localStorage.setItem('token', token)
        localStorage.setItem('user', JSON.stringify(user))

        ElMessage.success('登录成功')

        // 检查是否已设置偏好
        await this.checkAndRedirectToPreferences()
      } catch (error) {
        console.error('登录失败：', error)
        throw error
      }
    },

    // 检查偏好设置并跳转
    async checkAndRedirectToPreferences() {
      try {
        const res = await checkPreferencesStatus()
        const hasPreferences = res.data

        if (!hasPreferences) {
          // 首次登录，跳转到偏好设置
          ElMessage.info('欢迎！请先设置你的音乐偏好')
          router.push('/preferences?firstTime=true')
        } else {
          // 已有偏好，跳转到首页
          router.push('/')
        }
      } catch (error) {
        console.error('检查偏好状态失败：', error)
        // 出错时默认跳转首页
        router.push('/')
      }
    },

    // 用户注册
    async register(registerForm) {
      try {
        const res = await register(registerForm)
        ElMessage.success('注册成功！')

        // 注册成功后自动登录
        if (res.data && res.data.token) {
          this.token = res.data.token
          this.user = res.data.user
          localStorage.setItem('token', res.data.token)
          localStorage.setItem('user', JSON.stringify(res.data.user))

          // 首次注册，跳转到偏好设置
          ElMessage.info('请先设置你的音乐偏好')
          router.push('/preferences?firstTime=true')
        }

        return true
      } catch (error) {
        console.error('注册失败：', error)
        throw error
      }
    },

    // 获取用户信息
    async getUserInfo() {
      try {
        const res = await getCurrentUser()
        this.user = res.data
        localStorage.setItem('user', JSON.stringify(res.data))
      } catch (error) {
        console.error('获取用户信息失败：', error)
        this.logout()
      }
    },

    // 退出登录
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      ElMessage.success('已退出登录')
      router.push('/login')
    }
  }
})

