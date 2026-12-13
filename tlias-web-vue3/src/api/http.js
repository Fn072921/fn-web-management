import axios from 'axios'
import { message } from '@/utils/feedback'

export const TOKEN_KEY = 'tlias_token'
export const USER_KEY = 'tlias_user'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 15000,
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  // 后端约定的令牌请求头名就是 token（不是 Authorization）
  if (token) config.headers.token = token
  return config
})

let unauthorizedNotified = false

http.interceptors.response.use(
  (response) => {
    const body = response.data
    // 后端统一返回 { code, msg, data }，code=1 表示成功
    if (body && body.code === 1) return body.data

    const msg = body?.msg || '操作失败'
    if (!response.config?.silent) message.error(msg)
    return Promise.reject(new Error(msg))
  },
  (error) => {
    const status = error.response?.status

    if (status === 401) {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      if (!unauthorizedNotified) {
        unauthorizedNotified = true
        message.warning('登录状态已失效，请重新登录')
        setTimeout(() => {
          window.location.href = '/login'
        }, 900)
      }
      return Promise.reject(new Error('未登录或登录已过期'))
    }

    const msg = status
      ? `请求失败（HTTP ${status}）`
      : '无法连接后端服务，请确认后端已在 8080 端口启动'
    message.error(msg)
    return Promise.reject(error)
  },
)

export default http
