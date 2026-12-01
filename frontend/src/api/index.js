import axios from 'axios'
import { ElMessage } from '../utils/element'

// API 基地址：本地 dev 走 Vite 代理 /api；GitHub Pages 构建时通过
// VITE_API_BASE 指向云后端（如 https://xxx.onrender.com/api）
const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE || '/api', timeout: 15000 })

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

api.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body.code !== 200) {
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message))
    }
    return body
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      if (!location.pathname.startsWith('/login')) {
        ElMessage.warning('登录状态已过期，请重新登录')
        location.href = '/login'
      }
    } else {
      ElMessage.error(err.response?.data?.message || err.message || '网络异常')
    }
    return Promise.reject(err)
  }
)

export default api
