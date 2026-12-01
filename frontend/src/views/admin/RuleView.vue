<template>
  <div class="page-box">
    <el-alert class="rule-alert" type="warning" :closable="false" show-icon
              title="知识图谱规则推理模块开发中，当前推荐为标签匹配兜底"
              description="规则配置当前仅支持只读查看；雏形阶段推荐结果由「情境 + 问题表现/目标因素与任务标签」的关键词匹配生成，后续将由本页规则驱动完整的图谱推理流程。" />

    <div class="card table-card">
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="code" label="规则编码" width="150" />
        <el-table-column prop="name" label="规则名称" min-width="200" />
        <el-table-column label="条件表达" min-width="260">
          <template #default="{ row }">
            <code class="cond">{{ pretty(row.conditionJson ?? row.condition_json) }}</code>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="90" align="center" />
        <el-table-column label="启用" width="90">
          <template #default="{ row }">
            <span class="badge" :class="row.enabled === 1 || row.enabled === true ? 'ok' : 'gray'">
              {{ row.enabled === 1 || row.enabled === true ? '启用' : '停用' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200">
          <template #default="{ row }">{{ row.remark || '—' }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '../../api'

const records = ref([])
const loading = ref(false)

function pretty(v) {
  if (v == null || v === '') return '—'
  if (typeof v === 'string') return v
  try { return JSON.stringify(v) } catch (e) { return String(v) }
}

/** GET /admin/rules 规则只读列表（占位，PSY_TEACHER 视角） */
async function load() {
  loading.value = true
  try {
    const res = await api.get('/admin/rules')
    records.value = res.data?.records || res.data || []
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-box { display: flex; flex-direction: column; gap: 16px; }
.rule-alert { border-radius: var(--radius-lg); }
.table-card { padding: 8px 16px 16px; }
.cond {
  font-size: 12px;
  color: var(--accent);
  background: var(--accent-soft);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  word-break: break-all;
}
</style>
