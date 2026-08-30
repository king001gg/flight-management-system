import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 统一 HTTP 客户端
 * - 统一 baseURL / timeout / headers
 * - 统一响应拦截（解包 + 错误处理）
 * - 统一请求拦截（可扩展 token 等）
 */
export const apiClient = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: { 'Content-Type': 'application/json' }
})

// 响应拦截器
apiClient.interceptors.response.use(
  response => {
    const body = response.data
    // 如果后端返回业务错误 (code != 200 && code != 201)
    if (body && body.code && body.code !== 200 && body.code !== 201) {
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message))
    }
    return body
  },
  error => {
    const msg = error.response?.data?.message || error.message || '网络异常'
    ElMessage.error(msg)
    return Promise.reject(new Error(msg))
  }
)
