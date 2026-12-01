<template>
  <div class="reg-page">
    <div class="reg-card">
      <div class="reg-head">
        <h1 class="reg-title">注册学生账号</h1>
        <p class="reg-sub">仅学生可自助注册；辅导员、心理教师、内容管理员、系统管理员账号由系统管理员开通。</p>
      </div>

      <form @submit.prevent="doRegister" novalidate>
        <div class="field">
          <label class="field-label" for="rg-user">用户名</label>
          <el-input id="rg-user" v-model="form.username" placeholder="字母或数字，4-20 位，注册后不可更改" maxlength="20" autocomplete="username">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </div>

        <div class="field">
          <label class="field-label" for="rg-name">姓名</label>
          <el-input id="rg-name" v-model="form.realName" placeholder="真实姓名" maxlength="50" autocomplete="name">
            <template #prefix><el-icon><UserFilled /></el-icon></template>
          </el-input>
        </div>

        <div class="field">
          <label class="field-label" for="rg-pwd">密码</label>
          <el-input id="rg-pwd" v-model="form.password" type="password" placeholder="至少 6 位" show-password maxlength="32" autocomplete="new-password">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </div>

        <div class="field">
          <label class="field-label" for="rg-pwd2">确认密码</label>
          <el-input id="rg-pwd2" v-model="confirmPwd" type="password" placeholder="再次输入密码" show-password maxlength="32" autocomplete="new-password">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </div>

        <div class="field">
          <label class="field-label" for="rg-mail">邮箱（选填）</label>
          <el-input id="rg-mail" v-model="form.email" placeholder="可用于找回密码等通知" maxlength="100" autocomplete="email">
            <template #prefix><el-icon><Message /></el-icon></template>
          </el-input>
        </div>

        <button type="submit" class="submit-btn" :disabled="loading">
          {{ loading ? '正在注册…' : '注册并登录' }}
        </button>
      </form>

      <p class="foot">
        已有账号？
        <router-link to="/login" class="text-link">返回登录</router-link>
      </p>
      <p class="disclaim">本系统为教育辅助工具，不构成心理测评或诊疗建议；如需专业帮助请联系学校心理咨询中心。</p>
    </div>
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
const confirmPwd = ref('')
const form = reactive({ username: '', password: '', realName: '', email: '' })

async function doRegister() {
  const username = form.username.trim()
  const realName = form.realName.trim()
  if (!username || !realName || !form.password) {
    ElMessage.warning('请填写用户名、姓名和密码')
    return
  }
  if (!/^[0-9A-Za-z_-]{4,20}$/.test(username)) {
    ElMessage.warning('用户名需为 4-20 位字母、数字、下划线或短横线')
    return
  }
  if (form.password.length < 6) {
    ElMessage.warning('密码至少 6 位')
    return
  }
  if (form.password !== confirmPwd.value) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  const email = form.email.trim()
  if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    ElMessage.warning('请输入正确的邮箱地址')
    return
  }
  loading.value = true
  try {
    const res = await api.post('/auth/register', {
      username, password: form.password, realName, email: email || undefined
    })
    auth.saveLogin(res.data)
    ElMessage.success('注册成功，欢迎使用心韧训练')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.reg-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 18px;
  background:
    radial-gradient(90% 60% at 10% 0%, rgba(42, 122, 114, .08), transparent 60%),
    var(--bg);
}
.reg-card {
  width: 100%;
  max-width: 420px;
  background: var(--surface);
  border: 1px solid var(--line);
  border-radius: 14px;
  padding: 34px 32px 24px;
  box-shadow: 0 18px 44px rgba(28, 43, 41, .09);
}
.reg-title {
  margin: 0;
  font-family: var(--font-serif);
  font-size: 24px;
  color: var(--primary-deep);
}
.reg-sub {
  margin: 8px 0 22px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--ink-3);
}
.field + .field { margin-top: 14px; }
.field-label {
  display: block;
  margin-bottom: 6px;
  font-size: 12px;
  font-weight: 500;
  color: var(--ink-2);
}
.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 22px;
  border: 0;
  border-radius: 10px;
  background: var(--primary);
  color: #f4faf9;
  font-size: 14.5px;
  font-weight: 500;
  letter-spacing: .1em;
  cursor: pointer;
  transition: background .2s ease;
}
.submit-btn:hover:not(:disabled) { background: var(--primary-deep); }
.submit-btn:disabled { cursor: default; opacity: .72; }
.foot {
  margin: 16px 0 0;
  padding-top: 14px;
  border-top: 1px solid var(--line-soft);
  font-size: 12.5px;
  color: var(--ink-2);
  text-align: center;
}
.text-link { color: var(--primary); text-decoration: none; }
.text-link:hover { text-decoration: underline; text-underline-offset: 3px; }
.disclaim {
  margin: 10px 0 0;
  font-size: 11px;
  line-height: 1.7;
  color: var(--ink-3);
  text-align: center;
}
</style>
