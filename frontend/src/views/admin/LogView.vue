<template>
  <div class="page-box">
    <div class="toolbar card">
      <div class="filters">
        <el-input v-model="action" placeholder="按动作筛选，如 LOGIN / TASK_PUBLISH" clearable style="width: 260px"
                  :prefix-icon="Search" @keyup.enter="search" @clear="search" />
      </div>
      <span class="dim">记录登录、内容变更、审核等关键动作</span>
    </div>

    <div class="card table-card">
      <el-table :data="records" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="action" label="动作" width="170">
          <template #default="{ row }">
            <span class="badge info">{{ row.action }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="detail" label="详情" min-width="320">
          <template #default="{ row }">{{ row.detail || '—' }}</template>
        </el-table-column>
        <el-table-column prop="userId" label="用户 ID" width="90" align="center">
          <template #default="{ row }">{{ row.userId ?? row.user_id ?? '—' }}</template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="140">
          <template #default="{ row }">{{ row.ip || '—' }}</template>
        </el-table-column>
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ fmt(row.createTime) }}</template>
        </el-table-column>
      </el-table>
      <div class="pager">
        <el-pagination v-model:current-page="page" :page-size="size" :total="total"
                       layout="total, prev, pager, next" background @current-change="load" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import api from '../../api'

const action = ref('')
const page = ref(1)
const size = 15
const total = ref(0)
const records = ref([])
const loading = ref(false)

function fmt(t) { return (t || '').replace('T', ' ').slice(0, 19) || '—' }

function search() { page.value = 1; load() }

/** GET /admin/logs?page=&size=&action= */
async function load() {
  loading.value = true
  try {
    const res = await api.get('/admin/logs', {
      params: { page: page.value, size, action: action.value || undefined }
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
