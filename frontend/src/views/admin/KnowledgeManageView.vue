<template>
  <div class="page-box">
    <div class="toolbar card">
      <div class="filters">
        <el-input v-model="keyword" placeholder="编码 / 标题" clearable style="width: 220px"
                  :prefix-icon="Search" @keyup.enter="search" @clear="search" />
        <el-input v-model="catFilter" placeholder="知识分类" clearable style="width: 150px"
                  @keyup.enter="search" @clear="search" />
        <el-select v-model="status" placeholder="状态" clearable style="width: 140px" @change="search">
          <el-option v-for="(v, k) in STATUS" :key="k" :label="v" :value="k" />
        </el-select>
      </div>
      <el-button v-if="isContentAdmin" type="primary" :icon="Plus" @click="openForm()">新建知识条目</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="code" label="编码" width="120" />
        <el-table-column prop="title" label="知识标题" min-width="180" />
        <el-table-column prop="category" label="分类" width="120">
          <template #default="{ row }">{{ row.category || '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span class="badge" :class="statusClass(row.status)">{{ STATUS[row.status] || row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column label="适用情境" min-width="130">
          <template #default="{ row }">{{ codesText(row.scenarioCodes) }}</template>
        </el-table-column>
        <el-table-column label="来源" min-width="170">
          <template #default="{ row }">{{ row.sourceName || '—' }}</template>
        </el-table-column>
        <el-table-column label="等级" width="70">
          <template #default="{ row }">
            <span class="badge" :class="levelClass(row.sourceLevel)">{{ row.sourceLevel || 'B' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <template v-if="isContentAdmin">
              <el-button v-if="['DRAFT', 'REJECTED', 'PENDING'].includes(row.status)" link type="primary" @click="openForm(row)">编辑</el-button>
              <el-button v-if="['DRAFT', 'REJECTED'].includes(row.status)" link type="warning" @click="submit(row)">提交送审</el-button>
            </template>
            <template v-if="isPsyTeacher">
              <el-button v-if="row.status === 'PENDING'" link type="success" @click="review(row, true)">通过</el-button>
              <el-button v-if="row.status === 'PENDING'" link type="danger" @click="review(row, false)">驳回</el-button>
              <el-button v-if="row.status === 'DRAFT'" link type="success" @click="publish(row)">发布</el-button>
            </template>
            <el-button v-if="row.status === 'PUBLISHED' && (isContentAdmin || isPsyTeacher)" link type="warning" @click="offline(row)">下架</el-button>
            <el-button v-if="isContentAdmin && ['DRAFT', 'REJECTED'].includes(row.status)" link type="danger" @click="remove(row)">删除</el-button>
            <span v-if="!rowActions(row)" class="dim">—</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total"
                       layout="total, prev, pager, next" background @current-change="load" />
      </div>
    </div>

    <!-- 新建 / 编辑 -->
    <el-dialog v-model="formVisible" :title="form.id ? '编辑知识条目' : '新建知识条目'" width="640px" @closed="resetForm">
      <el-form label-width="100px">
        <el-form-item label="编码" required>
          <el-input v-model="form.code" maxlength="30" placeholder="唯一编码，如 K-COPE-01" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="知识标题" required>
          <el-input v-model="form.title" maxlength="100" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="form.category" maxlength="50" placeholder="如 情绪调节 / 认知重构" />
        </el-form-item>
        <el-form-item label="适用情境">
          <el-select v-model="form.scenarioCodes" multiple placeholder="可多选，留空为通用" style="width: 100%">
            <el-option v-for="s in SCENARIOS" :key="s.value" :label="s.label" :value="s.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="form.content" type="textarea" :rows="6" maxlength="5000" show-word-limit />
        </el-form-item>
        <el-form-item label="来源名称">
          <el-input v-model="form.sourceName" maxlength="200" />
        </el-form-item>
        <el-form-item label="可信等级">
          <el-radio-group v-model="form.sourceLevel">
            <el-radio value="A">A 权威指南</el-radio>
            <el-radio value="B">B 教材机构科普</el-radio>
            <el-radio value="C">C 一般资料</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 驳回意见 -->
    <el-dialog v-model="rejectVisible" title="驳回意见" width="420px">
      <el-input v-model="rejectComment" type="textarea" :rows="3" maxlength="500" placeholder="请填写驳回原因" />
      <template #footer>
        <el-button @click="rejectVisible = false">取消</el-button>
        <el-button type="danger" :loading="saving" @click="doReject">确认驳回</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage } from '../../utils/element'
import api from '../../api'
import { useAuthStore } from '../../stores/auth'
import { confirmAction, confirmDanger } from '../../utils/confirm'

const auth = useAuthStore()
const isContentAdmin = computed(() => auth.role === 'CONTENT_ADMIN' || auth.role === 'SYS_ADMIN')
const isPsyTeacher = computed(() => auth.role === 'PSY_TEACHER' || auth.role === 'SYS_ADMIN')

const STATUS = { DRAFT: '草稿', PENDING: '待审', PUBLISHED: '已发布', REJECTED: '已驳回' }
const SCENARIOS = [
  { value: 'ACAD', label: '学业压力' },
  { value: 'INTER', label: '人际冲突' },
  { value: 'COMP', label: '竞争失利' },
  { value: 'PLAN', label: '计划变化' },
  { value: 'CAREER', label: '就业压力' }
]
const SCENE_NAMES = { ACAD: '学业压力', INTER: '人际冲突', COMP: '竞争失利', PLAN: '计划变化', CAREER: '就业压力' }
function codesText(v) {
  const arr = Array.isArray(v) ? v : []
  return arr.length ? arr.map(c => SCENE_NAMES[c] || c).join('、') : '通用'
}
function statusClass(s) { return { DRAFT: 'gray', PENDING: 'warn', PUBLISHED: 'ok', REJECTED: 'danger' }[s] || 'gray' }
function levelClass(l) { return { A: 'ok', B: 'info', C: 'gray' }[l] || 'gray' }

const keyword = ref('')
const catFilter = ref('')
const status = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const records = ref([])
const loading = ref(false)
const saving = ref(false)

const formVisible = ref(false)
const form = reactive({
  id: null, code: '', title: '', category: '', scenarioCodes: [],
  content: '', sourceName: '', sourceLevel: 'B'
})

const rejectVisible = ref(false)
const rejectComment = ref('')
let rejectId = null

function rowActions(row) {
  if (isContentAdmin.value && ['DRAFT', 'REJECTED', 'PENDING'].includes(row.status)) return true
  if (isPsyTeacher.value && ['PENDING', 'DRAFT', 'PUBLISHED'].includes(row.status)) return true
  return false
}

function openForm(row) {
  if (row) {
    Object.assign(form, {
      id: row.id, code: row.code, title: row.title, category: row.category || '',
      scenarioCodes: Array.isArray(row.scenarioCodes) ? row.scenarioCodes : [],
      content: row.content, sourceName: row.sourceName || '', sourceLevel: row.sourceLevel || 'B'
    })
  }
  formVisible.value = true
}
function resetForm() {
  Object.assign(form, {
    id: null, code: '', title: '', category: '', scenarioCodes: [],
    content: '', sourceName: '', sourceLevel: 'B'
  })
}

async function save() {
  if (!form.code.trim() || !form.title.trim() || !form.content.trim()) {
    ElMessage.warning('请填写编码、标题与内容')
    return
  }
  saving.value = true
  try {
    if (form.id) {
      await api.put(`/admin/knowledge/${form.id}`, { ...form })
    } else {
      await api.post('/admin/knowledge', { ...form })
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

async function submit(row) {
  const ok = await confirmAction(`确认将知识「${row.title}」提交送审吗？`, '提交送审', { confirmButtonText: '确认提交' })
  if (!ok) return
  await api.post(`/admin/knowledge/${row.id}/submit`)
  ElMessage.success('已提交送审')
  load()
}

async function review(row, approve) {
  if (approve) {
    const ok = await confirmAction(`确认通过知识「${row.title}」的终审并发布吗？`, '终审确认', { confirmButtonText: '确认通过' })
    if (!ok) return
    await api.post(`/admin/knowledge/${row.id}/review`, { approve: true, comment: '' })
    ElMessage.success('已通过并发布')
    load()
  } else {
    rejectId = row.id
    rejectComment.value = ''
    rejectVisible.value = true
  }
}

async function doReject() {
  if (!rejectComment.value.trim()) {
    ElMessage.warning('请填写驳回原因')
    return
  }
  saving.value = true
  try {
    await api.post(`/admin/knowledge/${rejectId}/review`, { approve: false, comment: rejectComment.value })
    ElMessage.success('已驳回')
    rejectVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function publish(row) {
  const ok = await confirmAction(`确认直接发布知识「${row.title}」吗？`, '发布确认', { confirmButtonText: '确认发布' })
  if (!ok) return
  await api.post(`/admin/knowledge/${row.id}/publish`)
  ElMessage.success('已发布')
  load()
}

async function offline(row) {
  const ok = await confirmAction(`确认下架知识「${row.title}」吗？下架后回到草稿状态。`, '下架确认', { confirmButtonText: '确认下架' })
  if (!ok) return
  await api.post(`/admin/knowledge/${row.id}/offline`)
  ElMessage.success('已下架')
  load()
}

async function remove(row) {
  const ok = await confirmDanger(`确认删除知识「${row.title}」吗？`)
  if (!ok) return
  await api.delete(`/admin/knowledge/${row.id}`)
  ElMessage.success('已删除')
  load()
}

function search() { page.value = 1; load() }

async function load() {
  loading.value = true
  try {
    const res = await api.get('/admin/knowledge', {
      params: {
        page: page.value, size,
        keyword: keyword.value || undefined,
        category: catFilter.value || undefined,
        status: status.value || undefined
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
.dim { color: var(--ink-3); font-size: 12.5px; }
.table-card { padding: 8px 16px 16px; }
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
</style>
