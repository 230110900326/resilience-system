<template>
  <div class="page">
    <p class="section-eyebrow">KNOWLEDGE BASE · 知识与任务</p>
    <div class="section-head">
      <h2>知识库</h2>
      <el-input v-model="keyword" placeholder="关键词搜索" clearable style="width: 260px"
                :prefix-icon="Search" @keyup.enter="search" @clear="search" />
    </div>
    <p class="page-sub">浏览已发布的心理韧性知识与 WHO 五技术训练任务。</p>

    <el-tabs v-model="tab" class="kb-tabs">
      <!-- 知识条目 -->
      <el-tab-pane label="知识条目" name="knowledge">
        <div v-loading="loading" class="kb-list">
          <div v-for="k in knowledge" :key="k.id" class="card kb-item">
            <div class="kb-item-head">
              <b class="kb-title">{{ k.title }}</b>
              <span v-if="k.category" class="badge info">{{ k.category }}</span>
            </div>
            <p class="kb-content">{{ k.content }}</p>
            <div class="kb-foot">
              <span class="dim">来源：{{ k.sourceName || '—' }}</span>
              <span class="badge" :class="levelClass(k.sourceLevel)">可信等级 {{ k.sourceLevel || 'B' }}</span>
            </div>
          </div>
          <el-empty v-if="!loading && !knowledge.length" description="暂无知识条目" />
        </div>
        <div class="pager">
          <el-pagination v-model:current-page="kPage" :page-size="kSize" :total="kTotal"
                         layout="total, prev, pager, next" background @current-change="loadKnowledge" />
        </div>
      </el-tab-pane>

      <!-- 训练任务 -->
      <el-tab-pane label="训练任务" name="tasks">
        <div class="task-filter">
          <el-select v-model="category" placeholder="按技术分类筛选" clearable style="width: 180px" @change="searchTasks">
            <el-option v-for="c in CATEGORIES" :key="c" :label="c" :value="c" />
          </el-select>
        </div>
        <div class="card table-card">
          <el-table :data="tasks" v-loading="loading" stripe>
            <el-table-column prop="title" label="任务标题" min-width="180" />
            <el-table-column label="技术分类" width="120">
              <template #default="{ row }">
                <span class="badge info">{{ row.category }}</span>
              </template>
            </el-table-column>
            <el-table-column label="适用情境" min-width="140">
              <template #default="{ row }">{{ codesText(row.scenarioCodes) }}</template>
            </el-table-column>
            <el-table-column label="适用因素" min-width="140">
              <template #default="{ row }">{{ codesText(row.factorCodes) }}</template>
            </el-table-column>
            <el-table-column label="来源" min-width="160">
              <template #default="{ row }">{{ row.sourceName || '—' }}</template>
            </el-table-column>
            <el-table-column label="等级" width="80">
              <template #default="{ row }">
                <span class="badge" :class="levelClass(row.sourceLevel)">{{ row.sourceLevel || 'B' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="viewTask(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pager">
            <el-pagination v-model:current-page="tPage" :page-size="tSize" :total="tTotal"
                           layout="total, prev, pager, next" background @current-change="loadTasks" />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 任务详情 -->
    <el-dialog v-model="taskVisible" :title="currentTask?.title" width="560px">
      <div class="task-detail" v-if="currentTask">
        <p><span class="d-label">技术分类：</span>{{ currentTask.category }}</p>
        <p><span class="d-label">适用情境：</span>{{ codesText(currentTask.scenarioCodes) }}</p>
        <p><span class="d-label">适用因素：</span>{{ codesText(currentTask.factorCodes) }}</p>
        <p><span class="d-label">来源：</span>{{ currentTask.sourceName || '—' }}（等级 {{ currentTask.sourceLevel || 'B' }}）</p>
        <p class="d-label" style="margin-bottom:4px">任务说明：</p>
        <p class="d-content">{{ currentTask.content }}</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="taskVisible = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { Search } from '@element-plus/icons-vue'
import api from '../../api'

const CATEGORIES = ['接地', '解套', '按价值行动', '善意', '留空间']

const tab = ref('knowledge')
const keyword = ref('')
const loading = ref(false)

// 知识
const knowledge = ref([])
const kPage = ref(1)
const kSize = 8
const kTotal = ref(0)

// 任务
const tasks = ref([])
const tPage = ref(1)
const tSize = 8
const tTotal = ref(0)
const category = ref('')
const taskVisible = ref(false)
const currentTask = ref(null)

function levelClass(l) {
  return { A: 'ok', B: 'info', C: 'gray' }[l] || 'gray'
}
function codesText(v) {
  const arr = Array.isArray(v) ? v : []
  return arr.length ? arr.join('、') : '通用'
}

async function loadKnowledge() {
  loading.value = true
  try {
    const res = await api.get('/knowledge', {
      params: { keyword: keyword.value || undefined, page: kPage.value, size: kSize }
    })
    knowledge.value = res.data.records || []
    kTotal.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

async function loadTasks() {
  loading.value = true
  try {
    const res = await api.get('/tasks', {
      params: { keyword: keyword.value || undefined, category: category.value || undefined, page: tPage.value, size: tSize }
    })
    tasks.value = res.data.records || []
    tTotal.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

function search() { kPage.value = 1; tPage.value = 1; loadKnowledge(); loadTasks() }
function searchTasks() { tPage.value = 1; loadTasks() }

function viewTask(row) {
  currentTask.value = row
  taskVisible.value = true
}

watch(tab, (t) => {
  if (t === 'tasks' && !tasks.value.length) loadTasks()
})

onMounted(() => {
  loadKnowledge()
  loadTasks()
})
</script>

<style scoped>
.kb-tabs { margin-top: -6px; }
.task-filter { margin-bottom: 12px; }
.kb-list { display: flex; flex-direction: column; gap: 14px; min-height: 120px; }
.kb-item { padding: 18px 22px 14px; }
.kb-item-head { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.kb-title { font-family: var(--font-serif); font-size: 15.5px; color: var(--ink); }
.kb-content {
  margin: 0 0 12px;
  font-size: 13px;
  line-height: 1.8;
  color: var(--ink-2);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.kb-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px solid var(--line-soft);
  padding-top: 10px;
}
.dim { color: var(--ink-3); font-size: 12px; }
.table-card { padding: 8px 16px 16px; }
.pager { display: flex; justify-content: flex-end; margin-top: 14px; }
.task-detail p { margin: 0 0 8px; font-size: 13px; color: var(--ink-2); line-height: 1.7; }
.d-label { color: var(--ink-3); }
.d-content { white-space: pre-wrap; }
</style>
