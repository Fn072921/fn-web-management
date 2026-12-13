import { defineStore } from 'pinia'
import { authApi } from '@/api/auth'
import { TOKEN_KEY, USER_KEY } from '@/api/http'

const readProfile = () => {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null') || { id: null, username: '', name: '' }
  } catch {
    return { id: null, username: '', name: '' }
  }
}

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    profile: readProfile(),
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    displayName: (state) => state.profile.name || state.profile.username || '未登录',
  },
  actions: {
    async login(payload) {
      const data = await authApi.login(payload)
      this.token = data.token
      this.profile = { id: data.id, username: data.username, name: data.name }
      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(USER_KEY, JSON.stringify(this.profile))
      return data
    },
    logout() {
      this.token = ''
      this.profile = { id: null, username: '', name: '' }
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    },
  },
})
