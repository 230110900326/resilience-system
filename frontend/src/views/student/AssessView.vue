<template>
  <div class="page">
    <p class="section-eyebrow">ASSESS WIZARD · 结构化梳理</p>
    <div class="section-head">
      <h2>五步梳理 · 每一步自动保存草稿</h2>
      <el-button text @click="goBack">返回首页</el-button>
    </div>

    <div v-loading="loading" class="assess-body">
      <el-steps :active="step - 1" align-center finish-status="success" class="steps">
        <el-step title="选择情境" />
        <el-step title="描述问题与场景" />
        <el-step title="想法与情绪" />
        <el-step title="训练目标" />
        <el-step title="确认提交" />
      </el-steps>

      <!-- 步骤 1：选择情境（回显） -->
      <div v-show="step === 1" class="step-card card">
        <h3 class="step-title">你目前正处于哪类情境？</h3>
        <p class="step-tip">已选择的情境会随草稿回显；更换情境将基于新情境继续梳理。</p>
        <div class="sc-pick">
          <button v-for="s in scenarios" :key="s.id" type="button" class="sc-opt"
                  :class="{ on: form.scenarioId === s.id }" @click="form.scenarioId = s.id">
            <span class="sc-opt-icon"><el-icon><component :is="iconOf(s)" /></el-icon></span>
            <span class="sc-opt-name">{{ s.name }}</span>
          </button>
        </div>
      </div>

      <!-- 步骤 2：描述问题与场景 -->
      <div v-show="step === 2" class="step-card card">
        <h3 class="step-title">描述问题与场景</h3>
        <p class="step-tip">勾选你最近出现的问题表现（可多选），并用一段话描述具体发生了什么。</p>
        <el-checkbox-group v-model="form.problemIds" class="problem-group">
          <el-checkbox v-for="p in currentProblems" :key="p.id" :value="p.id" class="problem-item">
            {{ p.content }}
          </el-checkbox>
        </el-checkbox-group>
        <el-empty v-if="!currentProblems.length" description="当前情境暂无问题表现选项" :image-size="70" />
        <el-input v-model="form.situationDesc" type="textarea" :rows="5" maxlength="1000" show-word-limit
                  placeholder="例如：最近两周，我在……的时候感到……（写下具体的事件、时间、你的反应）" />
        <div v-if="currentScenes.length" class="scenes-box">
          <p class="scenes-label">该情境下的常见场景，供你参考：</p>
          <el-tag v-for="sc in currentScenes" :key="sc.id" type="info" effect="plain" class="scene-tag">
            {{ sc.title }}
          </el-tag>
        </div>
      </div>

      <!-- 步骤 3：想法与情绪 -->
      <div v-show="step === 3" class="step-card card">
        <h3 class="step-title">识别你的想法与情绪</h3>
        <p class="step-tip">写下当时的想法（脑海里对自己说了什么），并勾选伴随的情绪。</p>
        <el-input v-model="form.thoughts" type="textarea" :rows="5" maxlength="1000" show-word-limit
                  placeholder="例如：我当时想「我肯定不行」「都是我不好」……" />
        <p class="emo-label">情绪标签（可多选）：</p>
        <el-checkbox-group v-model="form.emotionTags" class="emo-group">
          <el-checkbox v-for="e in EMOTIONS" :key="e" :value="e">{{ e }}</el-checkbox>
        </el-checkbox-group>
      </div>

      <!-- 步骤 4：训练目标 -->
      <div v-show="step === 4" class="step-card card">
        <h3 class="step-title">明确训练目标（韧性五因素）</h3>
        <p class="step-tip">选择你希望重点提升的方面（可多选），系统会据此匹配合适的训练任务。</p>
        <el-checkbox-group v-model="form.goalFactors" class="goal-group">
          <el-checkbox v-for="f in FACTORS" :key="f" :value="f" class="goal-item">{{ f }}</el-checkbox>
        </el-checkbox-group>
      </div>

      <!-- 步骤 5：确认提交 -->
      <div v-show="step === 5" class="step-card card">
        <h3 class="step-title">确认你的梳理结果</h3>
        <el-descriptions :column="1" border class="summary">
          <el-descriptions-item label="情境">{{ scenarioName }}</el-descriptions-item>
          <el-descriptions-item label="问题表现">{{ problemTexts.join('；') || '—' }}</el-descriptions-item>
          <el-descriptions-item label="问题描述">{{ form.situationDesc || '—' }}</el-descriptions-item>
          <el-descriptions-item label="想法与情绪">{{ form.thoughts || '—' }}</el-descriptions-item>
          <el-descriptions-item label="情绪标签">{{ form.emotionTags.join('、') || '—' }}</el-descriptions-item>
          <el-descriptions-item label="训练目标">{{ form.goalFactors.join('、') || '—' }}</el-descriptions-item>
        </el-descriptions>
        <el-alert class="submit-alert" type="info" :closable="false" show-icon
                  title="提交后系统将基于简单规则匹配训练任务（知识图谱推理模块开发中）" />
      </div>

      <!-- 底部操作 -->
      <div class="nav-bar">
        <el-button v-if="step > 1" @click="prev" :disabled="busy || locked">
          <el-icon><ArrowLeft /></el-icon>上一步
        </el-button>
        <span v-else></span>
        <span class="save-hint">草稿已自动保存</span>
        <el-button v-if="step < 5" type="primary" :loading="busy" :disabled="locked" @click="next">
          下一步<el-icon><ArrowRight /></el-icon>
        </el-button>
        <template v-else>
          <el-button v-if="sessionStatus === 'FILLING'" type="primary" :loading="busy" @click="submit">
            确认提交
          </el-button>
          <el-button v-if="sessionStatus === 'SUBMITTED'" type="success" :loading="busy" @click="generate">
            生成训练计划
          </el-button>
          <el-button v-if="sessionStatus === 'GENERATED'" type="success" @click="$router.push('/plans')">
            查看我的计划
          </el-button>
        </template>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from '../../utils/element'
import { Reading, ChatDotRound, Trophy, Calendar, Suitcase, Sunny, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import api from '../../api'
import { confirmAction } from '../../utils/confirm'

const route = useRoute()
const router = useRouter()

const EMOTIONS = ['焦虑', '沮丧', '愤怒', '自责', '迷茫', '无助', '紧张', '失落']
const FACTORS = ['目标专注', '情绪控制', '积极认知', '家庭支持', '人际协助']
const ICONS = { ACAD: Reading, INTER: ChatDotRound, COMP: Trophy, PLAN: Calendar, CAREER: Suitcase }
function iconOf(s) { return ICONS[s.code] || Sunny }

const sessionId = ref(route.query.sessionId)
const step = ref(1)
const loading = ref(false)
const busy = ref(false)
const scenarios = ref([])
const sessionStatus = ref('FILLING')

// 表单字段名与契约一致：situationDesc / problemIds / thoughts / emotionTags / goalFactors
const form = reactive({
  scenarioId: null,
  situationDesc: '',
  problemIds: [],
  thoughts: '',
  emotionTags: [],
  goalFactors: []
})

const currentScenario = computed(() => scenarios.value.find(s => s.id === form.scenarioId) || null)
const currentProblems = computed(() => currentScenario.value?.problemItems || [])
const currentScenes = computed(() => currentScenario.value?.scenes || [])
const scenarioName = computed(() => currentScenario.value?.name || '—')
const problemTexts = computed(() =>
  currentProblems.value.filter(p => form.problemIds.includes(p.id)).map(p => p.content)
)
// 已提交/已生成后不允许再改草稿
const locked = computed(() => sessionStatus.value !== 'FILLING')

/** 每步离开时调用 PUT /sessions/{id}/draft 保存草稿 */
async function saveDraft(targetStep) {
  if (!sessionId.value || locked.value) return
  await api.put(`/sessions/${sessionId.value}/draft`, {
    step: targetStep,
    situationDesc: form.situationDesc || undefined,
    problemIds: form.problemIds.length ? form.problemIds : undefined,
    thoughts: form.thoughts || undefined,
    emotionTags: form.emotionTags.length ? form.emotionTags : undefined,
    goalFactors: form.goalFactors.length ? form.goalFactors : undefined
  })
}

async function next() {
  if (step.value === 1 && !form.scenarioId) {
    ElMessage.warning('请先选择一个情境')
    return
  }
  busy.value = true
  try {
    await saveDraft(step.value)
    step.value += 1
    await saveDraft(step.value) // 记录当前进度步
  } catch (e) {
    // 拦截器已提示
  } finally {
    busy.value = false
  }
}

async function prev() {
  busy.value = true
  try {
    await saveDraft(step.value)
    step.value -= 1
    await saveDraft(step.value)
  } catch (e) {
    // 拦截器已提示
  } finally {
    busy.value = false
  }
}

async function submit() {
  const ok = await confirmAction('确认提交本次梳理吗？提交后将基于你的梳理内容推荐训练任务。', '提交确认', { confirmButtonText: '确认提交' })
  if (!ok) return
  busy.value = true
  try {
    await saveDraft(5)
    await api.post(`/sessions/${sessionId.value}/submit`)
    sessionStatus.value = 'SUBMITTED'
    ElMessage.success('已提交，可以生成训练计划了')
  } catch (e) {
    // 拦截器已提示
  } finally {
    busy.value = false
  }
}

/** SUBMITTED → GENERATED，生成训练计划（M4 简单规则兜底实现） */
async function generate() {
  busy.value = true
  try {
    await api.post(`/sessions/${sessionId.value}/generate`)
    sessionStatus.value = 'GENERATED'
    ElMessage.success('训练计划已生成')
    router.push('/plans')
  } catch (e) {
    // 拦截器已提示
  } finally {
    busy.value = false
  }
}

function goBack() {
  router.push('/home')
}

onMounted(async () => {
  loading.value = true
  try {
    // 情境一次带出场景 + 问题选项
    const scRes = await api.get('/scenarios')
    scenarios.value = scRes.data || []
    // 会话详情回填草稿
    if (sessionId.value) {
      const res = await api.get(`/sessions/${sessionId.value}`)
      const s = res.data || {}
      sessionStatus.value = s.status || 'FILLING'
      form.scenarioId = s.scenarioId ?? null
      form.situationDesc = s.situationDesc || ''
      form.problemIds = Array.isArray(s.problemIds) ? s.problemIds : []
      form.thoughts = s.thoughts || ''
      form.emotionTags = Array.isArray(s.emotionTags) ? s.emotionTags : []
      form.goalFactors = Array.isArray(s.goalFactors) ? s.goalFactors : []
      step.value = Math.min(Math.max(s.step || 1, 1), 5)
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.steps { margin: 6px 0 26px; }
.step-card { padding: 26px 28px; }
.step-title {
  margin: 0 0 6px;
  font-family: var(--font-serif);
  font-size: 18px;
  color: var(--ink);
}
.step-tip {
  margin: 0 0 18px;
  font-size: 12.5px;
  color: var(--ink-3);
}

/* 步骤 1 */
.sc-pick { display: grid; grid-template-columns: repeat(5, 1fr); gap: 12px; }
@media (max-width: 900px) { .sc-pick { grid-template-columns: repeat(2, 1fr); } }
.sc-opt {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 18px 10px;
  border: 1.5px solid var(--line);
  border-radius: var(--radius-lg);
  background: var(--surface);
  cursor: pointer;
  font-family: var(--font-sans);
  transition: all var(--dur-fast) var(--ease);
}
.sc-opt:hover { border-color: var(--primary-light); }
.sc-opt.on {
  border-color: var(--primary);
  background: var(--primary-softer);
  box-shadow: 0 4px 14px rgba(42, 122, 114, .14);
}
.sc-opt-icon { font-size: 24px; color: var(--primary); }
.sc-opt-name { font-size: 13.5px; font-weight: 500; color: var(--ink); }

/* 步骤 2 */
.problem-group { display: flex; flex-direction: column; gap: 2px; margin-bottom: 16px; }
.problem-item { margin-right: 12px; }
.scenes-box { margin-top: 14px; }
.scenes-label { margin: 0 0 8px; font-size: 12px; color: var(--ink-3); }
.scene-tag { margin: 0 6px 6px 0; }

/* 步骤 3 */
.emo-label { margin: 16px 0 8px; font-size: 12.5px; color: var(--ink-2); }
.emo-group { display: flex; flex-wrap: wrap; gap: 4px 14px; }

/* 步骤 4 */
.goal-group { display: grid; grid-template-columns: repeat(5, 1fr); gap: 12px; }
@media (max-width: 900px) { .goal-group { grid-template-columns: repeat(2, 1fr); } }
.goal-item {
  margin: 0;
  padding: 14px 12px;
  border: 1.5px solid var(--line);
  border-radius: var(--radius-lg);
  transition: all var(--dur-fast) var(--ease);
}
.goal-item:hover { border-color: var(--primary-light); }

/* 步骤 5 */
.summary { margin-bottom: 16px; }
.submit-alert { margin-top: 4px; }

/* 底部导航 */
.nav-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 20px;
  gap: 12px;
}
.save-hint { flex: 1; text-align: center; font-size: 12px; color: var(--ink-3); }
</style>
