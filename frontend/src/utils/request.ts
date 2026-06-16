import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useAuthStore } from '@/store/auth'
import type { ApiResult } from '@/types'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use((config) => {
  const auth = useAuthStore()
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

service.interceptors.response.use(
  ((response: { data: ApiResult<unknown> }) => {
    const body = response.data as ApiResult<unknown>
    if (body.code !== 200) {
      ElMessage.error(body.message || '请求失败')
      if (body.code === 401) {
        useAuthStore().logout()
        router.push('/login')
      }
      return Promise.reject(new Error(body.message))
    }
    return body.data
  }) as never,
  (error) => {
    ElMessage.error(error.response?.data?.message || '网络异常')
    if (error.response?.status === 401) {
      useAuthStore().logout()
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

const request = {
  get<T>(url: string, config?: Parameters<typeof service.get>[1]) {
    return service.get(url, config) as unknown as Promise<T>
  },
  post<T>(url: string, data?: unknown, config?: Parameters<typeof service.post>[2]) {
    return service.post(url, data, config) as unknown as Promise<T>
  },
  put<T>(url: string, data?: unknown, config?: Parameters<typeof service.put>[2]) {
    return service.put(url, data, config) as unknown as Promise<T>
  },
  delete<T = void>(url: string, config?: Parameters<typeof service.delete>[1]) {
    return service.delete(url, config) as unknown as Promise<T>
  }
}

export default request
