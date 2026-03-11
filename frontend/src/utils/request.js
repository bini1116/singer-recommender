import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

const refreshClient = axios.create({
  baseURL: '/api',
  timeout: 10000
})

let isRefreshing = false
let pendingQueue = []

const clearAuth = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
}

const saveAuth = (payload) => {
  if (payload?.token) {
    localStorage.setItem('token', payload.token)
  }
  if (payload?.user) {
    localStorage.setItem('user', JSON.stringify(payload.user))
  }
}

const redirectToLogin = (message = '未登录或登录已过期') => {
  clearAuth()
  ElMessage.error(message)
  if (router.currentRoute.value.path !== '/login') {
    router.push('/login')
  }
}

const shouldSkipRefresh = (config) => {
  const url = config?.url || ''
  return config?._retry || url.includes('/auth/login') || url.includes('/auth/register') || url.includes('/auth/refresh')
}

const resolveQueue = (error, token = null) => {
  pendingQueue.forEach(({ resolve, reject }) => {
    if (error) {
      reject(error)
    } else {
      resolve(token)
    }
  })
  pendingQueue = []
}

const refreshAccessToken = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    throw new Error('未找到登录凭证')
  }

  if (isRefreshing) {
    return new Promise((resolve, reject) => {
      pendingQueue.push({ resolve, reject })
    })
  }

  isRefreshing = true

  try {
    const response = await refreshClient.post(
      '/auth/refresh',
      {},
      {
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    )
    const res = response.data
    if (res.code !== 200 || !res.data?.token) {
      throw new Error(res.message || '登录续期失败')
    }

    saveAuth(res.data)
    resolveQueue(null, res.data.token)
    return res.data.token
  } catch (error) {
    resolveQueue(error)
    throw error
  } finally {
    isRefreshing = false
  }
}

const retryWithFreshToken = async (config) => {
  const newToken = await refreshAccessToken()
  config._retry = true
  config.headers = config.headers || {}
  config.headers.Authorization = `Bearer ${newToken}`
  return request(config)
}

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  async (response) => {
    const res = response.data

    if (res.code === 200) {
      return res
    }

    if (res.code === 401 && !shouldSkipRefresh(response.config)) {
      try {
        return await retryWithFreshToken(response.config)
      } catch (error) {
        redirectToLogin(res.message || '登录状态已失效，请重新登录')
        return Promise.reject(error)
      }
    }

    if (res.code === 401) {
      redirectToLogin(res.message || '未登录或登录已过期')
    } else {
      ElMessage.error(res.message || '请求失败')
    }

    return Promise.reject(new Error(res.message || '请求失败'))
  },
  async (error) => {
    const { response, config } = error || {}

    if (response?.status === 401 && !shouldSkipRefresh(config)) {
      try {
        return await retryWithFreshToken(config)
      } catch (refreshError) {
        redirectToLogin('登录状态已失效，请重新登录')
        return Promise.reject(refreshError)
      }
    }

    if (response) {
      const { status, data } = response
      if (status === 401) {
        redirectToLogin('未登录或登录已过期')
      } else if (status === 403) {
        ElMessage.error('无权限访问')
      } else if (status === 404) {
        ElMessage.error('请求的资源不存在')
      } else if (status === 500) {
        ElMessage.error('服务器错误')
      } else {
        ElMessage.error(data?.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }

    return Promise.reject(error)
  }
)

export default request

