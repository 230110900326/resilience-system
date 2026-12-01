<template>
  <div class="page">
    <p class="section-eyebrow">STRUCTURED ASSESS · 情境训练</p>
    <div class="section-head">
      <h2>选择一个情境，开始五步梳理</h2>
    </div>
    <p class="page-sub">
      系统会根据你选择的情境与问题描述，匹配 WHO 五技术训练任务，生成七日训练计划。
    </p>

    <div v-loading="loading" class="scenario-grid">
      <button v-for="s in scenarios" :key="s.id" type="button" class="card sc-card" @click="enter(s)">
        <span class="sc-icon" :style="{ background: iconBg(s.code) }">
          <el-icon><component :is="iconOf(s)" /></el-icon>
        </span>
        <span class="sc-name">{{ s.name }}</span>
        <span class="sc-desc">{{ s.description || '在这一情境下进行韧性梳理与训练' }}</span>
        <span class="sc-meta">
          <span v-if="(s.scenes || []).length" class="badge gray">{{ (s.scenes || []).length }} 个场景</span>
          <span class="sc-go">
            开始梳理
            <el-icon><ArrowRight /></el-icon>
          </span>
        </span>
      </button>
      <el-empty v-if="!loading && !scenarios.length" description="暂无启用情境，请联系管理员" class="empty" />
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from '../../utils/element'
import { Reading, ChatDotRound, Trophy, Calendar, Suitcase, Sunny, ArrowRight } from '@element-plus/icons-vue'
import api from '../../api'

const router = useRouter()
const scenarios = ref([])
const loading = ref(false)

// 情境 → 图标/底色映射（未匹配的情境走 Sunny 兜底）
const ICONS = { ACAD: Reading, INTER: ChatDotRound, COMP: Trophy, PLAN: Calendar, CAREER: Suitcase }
const BGS = {
  ACAD: '#e2efed', INTER: '#eaeff8', COMP: '#f7f0e0', PLAN: '#e8f2eb', CAREER: '#eaf0f3'
}
function iconOf(s) { return ICONS[s.code] || Sunny }
function iconBg(code) { return BGS[code] || '#e2efed' }

async function load() {
  loading.value = true
  try {
    const res = await api.get('/scenarios')
    scenarios.value = res.data || []
  } finally {
    loading.value = false
  }
}

/** 点卡片：创建/复用 FILLING 会话（POST /sessions），再进入五步梳理 */
async function enter(s) {
  try {
    const res = await api.post('/sessions', { scenarioId: s.id })
    const session = res.data
    if (session?.status && session.status !== 'FILLING') {
      // 复用了已提交过的会话：提示后仍进入（后端会返回可用的 FILLING 会话或新建）
      ElMessage.info('该情境已有进行中的梳理，将继续上次进度')
    }
    router.push({ path: '/assess', query: { sessionId: session.id } })
  } catch (e) {
    // 错误提示已由拦截器统一处理
  }
}

onMounted(load)
</script>

<style scoped>
.scenario-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
  min-height: 160px;
}
@media (max-width: 1000px) { .scenario-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 640px) { .scenario-grid { grid-template-columns: 1fr; } }

.sc-card {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 10px;
  padding: 22px 22px 18px;
  text-align: left;
  font-family: var(--font-sans);
  cursor: pointer;
  transition: transform var(--dur) var(--ease), box-shadow var(--dur) var(--ease), border-color var(--dur);
}
.sc-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-3);
  border-color: var(--primary-light);
}
.sc-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-deep);
  font-size: 22px;
}
.sc-name {
  font-family: var(--font-serif);
  font-size: 18px;
  font-weight: 700;
  color: var(--ink);
}
.sc-desc {
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--ink-3);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.sc-meta {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}
.sc-go {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12.5px;
  font-weight: 500;
  color: var(--primary);
}
.empty { grid-column: 1 / -1; }
</style>
