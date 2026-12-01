<template>
  <div class="page">
    <p class="section-eyebrow">MY PLANS · 训练执行</p>
    <div class="section-head">
      <h2>我的训练计划</h2>
    </div>
    <p class="page-sub">每次梳理提交后可生成一份七日训练计划，逐日打卡完成任务。</p>

    <div v-loading="loading" class="plan-grid">
      <div v-for="p in plans" :key="p.id" class="card plan-card" @click="open(p)">
        <div class="plan-head">
          <span class="plan-title">{{ p.title }}</span>
          <span class="badge" :class="statusClass(p.status)">{{ statusText(p.status) }}</span>
        </div>
        <div class="plan-progress">
          <el-progress :percentage="percent(p)" :stroke-width="8" />
          <span class="plan-count">{{ doneCount(p) }} / {{ totalCount(p) }} 已完成</span>
        </div>
        <div class="plan-foot">
          <span class="dim">创建于 {{ fmt(p.createTime) }}</span>
          <span class="plan-go">继续训练<el-icon><ArrowRight /></el-icon></span>
        </div>
      </div>
      <el-empty v-if="!loading && !plans.length" description="还没有训练计划，先去首页完成一次五步梳理吧" class="empty">
        <el-button type="primary" @click="$router.push('/home')">去选择情境</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
import api from '../../api'

const router = useRouter()
const plans = ref([])
const loading = ref(false)

// 后端字段名可能为 doneCount/totalCount 或 done/total，这里做兜底
function doneCount(p) { return p.doneCount ?? p.doneItems ?? p.done ?? 0 }
function totalCount(p) { return p.totalCount ?? p.totalItems ?? p.total ?? 0 }
function percent(p) {
  const t = totalCount(p)
  if (!t) return 0
  return Math.round((doneCount(p) / t) * 100)
}
function statusText(s) {
  return { ACTIVE: '进行中', COMPLETED: '已完成', CLOSED: '已关闭' }[s] || s || '—'
}
function statusClass(s) {
  return { ACTIVE: 'ok', COMPLETED: 'info', CLOSED: 'gray' }[s] || 'gray'
}
function fmt(t) { return (t || '').replace('T', ' ').slice(0, 16) || '—' }

function open(p) {
  router.push(`/plans/${p.id}`)
}

async function load() {
  loading.value = true
  try {
    const res = await api.get('/plans/mine')
    // /plans/mine 返回分页结构 PageResult{records,...}
    plans.value = res.data?.records || res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.plan-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18px;
}
@media (max-width: 1000px) { .plan-grid { grid-template-columns: repeat(2, 1fr); } }
@media (max-width: 640px) { .plan-grid { grid-template-columns: 1fr; } }

.plan-card {
  padding: 20px 22px 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  cursor: pointer;
  transition: transform var(--dur) var(--ease), box-shadow var(--dur) var(--ease);
}
.plan-card:hover { transform: translateY(-3px); box-shadow: var(--shadow-3); }
.plan-head { display: flex; align-items: center; justify-content: space-between; gap: 10px; }
.plan-title {
  font-family: var(--font-serif);
  font-size: 16px;
  font-weight: 700;
  color: var(--ink);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.plan-progress { display: flex; flex-direction: column; gap: 6px; }
.plan-count { font-size: 12px; color: var(--ink-2); }
.plan-foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-top: 1px solid var(--line-soft);
  padding-top: 10px;
}
.dim { color: var(--ink-3); font-size: 12px; }
.plan-go {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12.5px;
  color: var(--primary);
  font-weight: 500;
}
.empty { grid-column: 1 / -1; padding: 40px 0; }
</style>
