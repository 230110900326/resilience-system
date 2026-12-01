<template>
  <div class="login-page">
    <!-- ============ 左：品牌舞台 ============ -->
    <section class="stage" aria-label="心韧训练品牌介绍">
      <div class="stage-texture" aria-hidden="true"></div>
      <div class="stage-inner">
        <header class="stage-head">
          <div class="brand">
            <svg class="brand-mark" viewBox="0 0 24 24" fill="none" stroke="currentColor"
                 stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
              <path d="M12 21s-7-4.5-9-9a5 5 0 0 1 9-3 5 5 0 0 1 9 3c-2 4.5-9 9-9 9z" />
              <path d="M8.5 11h2l1.2-2.5 1.6 4 1.2-1.5h1.5" />
            </svg>
            <span class="brand-word">心韧训练</span>
            <span class="brand-en">RESILIENCE TRAINING</span>
          </div>
          <span class="stage-est">教育辅助 · 情境化韧性练习</span>
        </header>

        <div class="stage-main">
          <p class="stage-eyebrow">结构化梳理 · 个性化训练计划</p>
          <h1 class="stage-title">让韧性<br />在情境中生长</h1>
          <p class="stage-lead">五步梳理你的处境与想法，生成属于你的七日训练计划。</p>
          <p class="stage-intro">学业压力 × 人际冲突 × 竞争取舍 × 计划变化 × 就业压力</p>

          <figure class="hero">
            <div class="hero-illus" aria-hidden="true">
              <div class="ring r1"></div>
              <div class="ring r2"></div>
              <div class="ring r3"></div>
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.2"
                   stroke-linecap="round" stroke-linejoin="round">
                <path d="M12 21s-7-4.5-9-9a5 5 0 0 1 9-3 5 5 0 0 1 9 3c-2 4.5-9 9-9 9z" />
              </svg>
            </div>
            <figcaption class="hero-cap">
              <span class="hero-cap-dot" aria-hidden="true"></span>
              基于知识图谱推理 · 简单规则推荐先行
            </figcaption>
          </figure>
        </div>

        <footer class="stage-features" aria-label="平台核心功能">
          <div class="feature">
            <el-icon><Compass /></el-icon>
            <span>五步情境梳理</span>
          </div>
          <div class="feature">
            <el-icon><Calendar /></el-icon>
            <span>七日训练计划</span>
          </div>
          <div class="feature">
            <el-icon><Reading /></el-icon>
            <span>知识库浏览</span>
          </div>
        </footer>
      </div>
    </section>

    <!-- ============ 右：登录卡片 ============ -->
    <section class="panel">
      <div class="login-card">
        <h2 class="card-title">欢迎来到心韧训练</h2>
        <p class="card-sub">登录后开始你的心理韧性情境训练</p>

        <form @submit.prevent="doLogin" novalidate>
          <div class="field">
            <label class="field-label" for="lg-user">用户名</label>
            <el-input id="lg-user" v-model="loginForm.username" placeholder="请输入用户名" autocomplete="username">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </div>

          <div class="field">
            <label class="field-label" for="lg-pwd">密码</label>
            <el-input id="lg-pwd" v-model="loginForm.password" type="password" placeholder="请输入密码"
                      show-password autocomplete="current-password">
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </div>

          <button type="submit" class="submit-btn" :disabled="loading">
            {{ loading ? '正在进入…' : '进入系统' }}
          </button>
        </form>

        <p class="legal">
          学生还没有账号？
          <router-link to="/register" class="text-link">注册学生账号</router-link>
          <span class="legal-sep">·</span>
          其他角色账号请联系系统管理员开通
        </p>
        <p class="disclaim">本系统为教育辅助工具，不构成心理测评或诊疗建议。</p>
      </div>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from '../utils/element'
import api from '../api'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const loginForm = reactive({ username: '', password: '' })

async function doLogin() {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await api.post('/auth/login', loginForm)
    auth.saveLogin(res.data)
    ElMessage.success(`欢迎回来，${res.data.user.realName || res.data.user.username}`)
    router.push(auth.isAdmin ? '/admin' : '/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 56fr 44fr;
  background: var(--bg);
  color: var(--ink);
}

/* ================= 左：品牌舞台 ================= */
.stage {
  position: relative;
  min-width: 0;
  background: var(--primary-deep);
  color: #eef6f4;
  overflow: hidden;
  display: flex;
}
.stage-texture {
  position: absolute;
  inset: 0;
  pointer-events: none;
  opacity: .55;
  background-image:
    repeating-linear-gradient(52deg, rgba(255, 255, 255, .02) 0 1px, transparent 1px 5px),
    radial-gradient(120% 80% at 12% 8%, rgba(74, 111, 165, .22), transparent 62%);
}
.stage-inner {
  position: relative;
  z-index: 2;
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  padding: 44px clamp(40px, 5.2vw, 76px) 40px;
}
.stage-head { display: flex; align-items: center; justify-content: space-between; gap: 20px; }
.brand { display: flex; align-items: center; gap: 10px; }
.brand-mark { width: 26px; height: 26px; color: #9fd6cf; flex: none; }
.brand-word {
  font-family: var(--font-serif);
  font-size: 23px;
  font-weight: 700;
  letter-spacing: .14em;
  color: #f2faf8;
  line-height: 1;
}
.brand-en {
  margin-left: 4px;
  padding-left: 12px;
  border-left: 1px solid rgba(159, 214, 207, .4);
  font-size: 9px;
  letter-spacing: .26em;
  color: rgba(159, 214, 207, .92);
  line-height: 1.5;
  white-space: nowrap;
}
.stage-est {
  font-size: 10.5px;
  letter-spacing: .16em;
  color: rgba(255, 255, 255, .42);
  white-space: nowrap;
}
.stage-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding-top: clamp(28px, 5vh, 58px);
}
.stage-eyebrow {
  margin: 0 0 16px;
  font-size: 11px;
  letter-spacing: .34em;
  color: rgba(159, 214, 207, .9);
}
.stage-title {
  margin: 0;
  font-family: var(--font-serif);
  font-size: clamp(34px, 3.6vw, 50px);
  font-weight: 700;
  line-height: 1.24;
  letter-spacing: .03em;
  color: #f6fbfa;
}
.stage-lead {
  margin: 18px 0 0;
  font-size: 15px;
  line-height: 1.7;
  color: rgba(255, 255, 255, .82);
}
.stage-intro {
  margin: 8px 0 0;
  font-size: 12.5px;
  line-height: 1.7;
  color: rgba(255, 255, 255, .5);
  letter-spacing: .04em;
}
.hero {
  position: relative;
  margin: 30px 0 0;
  border-radius: 14px;
  overflow: hidden;
  background: #154a44;
  border: 1px solid rgba(159, 214, 207, .16);
  box-shadow: 0 22px 48px rgba(10, 36, 32, .34);
  padding: 34px 0 30px;
}
.hero-illus {
  position: relative;
  height: 170px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.hero-illus svg { width: 92px; height: 92px; color: #9fd6cf; position: relative; z-index: 2; }
.ring {
  position: absolute;
  border-radius: 50%;
  border: 1px solid rgba(159, 214, 207, .28);
  animation: breathe 5s var(--ease) infinite;
}
.ring.r1 { width: 130px; height: 130px; }
.ring.r2 { width: 190px; height: 190px; animation-delay: .6s; border-color: rgba(159, 214, 207, .18); }
.ring.r3 { width: 250px; height: 250px; animation-delay: 1.2s; border-color: rgba(159, 214, 207, .1); }
@keyframes breathe {
  0%, 100% { transform: scale(1); opacity: .8; }
  50% { transform: scale(1.06); opacity: .45; }
}
.hero-cap {
  margin: 18px auto 0;
  display: flex;
  width: fit-content;
  align-items: center;
  gap: 7px;
  height: 26px;
  padding: 0 12px;
  border-radius: 999px;
  background: rgba(9, 34, 30, .48);
  font-size: 10.5px;
  letter-spacing: .1em;
  color: rgba(255, 255, 255, .9);
}
.hero-cap-dot { width: 5px; height: 5px; border-radius: 50%; background: #9fd6cf; }
.stage-features {
  display: flex;
  align-items: center;
  margin-top: 26px;
  padding-top: 18px;
  border-top: 1px solid rgba(255, 255, 255, .13);
}
.feature {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 9px;
  font-size: 12.5px;
  color: rgba(255, 255, 255, .74);
  letter-spacing: .04em;
}
.feature .el-icon { color: rgba(159, 214, 207, .92); font-size: 17px; }
.feature + .feature { border-left: 1px solid rgba(255, 255, 255, .09); padding-left: clamp(14px, 2vw, 26px); }

/* ================= 右：登录卡片 ================= */
.panel {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 0;
  padding: 48px 32px;
  background: var(--bg);
}
.login-card {
  width: 100%;
  max-width: 380px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 34px 32px 26px;
  box-shadow: 0 18px 44px rgba(28, 43, 41, .09), 0 2px 6px rgba(28, 43, 41, .04);
  --el-border-radius-base: 10px;
  --el-font-family: var(--font-sans);
}
.card-title {
  margin: 0;
  font-family: var(--font-serif);
  font-size: 25px;
  font-weight: 700;
  line-height: 1.3;
  color: var(--primary-deep);
}
.card-sub {
  margin: 8px 0 24px;
  font-size: 12.5px;
  line-height: 1.6;
  color: var(--ink-3);
}
.field + .field { margin-top: 15px; }
.field-label {
  display: block;
  margin-bottom: 7px;
  font-size: 12px;
  font-weight: 500;
  letter-spacing: .03em;
  color: var(--ink-2);
}
.login-card :deep(.el-input__wrapper) {
  height: 46px;
  padding: 0 12px;
  border-radius: 10px;
  background: var(--surface-sunken);
  box-shadow: 0 0 0 1px var(--line) inset;
  transition: box-shadow .18s ease, background .18s ease;
}
.login-card :deep(.el-input__wrapper.is-focus) {
  background: #fff;
  box-shadow: 0 0 0 1.5px var(--primary) inset;
}
.login-card :deep(.el-input__inner) { height: 46px; font-size: 13.5px; }
.submit-btn {
  width: 100%;
  height: 48px;
  margin-top: 24px;
  border: 0;
  border-radius: 10px;
  background: var(--primary);
  color: #f4faf9;
  font-family: var(--font-sans);
  font-size: 14.5px;
  font-weight: 500;
  letter-spacing: .1em;
  cursor: pointer;
  box-shadow: 0 10px 22px rgba(42, 122, 114, .22);
  transition: background .2s ease, box-shadow .2s ease, transform .12s ease;
}
.submit-btn:hover:not(:disabled) { background: var(--primary-deep); }
.submit-btn:disabled { cursor: default; opacity: .72; }
.legal {
  margin: 18px 0 0;
  padding-top: 14px;
  border-top: 1px solid var(--line-soft);
  font-size: 11.5px;
  line-height: 1.9;
  color: var(--ink-3);
  text-align: center;
}
.text-link { color: var(--primary); font-size: 11.5px; text-decoration: none; }
.text-link:hover { text-decoration: underline; text-underline-offset: 3px; }
.legal-sep { margin: 0 6px; color: var(--line-strong); }
.disclaim {
  margin: 10px 0 0;
  font-size: 11px;
  line-height: 1.7;
  color: var(--ink-3);
  text-align: center;
}

@media (max-width: 900px) {
  .login-page { grid-template-columns: 1fr; }
  .stage-inner { min-height: auto; max-width: 720px; margin-inline: auto; padding: 26px 22px 24px; }
  .hero { margin-top: 18px; }
  .panel { padding: 26px 18px 42px; }
}
</style>
