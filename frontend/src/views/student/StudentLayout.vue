<template>
  <div class="student-shell">
    <header class="topbar">
      <div class="topbar-inner">
        <router-link to="/home" class="logo">
          <svg class="logo-mark" viewBox="0 0 24 24" fill="none" stroke="currentColor"
               stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M12 21s-7-4.5-9-9a5 5 0 0 1 9-3 5 5 0 0 1 9 3c-2 4.5-9 9-9 9z" />
            <path d="M8.5 11h2l1.2-2.5 1.6 4 1.2-1.5h1.5" />
          </svg>
          <span class="logo-text">心韧训练</span>
        </router-link>

        <nav class="nav" aria-label="主导航">
          <router-link v-for="item in navs" :key="item.path" :to="item.path"
                       class="nav-link" active-class="active">
            <el-icon><component :is="item.icon" /></el-icon>
            <span>{{ item.label }}</span>
          </router-link>
          <router-link v-if="auth.isAdmin" to="/admin" class="nav-link admin-entry">
            <el-icon><DataBoard /></el-icon>
            <span>管理后台</span>
          </router-link>
        </nav>

        <div class="user-area">
          <el-dropdown @command="onCommand" placement="bottom-end">
            <button class="avatar-wrap" type="button" aria-label="账号菜单">
              <span class="avatar" aria-hidden="true">{{ initial }}</span>
              <span class="uname">{{ auth.user?.realName || auth.user?.username }}</span>
              <el-icon class="caret"><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <main class="student-main">
      <router-view v-slot="{ Component }">
        <transition name="fade-slide" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>

    <footer class="student-footer">
      <span class="footer-rule" aria-hidden="true"></span>
      本系统为教育辅助工具，不构成心理测评或诊疗建议；如需专业帮助请联系学校心理咨询中心
    </footer>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Compass, Clock, Reading, User, ArrowDown, DataBoard, SwitchButton } from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'
import { confirmAction } from '../../utils/confirm'

const router = useRouter()
const auth = useAuthStore()

const navs = [
  { path: '/home', label: '情境训练', icon: Compass },
  { path: '/plans', label: '我的计划', icon: Clock },
  { path: '/knowledge', label: '知识库', icon: Reading },
  { path: '/profile', label: '个人中心', icon: User }
]

const initial = computed(() => (auth.user?.realName || auth.user?.username || '韧')[0])

async function onCommand(cmd) {
  if (cmd === 'profile') {
    router.push('/profile')
    return
  }
  if (cmd === 'logout') {
    const ok = await confirmAction('确认退出当前账号吗？', '退出登录', { confirmButtonText: '确认退出' })
    if (!ok) return
    auth.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.student-shell { min-height: 100vh; display: flex; flex-direction: column; }

.topbar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(244, 248, 247, .92);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid var(--line);
}
.topbar-inner {
  max-width: var(--page-max);
  margin: 0 auto;
  padding: 0 var(--page-pad);
  height: 64px;
  display: flex;
  align-items: center;
  gap: var(--sp-8);
}

.logo {
  display: flex;
  align-items: center;
  gap: 9px;
  text-decoration: none;
  flex-shrink: 0;
}
.logo-mark { width: 24px; height: 24px; color: var(--primary); }
.logo-text {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 700;
  letter-spacing: .06em;
  color: var(--primary-deep);
}

.nav { display: flex; align-items: center; gap: var(--sp-6); flex: 1; }
.nav-link {
  position: relative;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 0;
  color: var(--ink-2);
  text-decoration: none;
  font-size: var(--fs-body);
  transition: color var(--dur-fast) var(--ease);
}
.nav-link::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 2px;
  background: var(--primary);
  transform: scaleX(0);
  transform-origin: left center;
  transition: transform var(--dur) var(--ease);
}
.nav-link:hover { color: var(--primary); }
.nav-link:hover::after { transform: scaleX(.5); }
.nav-link.active { color: var(--primary); font-weight: 500; }
.nav-link.active::after { transform: scaleX(1); }
.nav-link .el-icon { font-size: 15px; }

.admin-entry {
  margin-left: auto;
  padding-left: var(--sp-6);
  border-left: 1px solid var(--line);
}
.admin-entry::after { display: none; }

.user-area { margin-left: 0; }
.avatar-wrap {
  display: flex;
  align-items: center;
  gap: 9px;
  cursor: pointer;
  background: none;
  border: none;
  padding: 4px;
  font-family: inherit;
  border-radius: var(--radius-sm);
}
.avatar-wrap:hover .uname { color: var(--primary); }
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
  font-size: 15px;
  flex: none;
}
.uname {
  font-size: var(--fs-body);
  color: var(--ink-2);
  transition: color var(--dur-fast) var(--ease);
}
.caret { font-size: 12px; color: var(--ink-3); }

.student-main { flex: 1; }

.student-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--sp-4);
  color: var(--ink-3);
  font-size: var(--fs-xs);
  letter-spacing: .04em;
  padding: var(--sp-8) var(--page-pad) var(--sp-10);
  text-align: center;
}
.footer-rule {
  width: 28px;
  height: 1px;
  background: var(--line-strong);
  flex: none;
}

@media (max-width: 900px) {
  .topbar-inner { gap: var(--sp-5); height: 58px; }
  .logo-text { display: none; }
  .nav { gap: var(--sp-5); justify-content: center; }
  .nav-link span { display: none; }
  .nav-link .el-icon { font-size: 19px; }
  .uname { display: none; }
}
</style>
