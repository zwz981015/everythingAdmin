import axios, { AxiosResponse } from 'axios'

const publicRequest = axios.create({
  baseURL: '/api',
  timeout: 30000
})

publicRequest.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    if (res.code !== 200) {
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    return Promise.reject(error)
  }
)

export default publicRequest
