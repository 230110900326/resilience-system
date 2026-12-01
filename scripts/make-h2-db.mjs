// 一次性工具：由 MySQL 版 schema/seed 生成 H2（MySQL 兼容模式）版本，供云部署 profile 使用。
// 用法：node scripts/make-h2-db.mjs（在仓库根目录执行）
import { readFileSync, writeFileSync, mkdirSync } from 'node:fs'

const dbDir = 'backend/src/main/resources/db'
const h2Dir = dbDir + '/h2'
mkdirSync(h2Dir, { recursive: true })

// ---------- schema：JSON -> TEXT；内联 INDEX 拆为独立 CREATE INDEX ----------
let schema = readFileSync(dbDir + '/schema.sql', 'utf8')
const indexes = []

schema = schema.replace(/CREATE TABLE (\w+) \(([\s\S]*?)\n\);/g, (m, table, body) => {
  const cleaned = body
    .replace(/\n\s*INDEX (\w+) \((\w+)\),?/g, (_, name, col) => {
      indexes.push(`CREATE INDEX ${name} ON ${table} (${col});`)
      return ''
    })
    // 删除内联 INDEX 后可能留下悬挂的尾逗号（`, )`），H2 不接受
    .replace(/,(\s*\n\))/g, '$1')
    .replace(/\sJSON\b/g, ' TEXT')
  return `CREATE TABLE ${table} (${cleaned}\n);`
})

schema = schema
  .replace(/SET NAMES utf8mb4;\s*\n/, '')
  // 表体捕获不包含结尾换行，内层的去尾逗号覆盖不到，这里全局兜底清理 `,\n);`
  .replace(/,\n\);/g, '\n);')
  .replace(/-- 请先执行.*\n/g, '-- H2（MySQL 兼容模式）版建表脚本：JSON 列以 TEXT 承载，索引单独建\n')
  + '\n' + indexes.join('\n') + '\n'
writeFileSync(h2Dir + '/schema.sql', schema)

// ---------- seed：JSON_ARRAY(...) -> 普通字符串 ----------
let seed = readFileSync(dbDir + '/seed.sql', 'utf8')
seed = seed.replace(/JSON_ARRAY\(([^()]*)\)/g, (_, items) => {
  const arr = items.split(',').map(s => s.trim()).filter(Boolean)
  return "'" + JSON.stringify(arr.map(s => s.replace(/^'|'$/g, ''))) + "'"
})
seed = seed
  .replace(/SET NAMES utf8mb4;\s*\n/, '')
  .replace(/-- 注意：请先执行.*\n/, '-- H2 版种子数据：随 cloud profile 在应用启动时自动执行（演示库，数据不持久）\n')
writeFileSync(h2Dir + '/seed.sql', seed)

console.log('H2 schema.sql / seed.sql 已生成至', h2Dir)
console.log('拆出的索引：', indexes.length)
