<template>
  <div class="page-box">
    <div class="toolbar card">
      <span class="dim">情境（五类种子：学业压力 / 人际冲突 / 竞争取舍 / 计划变化 / 就业压力）的维护入口，展开行可维护场景与问题表现选项</span>
      <el-button type="primary" :icon="Plus" @click="openScenario()">新建情境</el-button>
    </div>

    <div class="card table-card">
      <el-table :data="scenarios" v-loading="loading" row-key="id">
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="expand-body">
              <!-- 场景维护 -->
              <div class="expand-block">
                <div class="expand-head">
                  <b>场景（{{ (row.scenes || []).length }}）</b>
                  <el-button size="small" type="primary" plain :icon="Plus" @click="openScene(row)">添加场景</el-button>
                </div>
                <el-table :data="row.scenes || []" size="small" border>
                  <el-table-column prop="title" label="场景标题" min-width="180" />
                  <el-table-column prop="description" label="描述" min-width="220" />
                  <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
                  <el-table-column label="操作" width="130">
                    <template #default="scope">
                      <el-button link type="primary" size="small" @click="openScene(row, scope.row)">编辑</el-button>
                      <el-button link type="danger" size="small" @click="removeScene(row, scope.row)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>

              <!-- 问题表现选项维护 -->
              <div class="expand-block">
                <div class="expand-head">
                  <b>问题表现选项（{{ (row.problemItems || []).length }}）</b>
                  <el-button size="small" type="primary" plain :icon="Plus" @click="openProblem(row)">添加选项</el-button>
                </div>
                <el-table :data="row.problemItems || []" size="small" border>
                  <el-table-column prop="content" label="选项内容" min-width="320" />
                  <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
                  <el-table-column label="操作" width="130">
                    <template #default="scope">
                      <el-button link type="primary" size="small" @click="openProblem(row, scope.row)">编辑</el-button>
                      <el-button link type="danger" size="small" @click="removeProblem(row, scope.row)">删除</el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="code" label="编码" width="110" />
        <el-table-column prop="name" label="情境名称" width="160" />
        <el-table-column prop="description" label="描述" min-width="240" />
        <el-table-column prop="sortOrder" label="排序" width="70" align="center" />
        <el-table-column label="启用" width="90">
          <template #default="{ row }">
            <el-switch v-model="row.enabled" :active-value="1" :inactive-value="0"
                       @change="toggleEnabled(row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openScenario(row)">编辑</el-button>
            <el-button link type="danger" @click="removeScenario(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 情境对话框 -->
    <el-dialog v-model="scVisible" :title="scForm.id ? '编辑情境' : '新建情境'" width="480px" @closed="resetSc">
      <el-form label-width="90px">
        <el-form-item label="编码" required>
          <el-input v-model="scForm.code" placeholder="如 ACAD / INTER / COMP / PLAN / CAREER" maxlength="20"
                    :disabled="!!scForm.id" />
        </el-form-item>
        <el-form-item label="名称" required>
          <el-input v-model="scForm.name" maxlength="50" placeholder="如 学业压力" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="scForm.description" type="textarea" :rows="3" maxlength="500" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="scForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="scForm.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveScenario">保存</el-button>
      </template>
    </el-dialog>

    <!-- 场景对话框 -->
    <el-dialog v-model="sceneVisible" :title="sceneForm.id ? '编辑场景' : '添加场景'" width="460px" @closed="resetScene">
      <el-form label-width="90px">
        <el-form-item label="场景标题" required>
          <el-input v-model="sceneForm.title" maxlength="100" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="sceneForm.description" type="textarea" :rows="3" maxlength="500" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="sceneForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="sceneForm.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sceneVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveScene">保存</el-button>
      </template>
    </el-dialog>

    <!-- 问题选项对话框 -->
    <el-dialog v-model="probVisible" :title="probForm.id ? '编辑选项' : '添加选项'" width="460px" @closed="resetProb">
      <el-form label-width="90px">
        <el-form-item label="选项内容" required>
          <el-input v-model="probForm.content" type="textarea" :rows="2" maxlength="200" placeholder="如：入睡困难、上课注意力涣散" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="probForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="probVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveProblem">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from '../../utils/element'
import api from '../../api'
import { confirmDanger } from '../../utils/confirm'

const scenarios = ref([])
const loading = ref(false)
const saving = ref(false)

const scVisible = ref(false)
const scForm = reactive({ id: null, code: '', name: '', description: '', sortOrder: 0, enabled: 1 })

const sceneVisible = ref(false)
let sceneScenarioId = null
const sceneForm = reactive({ id: null, title: '', description: '', sortOrder: 0, enabled: 1 })

const probVisible = ref(false)
let probScenarioId = null
const probForm = reactive({ id: null, content: '', sortOrder: 0 })

function openScenario(row) {
  if (row) Object.assign(scForm, { id: row.id, code: row.code, name: row.name, description: row.description || '', sortOrder: row.sortOrder ?? 0, enabled: row.enabled ?? 1 })
  scVisible.value = true
}
function resetSc() { Object.assign(scForm, { id: null, code: '', name: '', description: '', sortOrder: 0, enabled: 1 }) }

async function saveScenario() {
  if (!scForm.code.trim() || !scForm.name.trim()) {
    ElMessage.warning('请填写情境编码与名称')
    return
  }
  saving.value = true
  try {
    if (scForm.id) {
      await api.put(`/admin/scenarios/${scForm.id}`, { ...scForm })
    } else {
      await api.post('/admin/scenarios', { ...scForm })
    }
    ElMessage.success('已保存')
    scVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function removeScenario(row) {
  const ok = await confirmDanger(`确认删除情境「${row.name}」吗？其下场景与问题选项可能一并失效。`)
  if (!ok) return
  await api.delete(`/admin/scenarios/${row.id}`)
  ElMessage.success('已删除')
  load()
}

async function toggleEnabled(row) {
  try {
    await api.put(`/admin/scenarios/${row.id}`, { ...row })
    ElMessage.success(row.enabled === 1 ? '已启用' : '已停用')
  } catch (e) {
    load()
  }
}

/* ---------- 场景维护：POST/PUT/DELETE /admin/scenarios/{id}/scenes(/{sceneId}) ---------- */
function openScene(scenario, row) {
  sceneScenarioId = scenario.id
  if (row) Object.assign(sceneForm, { id: row.id, title: row.title, description: row.description || '', sortOrder: row.sortOrder ?? 0, enabled: row.enabled ?? 1 })
  sceneVisible.value = true
}
function resetScene() { Object.assign(sceneForm, { id: null, title: '', description: '', sortOrder: 0, enabled: 1 }) }

async function saveScene() {
  if (!sceneForm.title.trim()) {
    ElMessage.warning('请填写场景标题')
    return
  }
  saving.value = true
  try {
    const base = `/admin/scenarios/${sceneScenarioId}/scenes`
    if (sceneForm.id) {
      await api.put(`${base}/${sceneForm.id}`, { ...sceneForm })
    } else {
      await api.post(base, { ...sceneForm })
    }
    ElMessage.success('已保存')
    sceneVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function removeScene(scenario, row) {
  const ok = await confirmDanger(`确认删除场景「${row.title}」吗？`)
  if (!ok) return
  await api.delete(`/admin/scenarios/${scenario.id}/scenes/${row.id}`)
  ElMessage.success('已删除')
  load()
}

/* ---------- 问题选项维护：POST/PUT/DELETE /admin/scenarios/{id}/problems(/{problemId}) ---------- */
function openProblem(scenario, row) {
  probScenarioId = scenario.id
  if (row) Object.assign(probForm, { id: row.id, content: row.content, sortOrder: row.sortOrder ?? 0 })
  probVisible.value = true
}
function resetProb() { Object.assign(probForm, { id: null, content: '', sortOrder: 0 }) }

async function saveProblem() {
  if (!probForm.content.trim()) {
    ElMessage.warning('请填写选项内容')
    return
  }
  saving.value = true
  try {
    const base = `/admin/scenarios/${probScenarioId}/problems`
    if (probForm.id) {
      await api.put(`${base}/${probForm.id}`, { ...probForm })
    } else {
      await api.post(base, { ...probForm })
    }
    ElMessage.success('已保存')
    probVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function removeProblem(scenario, row) {
  const ok = await confirmDanger(`确认删除问题表现选项「${row.content}」吗？`)
  if (!ok) return
  await api.delete(`/admin/scenarios/${scenario.id}/problems/${row.id}`)
  ElMessage.success('已删除')
  load()
}

async function load() {
  loading.value = true
  try {
    const res = await api.get('/admin/scenarios')
    // 管理端返回全量（含停用），records 兜底为直接数组
    scenarios.value = res.data.records || res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-box { display: flex; flex-direction: column; gap: 16px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; padding: 14px 18px; gap: 14px; }
.dim { color: var(--ink-3); font-size: 12.5px; }
.table-card { padding: 8px 16px 16px; }
.expand-body {
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 6px 12px 10px 48px;
  background: var(--surface-sunken);
}
.expand-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}
.expand-head b { font-size: 13.5px; color: var(--primary-deep); }
</style>
