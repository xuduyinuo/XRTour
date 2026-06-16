import { defineStore } from 'pinia'
import type { LoginResult, Role, UserInfo } from '@/types'
import { loginApi, currentApi, updateProfileApi } from '@/api/auth'

interface AuthState {
  token: string
  user: UserInfo | null
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('xrtour_token') || '',
    user: JSON.parse(localStorage.getItem('xrtour_user') || 'null')
  }),
  getters: {
    role: (state): Role | undefined => state.user?.role,
    isAdmin: (state) => state.user?.role === 'ADMIN'
  },
  actions: {
    async login(username: string, password: string) {
      const data = await loginApi({ username, password })
      this.setSession(data)
      return data
    },
    async fetchCurrent() {
      this.user = await currentApi()
      localStorage.setItem('xrtour_user', JSON.stringify(this.user))
    },
    async updateProfile(data: { username: string; nickname?: string; avatar?: string }) {
      const session = await updateProfileApi(data)
      this.setSession(session)
      await this.fetchCurrent()
    },
    setSession(data: LoginResult) {
      this.token = data.token
      this.user = {
        id: data.userId,
        username: data.username,
        nickname: data.nickname,
        role: data.role,
        status: 1
      }
      localStorage.setItem('xrtour_token', this.token)
      localStorage.setItem('xrtour_user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('xrtour_token')
      localStorage.removeItem('xrtour_user')
    }
  }
})
