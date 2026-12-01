<template>
  <div class="page">
    <p class="section-eyebrow">PROFILE · 个人中心</p>
    <div class="section-head">
      <h2>个人信息</h2>
    </div>

    <div class="profile-grid">
      <!-- 个人信息 -->
      <div class="card info-card">
        <div class="me-head">
          <div class="avatar">{{ initial }}</div>
          <div>
            <b class="me-name">{{ auth.user?.realName || auth.user?.username }}</b>
            <div><span class="badge info">{{ auth.roleLabel }}</span></div>
          </div>
        </div>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="用户名">{{ auth.user?.username || '—' }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ auth.user?.realName || '—' }}</el-descriptions-item>
          <el-descriptions-item label="角色">{{ auth.roleLabel }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ auth.user?.email || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ fmt(auth.user?.createTime) }}</el-descriptions-item>
        </el-descriptions>
        <div class="refresh-row">
          <el-button text :icon="Refresh" @click="refreshMe">刷新信息</el-button>
        </div>
      </div>

      <!-- 修改密码 -->
      <div class="card pwd-card">
        <h3 class="card-h3">修改密码</h3>
        <p class="tip">修改成功后请使用新密码重新登录。</p>
        <el-form label-width="90px">
          <el-form-item label="原密码">
            <el-input v-model="pwdForm.oldPassword" type="password" show-password maxlength="32" placeholder="当前使用的密码" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="pwdForm.newPassword" type="password" show-password maxlength="32" placeholder="至少 6 位" />
          </el-form-item>
          <el-form-item label="确认新密码">
            <el-input v-model="confirmPwd" type="password" show-password maxlength="32" placeholder="再次输入新密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="changePwd">保存修改</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from '../../utils/element'
import api from '../../api'
import { useAuthStore } from '../../stores/auth'
import { confirmAction } from '../../utils/confirm'

const router = useRouter()
const auth = useAuthStore()
const saving = ref(false)
const confirmPwd = ref('')
const pwdForm = reactive({ oldPassword: '', newPassword: '' })

const initial = computed(() => (auth.user?.realName || auth.user?.username || '韧')[0])

function fmt(t) { return (t || '').replace('T', ' ').slice(0, 16) || '—' }

async function refreshMe() {
  await auth.fetchMe()
  ElMessage.success('已刷新')
}

async function changePwd() {
  if (!pwdForm.oldPassword || !pwdForm.newPassword) {
    ElMessage.warning('请填写原密码与新密码')
    return
  }
  if (pwdForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (pwdForm.newPassword !== confirmPwd.value) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  const ok = await confirmAction('确认修改登录密码吗？', '修改密码确认', { confirmButtonText: '确认修改' })
  if (!ok) return
  saving.value = true
  try {
    await api.put('/auth/password', {
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码已修改，请重新登录')
    auth.logout()
    router.push('/login')
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 18px;
  align-items: start;
}
@media (max-width: 900px) { .profile-grid { grid-template-columns: 1fr; } }
.info-card { padding: 24px 26px; }
.me-head { display: flex; align-items: center; gap: 14px; margin-bottom: 18px; }
.avatar {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}
.me-name { font-family: var(--font-serif); font-size: 18px; }
.refresh-row { margin-top: 12px; }
.pwd-card { padding: 24px 26px; }
.card-h3 {
  margin: 0 0 6px;
  font-family: var(--font-serif);
  font-size: 16px;
  color: var(--ink);
}
.tip { margin: 0 0 16px; font-size: 12px; color: var(--ink-3); }
</style>
