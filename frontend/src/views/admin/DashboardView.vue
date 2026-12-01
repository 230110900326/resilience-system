<template>
  <div class="dash">
    <!-- 统计卡 -->
    <div class="stat-grid">
      <div class="card stat-card" v-for="s in stats" :key="s.label">
        <span class="stat-label">{{ s.label }}</span>
        <span class="stat-value" :style="{ color: s.color }">{{ s.value }}</span>
        <div class="stat-icon" :style="{ background: s.bg, color: s.color }">
          <el-icon><component :is="s.icon" /></el-icon>
        </div>
      </div>
    </div>

    <!-- 图表区 -->
    <div class="chart-grid">
      <div class="card chart-card">
        <h4>近 7 天梳理会话趋势</h4>
        <div ref="trendRef" class="chart"></div>
      </div>
      <div class="card chart-card">
        <h4>各情境梳理量分布</h4>
        <div ref="pieRef" class="chart"></div>
      </div>
    </div>

    <div class="card chart-card rank-card">
      <h4>训练任务使用排行</h4>
      <div ref="rankRef" class="chart rank-chart"></div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
// 按需引入 ECharts：只注册实际用到的图表与组件。
import * as echarts from 'echarts/core'
import { LineChart, PieChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { graphic } from 'echarts/core'

echarts.use([LineChart, PieChart, BarChart, GridComponent, TooltipComponent, LegendComponent, CanvasRenderer])

import { User, ChatDotRound, Clock, Notebook } from '@element-plus/icons-vue'
import api from '../../api'

const data = ref(null)
const trendRef = ref(null)
const pieRef = ref(null)
const rankRef = ref(null)
let trendChart = null
let pieChart = null
let rankChart = null

const PALETTE = ['#2a7a72', '#44968d', '#4a6fa5', '#7fb8b1', '#8aa6cc', '#5d9e96', '#a3cdc8', '#6f86a8']

const stats = computed(() => {
  const d = data.value || {}
  return [
    { label: '注册用户', value: d.totalUsers ?? d.userCount ?? 0, icon: User, color: '#2a7a72', bg: '#e2efed' },
    { label: '梳理会话', value: d.totalSessions ?? d.sessionCount ?? 0, icon: ChatDotRound, color: '#4a6fa5', bg: '#eaeff8' },
    { label: '训练计划', value: d.totalPlans ?? d.planCount ?? 0, icon: Clock, color: '#a8762a', bg: '#f7f0e0' },
    { label: '训练任务', value: d.totalTasks ?? d.taskCount ?? 0, icon: Notebook, color: '#2f7d4f', bg: '#e8f2eb' }
  ]
})

/** 各情境分布：兼容 [{name,value}] 数组与 {名称: 数量} 对象两种返回 */
function normalizeDist(raw) {
  if (!raw) return []
  if (Array.isArray(raw)) return raw.map(x => ({ name: x.name ?? x.scenarioName, value: x.value ?? x.count ?? 0 }))
  return Object.entries(raw).map(([name, value]) => ({ name, value }))
}

/** 近 7 天趋势：兼容 {days,counts} 与 [{date,count}] 两种返回 */
function normalizeTrend(raw) {
  if (!raw) return { days: [], counts: [] }
  if (Array.isArray(raw)) {
    return { days: raw.map(x => x.date ?? x.day), counts: raw.map(x => x.count ?? x.value ?? 0) }
  }
  return { days: raw.days || raw.dates || [], counts: raw.counts || raw.values || [] }
}

/** 任务使用排行：兼容 [{name,count}] / [{title,count}] 等返回 */
function normalizeRank(raw) {
  if (!Array.isArray(raw)) return []
  return raw.map(x => ({
    name: x.name ?? x.title ?? x.taskTitle ?? x.taskName ?? '—',
    count: x.count ?? x.useCount ?? x.usedCount ?? 0
  })).sort((a, b) => b.count - a.count).slice(0, 10)
}

function renderTrend(t) {
  trendChart = echarts.init(trendRef.value)
  trendChart.setOption({
    grid: { left: 42, right: 18, top: 26, bottom: 28 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: t.days, axisLine: { lineStyle: { color: '#c8d6d2' } } },
    yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#eef4f2' } } },
    series: [{
      type: 'line',
      data: t.counts,
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: { width: 3, color: '#2a7a72' },
      itemStyle: { color: '#2a7a72' },
      areaStyle: {
        color: new graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(42,122,114,.26)' },
          { offset: 1, color: 'rgba(42,122,114,.02)' }
        ])
      }
    }]
  })
}

function renderPie(dist) {
  pieChart = echarts.init(pieRef.value)
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 次 ({d}%)' },
    legend: { bottom: 0, itemWidth: 12, itemHeight: 8, textStyle: { fontSize: 11, color: '#52615e' } },
    series: [{
      type: 'pie',
      radius: ['46%', '70%'],
      center: ['50%', '46%'],
      label: { formatter: '{b}\n{c}', fontSize: 11, color: '#52615e' },
      data: dist.map((x, i) => ({ ...x, itemStyle: { color: PALETTE[i % PALETTE.length] } }))
    }]
  })
}

function renderRank(list) {
  rankChart = echarts.init(rankRef.value)
  const names = list.map(x => x.name)
  const counts = list.map(x => x.count)
  rankChart.setOption({
    grid: { left: 8, right: 40, top: 8, bottom: 8, containLabel: true },
    tooltip: { trigger: 'axis', formatter: '{b}：{c} 次' },
    xAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { color: '#eef4f2' } } },
    yAxis: {
      type: 'category',
      data: names,
      inverse: true,
      axisLabel: { color: '#52615e', fontSize: 11.5, width: 160, overflow: 'truncate' },
      axisLine: { lineStyle: { color: '#c8d6d2' } }
    },
    series: [{
      type: 'bar',
      data: counts,
      barMaxWidth: 16,
      itemStyle: { color: '#44968d', borderRadius: [0, 8, 8, 0] },
      label: { show: true, position: 'right', fontSize: 11, color: '#8a9995' }
    }]
  })
}

function onResize() {
  trendChart?.resize()
  pieChart?.resize()
  rankChart?.resize()
}

watch(data, async (d) => {
  if (!d) return
  await nextTick()
  renderTrend(normalizeTrend(d.weekTrend ?? d.trend7d ?? d.trend))
  renderPie(normalizeDist(d.scenarioDistribution ?? d.scenarioDist))
  renderRank(normalizeRank(d.taskRanking ?? d.taskRank))
})

onMounted(async () => {
  const res = await api.get('/stats/summary')
  data.value = res.data
  window.addEventListener('resize', onResize)
})
onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  // 销毁图表实例，否则切换页面后实例会一直持有 canvas 与事件监听
  trendChart?.dispose()
  pieChart?.dispose()
  rankChart?.dispose()
  trendChart = null
  pieChart = null
  rankChart = null
})
</script>

<style scoped>
.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  margin-bottom: 20px;
}
@media (max-width: 1100px) { .stat-grid { grid-template-columns: repeat(2, 1fr); } }
.chart-grid {
  display: grid;
  grid-template-columns: 1.3fr 1fr;
  gap: 18px;
  margin-bottom: 20px;
}
@media (max-width: 1000px) { .chart-grid { grid-template-columns: 1fr; } }
.chart-card { padding: 20px 22px; }
.chart-card h4 { margin: 0 0 8px; font-size: 15px; }
.chart { height: 300px; }
.rank-chart { height: 320px; }
</style>
