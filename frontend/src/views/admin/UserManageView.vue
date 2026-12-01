<template>
  <div class="page-box">
    <div class="toolbar card">
      <div class="filters">
        <el-input v-model="keyword" placeholder="用户名 / 姓名" clearable style="width: 200px"
                  :prefix-icon="Search" @keyup.enter="search" @clear="search" />
        <el-select v-model="role" placeholder="角色" clearable style="width: 150px" @change="search">
          <el-option v-for="(v, k) in ROLE_LABELS" :key="k" :label="v" :value="k" />
        </el-select>
        <el-select v-model="status" placeholder="状态" clearable style="width: 120px" @change="search">
          <el-option label="启用" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </div>
      <el-button type="primary" :icon="Plus" @click="openForm()">新建用户</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column label="用户" width="180">
          <template #default="{ row }">
            <div class="u">
              <div class="u-avatar" :class="{ dis: row.status === 0 }">{{ (row.realName || 'U')[0] }}</div>
              <div>
                <b>{{ row.realName || row.username }}</b><br />
                <span class="dim">@{{ row.username }}</span>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="130">
          <template #default="{ row }">
            <span class="badge" :class="row.role === 'STUDENT' ? 'gray' : 'info'">{{ ROLE_LABELS[row.role] || row.role }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="170">
          <template #default="{ row }">{{ row.email || '—' }}</template>
        </el-table-column>
        <el-table-column label="账号状态" width="100">
          <template #default="{ row }">
            <span class="badge" :class="row.status === 1 ? 'ok' : 'danger'">{{ row.status === 1 ? '正常' : '已禁用' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="150">
          <template #default="{ row }">{{ fmt(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openForm(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
            <el-button link :type="row.status === 1 ? 'danger' : 'success'" @click="toggle(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total"
                       layout="total, prev, pager, next" background @current-change="load" />
      </div>
    </div>

    <!-- 新建 / 编辑用户 -->
    <el-dialog v-model="formVisible" :title="form.id ? '编辑用户' : '新建用户'" width="480px" @closed="resetForm">
      <el-form label-width="90px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" maxlength="50" :disabled="!!form.id" placeholder="登录账号，注册后不可更改" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.realName" maxlength="50" />
        </el-form-item>
        <el-form-item label="角色" required>
          <el-select v-model="form.role" placeholder="选择角色" style="width: 100%">
            <el-option v-for="(v, k) in ROLE_LABELS" :key="k" :label="v" :value="k" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" maxlength="100" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="初始密码" required>
          <el-input v-model="form.password" type="password" show-password maxlength="32" placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item v-if="form.id" label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码 -->
    <el-dialog v-model="pwdVisible" title="重置密码" width="420px" @closed="resetPwdForm">
      <p class="reset-note">
        为「{{ pwdUser?.realName || pwdUser?.username }}」设置新密码，重置后其原密码立即失效。
      </p>
      <el-input v-model="newPassword" type="password" show-password maxlength="32" placeholder="输入新密码（至少 6 位）" />
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="doResetPwd">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage } from '../../utils/element'
import api from '../../api'
import { ROLE_LABELS } from '../../stores/auth'
import { confirmAction } from '../../utils/confirm'

const keyword = ref('')
const role = ref('')
const status = ref(null)
const page = ref(1)
const size = 10
const total = ref(0)
const records = ref([])
const loading = ref(false)
const saving = ref(false)

const formVisible = ref(false)
const form = reactive({ id: null, username: '', realName: '', role: '', email: '', password: '', status: 1 })

const pwdVisible = ref(false)
const pwdUser = ref(null)
const newPassword = ref('')

function fmt(t) { return (t || '').replace('T', ' ').slice(0, 16) || '—' }

function openForm(row) {
  if (row) {
    Object.assign(form, {
      id: row.id, username: row.username, realName: row.realName, role: row.role,
      email: row.email || '', password: '', status: row.status ?? 1
    })
  }
  formVisible.value = true
}
function resetForm() {
  Object.assign(form, { id: null, username: '', realName: '', role: '', email: '', password: '', status: 1 })
}

async function save() {
  if (!form.username.trim() || !form.realName.trim() || !form.role) {
    ElMessage.warning('请填写用户名、姓名并选择角色')
    return
  }
  if (!form.id && (form.password || '').length < 6) {
    ElMessage.warning('初始密码至少 6 位')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await api.put(`/admin/users/${form.id}`, {
        realName: form.realName, role: form.role, email: form.email || undefined, status: form.status
      })
    } else {
      await api.post('/admin/users', {
        username: form.username.trim(), realName: form.realName.trim(), role: form.role,
        email: form.email || undefined, password: form.password
      })
    }
    ElMessage.success('已保存')
    formVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

/** PUT /admin/users/{id}/password 重置密码 */
function resetPwd(row) {
  pwdUser.value = row
  newPassword.value = ''
  pwdVisible.value = true
}
function resetPwdForm() {
  pwdUser.value = null
  newPassword.value = ''
}
async function doResetPwd() {
  if ((newPassword.value || '').length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  const ok = await confirmAction(
    `确认为「${pwdUser.value?.realName || pwdUser.value?.username}」重置密码吗？原密码将立即失效。`,
    '重置密码确认',
    { confirmButtonText: '确认重置', type: 'warning' }
  )
  if (!ok) return
  saving.value = true
  try {
    await api.put(`/admin/users/${pwdUser.value.id}/password`, { newPassword: newPassword.value })
    ElMessage.success('密码已重置')
    pwdVisible.value = false
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

/** PUT /admin/users/{id} 修改 status 实现禁用/启用 */
async function toggle(row) {
  const disable = row.status === 1
  const ok = await confirmAction(
    disable
      ? `确认禁用用户「${row.realName || row.username}」吗？禁用后该账号将无法登录系统。`
      : `确认恢复用户「${row.realName || row.username}」的登录权限吗？`,
    disable ? '禁用账号确认' : '恢复账号确认',
    { confirmButtonText: disable ? '确认禁用' : '确认恢复', type: disable ? 'error' : 'warning' }
  )
  if (!ok) return
  await api.put(`/admin/users/${row.id}`, { status: disable ? 0 : 1 })
  ElMessage.success(disable ? '已禁用' : '已启用')
  load()
}

function search() { page.value = 1; load() }

async function load() {
  loading.value = true
  try {
    const res = await api.get('/admin/users', {
      params: {
        page: page.value, size,
        keyword: keyword.value || undefined,
        role: role.value || undefined,
        status: status.value ?? undefined
      }
    })
    records.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-box { display: flex; flex-direction: column; gap: 16px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; padding: 14px 18px; gap: 14px; }
.filters { display: flex; align-items: center; gap: 10px; }
.dim { color: var(--ink-3); font-size: 12px; }
.table-card { padding: 8px 16px 16px; }
.u { display: flex; align-items: center; gap: 10px; }
.u-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}
.u-avatar.dis { background: #b2c4c0; }
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
.reset-note {
  margin: 0 0 14px;
  padding: 10px 12px;
  background: var(--primary-softer);
  border-radius: var(--radius);
  font-size: 12.5px;
  color: var(--ink-2);
}
</style>
