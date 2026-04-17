// src/api/index.js
import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: '/api', // 使用Vite配置的代理路径
  timeout: 5000 // 请求超时时间
})

// 刷新token的函数
async function refreshToken() {
  try {
    const response = await axios.post('/api/admin/refresh', {}, {
      withCredentials: true // 发送cookie
    })
    if (response.data && response.data.code === 200) {
      // 保存新的accessToken
      localStorage.setItem('Authorization', response.data.data.token)
      return response.data.data.token
    }
  } catch (error) {
    console.error('刷新token失败:', error)
    // 刷新失败，清除本地token并跳转到登录页
    localStorage.removeItem('Authorization')
    window.location.href = '/login'
  }
  return null
}

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const Authorization = localStorage.getItem('Authorization')
    if (Authorization) {
      // 移除 Bearer 前缀，直接发送 JWT 令牌
      config.headers['Authorization'] = Authorization
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    return response.data
  },
  async error => {
    const originalRequest = error.config
    
    if (error.response) {
      // 有响应但状态码不正确
      if (error.response.status === 401 && !originalRequest._retry) {
        originalRequest._retry = true // 标记已重试，避免无限循环
        
        // 尝试刷新token
        const newToken = await refreshToken()
        if (newToken) {
          // 更新请求头中的token
          originalRequest.headers['Authorization'] = newToken
          // 重新发送原始请求
          return api(originalRequest)
        } else {
          // 刷新失败，跳转到登录页
          localStorage.removeItem('Authorization')
          window.location.href = '/login'
          return Promise.reject(error)
        }
      }
      
      // 其他401错误或刷新后仍然失败
      if (error.response.status === 401) {
        localStorage.removeItem('Authorization')
        window.location.href = '/login'
      }
    } else if (error.request) {
      // 请求已发出但没有收到响应
      console.error('无法连接到服务器，请检查后端服务是否启动')
    } else {
      // 请求配置出错
      console.error('请求配置错误:', error.message)
    }
    return Promise.reject(error)
  }
)

export default api