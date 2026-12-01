// 发布前端到 GitHub Pages（gh-pages 分支）。
// 用法：node scripts/publish-pages.mjs https://<后端地址>/api
//   - 后端 API 基地址作为位置参数传入（也可用环境变量 VITE_API_BASE）
//   - Pages 访问路径为 https://<用户>.github.io/resilience-system/，构建 base 固定为 /resilience-system/
import { execSync } from 'node:child_process'
import { cpSync, rmSync, writeFileSync, mkdirSync } from 'node:fs'
import { resolve, dirname } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..')
const apiBase = process.argv[2] || process.env.VITE_API_BASE
if (!apiBase) {
  console.error('用法：node scripts/publish-pages.mjs https://<render后端地址>/api')
  process.exit(1)
}
if (!/\/api\/?$/.test(apiBase)) {
  console.error('API 基地址应以 /api 结尾，例如 https://xxx.onrender.com/api')
  process.exit(1)
}

// 1. 构建（--base 适配 Pages 子路径；VITE_API_BASE 注入后端地址）
console.log('== 构建前端，API 基地：' + apiBase)
execSync('npx vite build --base=/resilience-system/', {
  cwd: resolve(root, 'frontend'),
  stdio: 'inherit',
  env: { ...process.env, VITE_API_BASE: apiBase.replace(/\/?$/, '/') }
})

// 2. 准备 gh-pages 临时目录（orphan 分支，只含静态产物）
const tmp = resolve(root, '.gh-pages-tmp')
rmSync(tmp, { recursive: true, force: true })
mkdirSync(tmp)
cpSync(resolve(root, 'frontend/dist'), tmp, { recursive: true })
writeFileSync(resolve(tmp, '.nojekyll'), '') // 跳过 Jekyll 处理，避免下划线资源被忽略

// 3. 作为独立仓库推送到同远端的 gh-pages 分支
const run = (cmd) => execSync(cmd, { cwd: tmp, stdio: 'inherit' })
run('git init -b gh-pages')
run('git add -A')
run('git commit -m "publish: GitHub Pages 构建产物"')
const remote = execSync('git remote get-url origin', { cwd: root }).toString().trim()
run(`git remote add origin "${remote}"`)
run('git push -f origin gh-pages')

// 4. 清理
rmSync(tmp, { recursive: true, force: true })
console.log('== 已推送 gh-pages 分支；首次发布后请到仓库 Settings → Pages 选择 gh-pages 分支启用')
