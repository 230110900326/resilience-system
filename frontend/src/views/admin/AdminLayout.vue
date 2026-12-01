<template>
  <div class="admin-shell">
    <aside class="sidebar">
      <div class="s-logo">
        <svg class="s-logo-mark" viewBox="0 0 24 24" fill="none" stroke="currentColor"
             stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
          <path d="M12 21s-7-4.5-9-9a5 5 0 0 1 9-3 5 5 0 0 1 9 3c-2 4.5-9 9-9 9z" />
          <path d="M8.5 11h2l1.2-2.5 1.6 4 1.2-1.5h1.5" />
        </svg>
        <div>
          <b>心韧管理台</b>
          <span>Resilience Admin</span>
        </div>
      </div>
      <nav class="s-nav">
        <router-link v-for="item in allowedNavs" :key="item.path" :to="item.path"
                     class="s-link" active-class="on">
          <el-icon><component :is="item.icon" /></el-icon>{{ item.label }}
        </router-link>
      </nav>
      <div class="s-foot">
        <el-button text style="color:#c8d8d4" @click="$router.push('/home')">
          <el-icon><Position /></el-icon>&nbsp;返回学生端
        </el-button>
      </div>
    </aside>

    <div class="admin-body">
      <header class="a-topbar">
        <h3>心理韧性情境训练系统 · 管理后台</h3>
        <div class="a-user">
          <div class="avatar">{{ (auth.user?.realName || '管')[0] }}</div>
          <span>{{ auth.user?.realName || auth.user?.username }}</span>
          <span class="badge info">{{ auth.roleLabel }}</span>
          <el-button text type="danger" @click="logout">退出</el-button>
        </div>
      </header>
      <main class="a-main">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  DataAnalysis, Collection, Notebook, Reading, UserFilled, Setting, Tickets, Position
} from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'
import { confirmAction } from '../../utils/confirm'

const router = useRouter()
const auth = useAuthStore()

// 菜单按当前角色过滤：
//  - 辅导员（COUNSELOR）：只看 Dashboard（仅汇总统计，看不到任何个体记录）
//  - 心理教师（PSY_TEACHER）：Dashboard / 任务审核 / 知识审核 / 规则
//  - 内容管理员（CONTENT_ADMIN）：情境 / 任务 / 知识
//  - 系统管理员（SYS_ADMIN）：全部
const ALL_NAVS = [
  { path: '/admin/dashboard', label: '数据看板', icon: DataAnalysis, roles: ['COUNSELOR', 'PSY_TEACHER', 'CONTENT_ADMIN', 'SYS_ADMIN'] },
  { path: '/admin/scenarios', label: '情境管理', icon: Collection, roles: ['CONTENT_ADMIN', 'SYS_ADMIN'] },
  { path: '/admin/tasks', label: '任务管理', icon: Notebook, roles: ['PSY_TEACHER', 'CONTENT_ADMIN', 'SYS_ADMIN'] },
  { path: '/admin/knowledge', label: '知识管理', icon: Reading, roles: ['PSY_TEACHER', 'CONTENT_ADMIN', 'SYS_ADMIN'] },
  { path: '/admin/users', label: '用户管理', icon: UserFilled, roles: ['SYS_ADMIN'] },
  { path: '/admin/rules', label: '规则配置', icon: Setting, roles: ['PSY_TEACHER', 'SYS_ADMIN'] },
  { path: '/admin/logs', label: '操作日志', icon: Tickets, roles: ['SYS_ADMIN'] }
]

const allowedNavs = computed(() => ALL_NAVS.filter(n => n.roles.includes(auth.role)))

async function logout() {
  const ok = await confirmAction('确认退出管理后台吗？', '退出登录', { confirmButtonText: '确认退出' })
  if (!ok) return
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.admin-shell { display: flex; min-height: 100vh; }
.sidebar {
  width: 224px;
  min-width: 224px;
  background: linear-gradient(180deg, #143631, #1d2b29);
  color: #d9e6e3;
  display: flex;
  flex-direction: column;
  position: sticky;
  top: 0;
  height: 100vh;
}
.s-logo {
  display: flex;
  gap: 12px;
  align-items: center;
  padding: 24px 22px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, .08);
}
.s-logo b { display: block; font-size: 15.5px; letter-spacing: 1px; color: #f0f7f6; }
.s-logo-mark { width: 28px; height: 28px; color: #8fd0c8; flex: none; }
.s-logo span { font-size: 11px; opacity: .55; letter-spacing: 2px; }
.s-nav { flex: 1; padding: 14px 12px; display: flex; flex-direction: column; gap: 4px; }
.s-link {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 11px 16px;
  border-radius: 10px;
  color: #c3d5d1;
  text-decoration: none;
  font-size: 13.5px;
  transition: all .2s;
}
.s-link:hover { background: rgba(255, 255, 255, .07); color: #fff; }
.s-link.on {
  background: var(--primary);
  color: #fff;
  box-shadow: 0 6px 16px rgba(42, 122, 114, .4);
}
.s-foot { padding: 16px 18px; border-top: 1px solid rgba(255, 255, 255, .08); }
.admin-body { flex: 1; display: flex; flex-direction: column; min-width: 0; }
.a-topbar {
  height: 58px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  background: rgba(255, 255, 255, .85);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--line);
  position: sticky;
  top: 0;
  z-index: 10;
}
.a-topbar h3 { margin: 0; font-size: 15px; color: var(--ink-2); font-weight: 600; }
.a-user { display: flex; align-items: center; gap: 10px; font-size: 13.5px; color: var(--ink-2); }
.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}
.a-main { padding: 24px 28px 48px; flex: 1; }
</style>
