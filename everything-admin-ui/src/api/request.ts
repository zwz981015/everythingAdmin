import axios, { AxiosInstance, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const request: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse) => {
    // blob响应直接返回
    if (response.config.responseType === 'blob') {
      // 检查是否是错误响应（Content-Type为json）
      const contentType = response.headers['content-type']
      if (contentType && contentType.includes('application/json')) {
        // 解析JSON错误
        const text = response.data
        try {
          const json = JSON.parse(text)
          ElMessage.error(json.message || '请求失败')
          return Promise.reject(new Error(json.message || '请求失败'))
        } catch {
          ElMessage.error('请求失败')
          return Promise.reject(new Error('请求失败'))
        }
      }
      return response.data
    }
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      if (res.code === 401) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
