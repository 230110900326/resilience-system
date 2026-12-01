// 云 profile（H2）冒烟测试：登录 → 情境 → 会话五步 → 生成计划 → 打卡
import { writeFileSync } from 'node:fs'

const BASE = 'http://localhost:8080/api'
const out = []
const log = (s) => out.push(s)
const save = () => writeFileSync('scripts/smoke-h2-result.txt', out.join('\n'), 'utf8')

async function req(method, path, { token, body } = {}) {
  const r = await fetch(BASE + path, {
    method,
    headers: {
      'content-type': 'application/json',
      ...(token ? { authorization: `Bearer ${token}` } : {})
    },
    body: body ? JSON.stringify(body) : undefined
  })
  const j = await r.json().catch(() => ({}))
  return { status: r.status, body: j }
}

async function main() {
  // 1. 管理员登录（ADMIN_INITIAL_PASSWORD 引导）
  let r = await req('POST', '/auth/login', { body: { username: 'admin', password: 'LocalTest123' } })
  log(`登录: ${r.status} role=${r.body.data?.user?.role}`)
  const admin = r.body.data?.token

  // 2. 学生注册 + 登录
  r = await req('POST', '/auth/register', { body: { username: 'smoke_student', password: 'Test1234', realName: '冒烟同学' } })
  log(`学生注册: ${r.status} ${r.body.message}`)
  r = await req('POST', '/auth/login', { body: { username: 'smoke_student', password: 'Test1234' } })
  const stu = r.body.data?.token
  log(`学生登录: ${r.status}`)

  // 3. 情境列表
  r = await req('GET', '/scenarios', { token: stu })
  const scenes = r.body.data || []
  log(`情境数: ${scenes.length} [${scenes.map(s => s.name).join(',')}]`)
  const first = scenes[0]
  log(`首情境: id=${first?.id} scenes=${first?.scenes?.length} problems=${first?.problems?.length}`)

  // 4. 创建会话 + 存草稿 + 提交 + 生成
  r = await req('POST', '/sessions', { token: stu, body: { scenarioId: first?.id } })
  const sid = r.body.data?.id
  log(`创建会话: ${r.status} id=${sid} status=${r.body.data?.status}`)
  r = await req('PUT', `/sessions/${sid}/draft`, { token: stu, body: { step: 2, situationDesc: '期末连考三门，复习不完，越拖越慌', problemIds: first?.problems?.slice(0, 2).map(p => p.id) } })
  log(`存草稿(第2步): ${r.status}`)
  r = await req('PUT', `/sessions/${sid}/draft`, { token: stu, body: { step: 4, thoughts: '怕挂科，觉得自己不够努力', emotionTags: ['焦虑', '自责'], goalFactors: ['目标专注', '情绪控制'] } })
  log(`存草稿(第3/4步): ${r.status}`)
  r = await req('POST', `/sessions/${sid}/submit`, { token: stu })
  log(`提交: ${r.status} status=${r.body.data?.status}`)
  r = await req('POST', `/sessions/${sid}/generate`, { token: stu })
  log(`生成计划: ${r.status} planId=${r.body.data?.id ?? JSON.stringify(r.body).slice(0, 120)}`)

  // 5. 计划详情与打卡
  r = await req('GET', '/plans/mine', { token: stu })
  const plan = (r.body.data || [])[0]
  log(`我的计划: ${r.status} items=${plan?.items?.length}`)
  const item = plan?.items?.[0]
  if (item) {
    r = await req('POST', `/plans/${plan.id}/items/${item.id}/done`, { token: stu, body: { content: '做完一轮接地练习，确实缓了一点', moodBefore: 2, moodAfter: 4, durationMin: 5 } })
    log(`打卡: ${r.status}`)
  }

  // 6. 管理端：任务列表 + 统计
  r = await req('GET', '/admin/tasks?status=PUBLISHED&page=1&size=5', { token: admin })
  log(`管理端任务: ${r.status} total=${r.body.data?.total}`)
  r = await req('GET', '/stats/summary', { token: admin })
  log(`统计: ${r.status} keys=${Object.keys(r.body.data || {}).join(',')}`)

  // 7. 越权检查：学生访问管理端应被拒
  r = await req('GET', '/admin/users', { token: stu })
  log(`学生访问用户管理(应403): ${r.status}`)
}

main()
  .then(save)
  .catch(e => { out.push('FAILED: ' + (e.stack || e.message)); save() })
