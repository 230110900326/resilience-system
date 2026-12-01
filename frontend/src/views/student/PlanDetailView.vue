<template>
  <div class="page">
    <div class="crumb">
      <el-button text @click="$router.push('/plans')">
        <el-icon><ArrowLeft /></el-icon>返回计划列表
      </el-button>
    </div>

    <p class="section-eyebrow">PLAN DETAIL · 逐日训练</p>
    <div class="section-head">
      <h2>{{ plan.title || '训练计划详情' }}</h2>
      <span class="badge" :class="statusClass(plan.status)">{{ statusText(plan.status) }}</span>
    </div>

    <el-alert class="tip" type="warning" :closable="false" show-icon
              title="本系统为教育辅助工具，不构成心理测评或诊疗建议；如需专业帮助请联系学校心理咨询中心。" />

    <div v-if="total" class="progress-row card">
      <span class="progress-label">完成进度</span>
      <el-progress :percentage="percent" :stroke-width="10" style="flex: 1" />
      <span class="progress-count">{{ done }} / {{ total }} 天已完成</span>
    </div>

    <div class="card table-card">
      <el-table :data="items" v-loading="loading" stripe>
        <el-table-column label="第几天" width="90">
          <template #default="{ row }">
            <span class="day-no">Day {{ row.dayNo ?? row.day_no }}</span>
          </template>
        </el-table-column>
        <el-table-column label="任务标题" min-width="200">
          <template #default="{ row }">
            <b>{{ taskTitle(row) }}</b>
            <br /><span class="dim">{{ taskCategory(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="任务说明" min-width="260">
          <template #default="{ row }">
            <span class="task-content">{{ taskContent(row) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <span class="badge" :class="itemClass(itemStatus(row))">{{ itemText(itemStatus(row)) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="130" fixed="right">
          <template #default="{ row }">
            <el-button v-if="itemStatus(row) === 'PENDING'" type="primary" link @click="openCheckin(row)">
              打卡完成
            </el-button>
            <span v-else class="dim">—</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div v-if="plan.status === 'ACTIVE'" class="feedback-bar card">
      <span class="dim">完成练习后，欢迎对整份计划留下反馈，帮助我们改进推荐。</span>
      <el-button type="primary" plain @click="openFeedback">计划整体反馈</el-button>
    </div>
    <div v-else-if="feedback" class="feedback-bar card">
      <span class="dim">我的反馈：{{ '★'.repeat(feedback.rating) }} {{ feedback.comment || '' }}</span>
    </div>

    <!-- 打卡对话框 -->
    <el-dialog v-model="checkinVisible" title="任务打卡" width="480px" @closed="resetCheckin">
      <p class="dlg-task">今日任务：{{ taskTitle(current) }}</p>
      <el-form label-width="110px">
        <el-form-item label="练习心得">
          <el-input v-model="checkinForm.content" type="textarea" :rows="4" maxlength="1000" show-word-limit
                    placeholder="写下练习中的感受与发现（选填）" />
        </el-form-item>
        <el-form-item label="练习前情绪">
          <el-rate v-model="checkinForm.moodBefore" :max="5" show-text :texts="MOOD_TEXTS" />
        </el-form-item>
        <el-form-item label="练习后情绪">
          <el-rate v-model="checkinForm.moodAfter" :max="5" show-text :texts="MOOD_TEXTS" />
        </el-form-item>
        <el-form-item label="用时（分钟）">
          <el-input-number v-model="checkinForm.durationMin" :min="0" :max="600" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkinVisible = false">取消</el-button>
        <el-button type="primary" :loading="busy" @click="doCheckin">完成打卡</el-button>
      </template>
    </el-dialog>

    <!-- 整体反馈对话框 -->
    <el-dialog v-model="feedbackVisible" title="计划整体反馈" width="440px" @closed="resetFeedback">
      <el-form label-width="80px">
        <el-form-item label="总体评分">
          <el-rate v-model="feedbackForm.rating" :max="5" show-text :texts="RATE_TEXTS" />
        </el-form-item>
        <el-form-item label="评语">
          <el-input v-model="feedbackForm.comment" type="textarea" :rows="4" maxlength="1000" show-word-limit
                    placeholder="哪些任务对你有帮助？哪里需要改进？（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="feedbackVisible = false">取消</el-button>
        <el-button type="primary" :loading="busy" @click="doFeedback">提交反馈</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from '../../utils/element'
import { ArrowLeft } from '@element-plus/icons-vue'
import api from '../../api'
import { confirmAction } from '../../utils/confirm'

const route = useRoute()
const planId = route.params.id

const MOOD_TEXTS = ['很差', '较差', '一般', '不错', '很好']
const RATE_TEXTS = ['很不满意', '不太满意', '一般', '比较满意', '非常满意']

const plan = ref({})
const items = ref([])
const feedback = ref(null)
const loading = ref(false)
const busy = ref(false)

const checkinVisible = ref(false)
const current = ref(null)
const checkinForm = reactive({ content: '', moodBefore: 3, moodAfter: 3, durationMin: 15 })

const feedbackVisible = ref(false)
const feedbackForm = reactive({ rating: 5, comment: '' })

function taskOf(row) { return row.task || {} }
function taskTitle(row) { return row.taskTitle || taskOf(row).title || `训练任务 #${row.taskId}` }
function taskCategory(row) { return taskOf(row).category || row.category || '' }
function taskContent(row) { return taskOf(row).content || row.taskContent || '' }
function itemStatus(row) { return row.status || 'PENDING' }

function statusText(s) { return { ACTIVE: '进行中', COMPLETED: '已完成', CLOSED: '已关闭' }[s] || s || '—' }
function statusClass(s) { return { ACTIVE: 'ok', COMPLETED: 'info', CLOSED: 'gray' }[s] || 'gray' }
function itemText(s) { return { PENDING: '待完成', DONE: '已完成', SKIPPED: '已跳过' }[s] || s }
function itemClass(s) { return { PENDING: 'warn', DONE: 'ok', SKIPPED: 'gray' }[s] || 'gray' }

const done = computed(() => items.value.filter(i => itemStatus(i) === 'DONE').length)
const total = computed(() => items.value.length)
const percent = computed(() => (total.value ? Math.round((done.value / total.value) * 100) : 0))

function openCheckin(row) {
  current.value = row
  checkinVisible.value = true
}
function resetCheckin() {
  checkinForm.content = ''
  checkinForm.moodBefore = 3
  checkinForm.moodAfter = 3
  checkinForm.durationMin = 15
  current.value = null
}

/** POST /plans/{id}/items/{itemId}/done */
async function doCheckin() {
  if (!current.value) return
  busy.value = true
  try {
    await api.post(`/plans/${planId}/items/${current.value.id}/done`, {
      content: checkinForm.content || undefined,
      moodBefore: checkinForm.moodBefore,
      moodAfter: checkinForm.moodAfter,
      durationMin: checkinForm.durationMin
    })
    ElMessage.success('打卡成功，坚持就是韧性')
    checkinVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    busy.value = false
  }
}

function openFeedback() {
  feedbackVisible.value = true
}
function resetFeedback() {
  feedbackForm.rating = 5
  feedbackForm.comment = ''
}

/** POST /plans/{id}/feedback */
async function doFeedback() {
  const ok = await confirmAction('确认提交计划整体反馈吗？提交后不可修改。', '反馈确认', { confirmButtonText: '确认提交' })
  if (!ok) return
  busy.value = true
  try {
    await api.post(`/plans/${planId}/feedback`, {
      rating: feedbackForm.rating,
      comment: feedbackForm.comment || undefined
    })
    ElMessage.success('感谢你的反馈')
    feedbackVisible.value = false
    load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    busy.value = false
  }
}

async function load() {
  loading.value = true
  try {
    const res = await api.get(`/plans/${planId}`)
    const d = res.data || {}
    plan.value = d.plan || d
    items.value = d.items || d.planItems || []
    feedback.value = d.feedback || null
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.crumb { margin-bottom: 8px; }
.tip { margin-bottom: 18px; }
.section-head { align-items: center; }
.progress-row {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 20px;
  margin-bottom: 16px;
}
.progress-label { font-size: 13px; color: var(--ink-2); flex: none; }
.progress-count { font-size: 12.5px; color: var(--ink-3); flex: none; }
.table-card { padding: 8px 16px 16px; }
.day-no {
  font-family: var(--font-serif);
  font-weight: 700;
  color: var(--primary-deep);
  font-variant-numeric: tabular-nums;
}
.dim { color: var(--ink-3); font-size: 12px; }
.task-content {
  font-size: 12.5px;
  color: var(--ink-2);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.feedback-bar {
  margin-top: 16px;
  padding: 14px 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
}
.dlg-task {
  margin: 0 0 14px;
  padding: 10px 12px;
  background: var(--primary-softer);
  border-radius: var(--radius);
  font-size: 13px;
  color: var(--primary-deep);
}
</style>
