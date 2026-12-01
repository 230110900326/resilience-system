import { defineStore } from 'pinia'
import api from '../api'

// 5 类角色：学生 / 辅导员 / 心理教师 / 内容管理员 / 系统管理员
export const ROLES = ['STUDENT', 'COUNSELOR', 'PSY_TEACHER', 'CONTENT_ADMIN', 'SYS_ADMIN']

// 可进入管理端的 4 类角色（学生只能进学生端）
export const ADMIN_ROLES = ['COUNSELOR', 'PSY_TEACHER', 'CONTENT_ADMIN', 'SYS_ADMIN']

export const ROLE_LABELS = {
  STUDENT: '学生',
  COUNSELOR: '辅导员',
  PSY_TEACHER: '心理教师',
  CONTENT_ADMIN: '内容管理员',
  SYS_ADMIN: '系统管理员'
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null')
  }),
  getters: {
    isLoggedIn: (s) => !!s.token,
    role: (s) => s.user?.role || '',
    roleLabel: (s) => ROLE_LABELS[s.user?.role] || s.user?.role || '—',
    // 是否可进入管理端（4 类管理角色之一）
    isAdmin: (s) => ADMIN_ROLES.includes(s.user?.role)
  },
  actions: {
    saveLogin(data) {
      this.token = data.token
      this.user = data.user
      localStorage.setItem('token', data.token)
      localStorage.setItem('user', JSON.stringify(data.user))
    },
    async fetchMe() {
      const res = await api.get('/auth/me')
      this.user = res.data
      localStorage.setItem('user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    }
  }
})
