import request from '@/utils/request'
import type { LoginResult, UserInfo } from '@/types'

export function loginApi(data: { username: string; password: string }) {
  return request.post<LoginResult>('/auth/login', data)
}

export function registerApi(data: { username: string; password: string; nickname?: string }) {
  return request.post<UserInfo>('/auth/register', data)
}

export function currentApi() {
  return request.get<UserInfo>('/auth/current')
}

export function updateProfileApi(data: { username: string; nickname?: string; avatar?: string }) {
  return request.post<LoginResult>('/auth/profile', data)
}

export function uploadAvatarApi(file: File) {
  const form = new FormData()
  form.append('file', file)
  return request.post<string>('/auth/avatar', form)
}

export function releaseAvatarUploadApi(urls: string[]) {
  return request.post<void>('/auth/upload/release', urls)
}
