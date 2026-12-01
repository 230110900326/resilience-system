# 基于知识图谱推理的心理韧性情境训练系统 —— 系统雏形设计文档

> 版本：v0.1（雏形阶段） · 日期：2026-12-01
> 依据：王纵横《浙江财经大学本科毕业论文（设计）开题报告（终稿）》 + 开题答辩 PPT
> 定位：本系统为**教育辅助工具**，不做心理测评、诊断或干预；系统内需提供学校心理咨询等专业支持渠道的提示。
> 阶段策略：**知识图谱（M3）与图谱推理（M4）暂缓**，先建立系统雏形；M4 以「简单规则兜底推荐」占位，接口签名与最终版保持一致，后续只替换实现。

## 1. 技术栈（沿用模板）

- 前端：Vue 3 + Vite + Element Plus（按需引入）+ Pinia + Vue Router + Axios + ECharts
- 后端：Spring Boot 3.2.5 + Spring Security + MyBatis-Plus 3.5.7 + JJWT + MySQL 8 + Lombok
- 后续（雏形之后）：Neo4j（知识图谱存储，Spring Data Neo4j + Cypher 多跳查询）、Redis（热点知识/梳理会话缓存）
- 工程纪律沿用智阅图书馆模板：统一 `Result<T>` 响应、`BusinessException` + 全局异常、JWT 无状态鉴权、每请求读库校验角色、接口文档注释齐全。

## 2. 角色与数据可见范围（5 类）

| 角色 code | 名称 | 职责 | 数据可见范围 |
|---|---|---|---|
| STUDENT | 学生 | 选择情境、五步梳理、执行训练任务并记录反馈 | 仅本人梳理/计划/记录 |
| COUNSELOR | 辅导员 | 查看汇总统计，把握学生整体状态 | 只看**汇总统计**，看不到任何个体记录 |
| PSY_TEACHER | 心理教师（咨询师） | 内容**终审**、专家复核、推荐规则审定 | 内容库全部（审核视角） |
| CONTENT_ADMIN | 内容管理员 | 情境/场景/问题选项/知识/任务的日常维护与提交送审 | 内容库全部（维护视角） |
| SYS_ADMIN | 系统管理员 | 用户与角色管理、操作日志、系统运维 | 全部管理面 |

规则：个体训练记录**只有学生本人**可见（含辅导员）。学生注册开放；其余 4 类角色由系统管理员创建。

## 3. 模块与功能点划分（10 模块）

标记：✔ = 雏形实现；◯ = 占位（接口/页面留桩）。

### M1 用户与权限 ✔
1. 注册（仅学生） 2. 登录 3. 退出 4. 获取当前用户 5. 修改密码 6. 用户列表/搜索/分页 7. 新建用户（管理员建其余 4 类角色） 8. 编辑用户角色/状态 9. 重置密码 10. 删除（软删）用户 11. 基于角色的接口权限控制（5 角色） 12. 操作日志记录（登录/内容变更/审核等关键动作）

### M6 情境与场景 ✔
13. 情境列表（学生端，仅启用） 14. 情境 CRUD（管理员） 15. 场景（每个情境下的具体案例场景）维护 16. 问题表现选项维护（按情境） 17. 情境启用/停用
> 五类情境种子：学业压力 ACAD、人际冲突 INTER、竞争失利 COMP、计划变化 PLAN、就业压力 CAREER

### M2 结构化梳理 ✔（核心模块，五步可存草稿）
18. 创建梳理会话（选情境） 19. 我的会话列表 20. 会话详情 21. 第 1 步：选择情境 22. 第 2 步：描述问题与场景（选问题表现 + 自由描述） 23. 第 3 步：识别想法与情绪（自由文本 + 情绪标签） 24. 第 4 步：明确训练目标（多选韧性五因素：目标专注/情绪控制/积极认知/家庭支持/人际协助） 25. 第 5 步：确认提交 26. **每步自动存草稿**（可中途退出继续） 27. 提交（状态：未开始→填写中→已提交→已生成）

### M4 推荐与解释 ◯（占位）
28. 生成推荐（会话提交后触发，`POST /sessions/{id}/generate`） 29. 推荐结果查看（任务清单 + 解释） 30. 规则配置只读列表（管理端占位页）
> 雏形实现为 `SimpleRuleRecommendService`：按情境 + 所选问题表现/目标因素与任务的标签做**关键词/标签匹配兜底**，输出「匹配依据」占位解释（注明知识图谱推理模块开发中）。接口签名与最终版一致，后续替换为「规则匹配 → 图谱召回 → 冲突消解 → 排序 → 三段式解释（命中规则—图谱路径—知识来源）」。匹配不到时给兜底通用任务。

### M5 训练执行与记录 ✔
31. 我的计划列表 32. 计划详情（含清单项） 33. 清单项打卡完成（写训练记录：文字 + 练习前后情绪自评 1-5 + 用时） 34. 计划整体反馈（评分 + 评语） 35. 计划关闭/完成
> 计划生成策略：Top-3 任务 + 按 7 天排期。

### M7 后台内容管理 ✔（雏形简化审核流）
36. 训练任务列表/搜索/分页 37. 新建/编辑任务 38. 任务提交送审（内容管理员） 39. 任务终审通过/驳回（心理教师） 40. 任务发布/下架 41. 知识条目列表/搜索/分页 42. 新建/编辑知识条目 43. 知识提交送审 44. 知识终审 45. 知识发布/下架
> 内容状态机：`DRAFT 草稿 → PENDING 待审 → PUBLISHED 已发布 / REJECTED 已驳回`；发布可下架回 DRAFT。每条内容带 `source_name` 来源与 `source_level` 可信等级（A/B/C）——为 M3 知识图谱入库预留。

### M3 知识库与知识图谱 ◯（占位）
46. 图谱实体/关系管理（不实现） 47. 图谱可视化（不实现） 48. 图谱质量指标看板（不实现）
> 雏形阶段知识库以 MySQL `knowledge_item` / `training_task` 两表承载；M3 启动后再迁入 Neo4j（约 100 实体 / 10 类关系）。

### M8 检索 ✔（简化）
49. 知识关键词检索 50. 任务关键词检索

### M9 统计报表 ✔（简化）
51. 总量看板（用户/会话/计划/任务数） 52. 各情境梳理量分布 53. 近 7 天会话趋势 54. 任务使用排行 55. 辅导员统计视图（与 51-54 同接口，只出汇总不出个体）

### M10 系统运维 ✔（简化）
56. 操作日志查询/分页 57. 健康检查接口

功能点合计约 57 项雏形 + 占位 3 项 + M3 后续扩展至 68；与开题「10 模块约 68 功能点」对齐（差额由 M3 图谱管理 11 项补齐）。

## 4. 数据库设计（雏形 15 表，MySQL 8，utf8mb4）

```sql
-- 用户
CREATE TABLE sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,           -- BCrypt
  real_name VARCHAR(50) NOT NULL,
  role VARCHAR(20) NOT NULL,                -- STUDENT/COUNSELOR/PSY_TEACHER/CONTENT_ADMIN/SYS_ADMIN
  email VARCHAR(100) DEFAULT NULL,
  status TINYINT NOT NULL DEFAULT 1,        -- 1 启用 0 禁用
  deleted TINYINT NOT NULL DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT NULL
);

-- 情境（5 类）
CREATE TABLE scenario (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(20) NOT NULL UNIQUE,         -- ACAD/INTER/COMP/PLAN/CAREER
  name VARCHAR(50) NOT NULL,
  description VARCHAR(500) DEFAULT '',
  sort_order INT NOT NULL DEFAULT 0,
  enabled TINYINT NOT NULL DEFAULT 1,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT NULL
);

-- 场景（情境下的具体案例场景）
CREATE TABLE scene (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  scenario_id BIGINT NOT NULL,
  title VARCHAR(100) NOT NULL,
  description VARCHAR(500) DEFAULT '',
  sort_order INT NOT NULL DEFAULT 0,
  enabled TINYINT NOT NULL DEFAULT 1
);

-- 问题表现选项（按情境，梳理第 2 步多选）
CREATE TABLE problem_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  scenario_id BIGINT NOT NULL,
  content VARCHAR(200) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0
);

-- 结构化梳理会话（五步，可存草稿）
CREATE TABLE assess_session (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  scenario_id BIGINT NOT NULL,
  step INT NOT NULL DEFAULT 1,              -- 当前进度 1-5
  status VARCHAR(20) NOT NULL DEFAULT 'FILLING', -- FILLING/SUBMITTED/GENERATED
  situation_desc TEXT,                      -- 第 2 步：问题与场景描述
  problem_ids JSON,                         -- 第 2 步：选中的问题表现 id 数组
  thoughts TEXT,                            -- 第 3 步：想法与情绪
  emotion_tags JSON,                        -- 第 3 步：情绪标签数组
  goal_factors JSON,                        -- 第 4 步：目标因素 ["目标专注",...]
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT NULL,
  submit_time DATETIME DEFAULT NULL,
  INDEX idx_user (user_id)
);

-- 训练任务（WHO 五技术分类 + 韧性五因素标签 + 来源分级）
CREATE TABLE training_task (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(30) NOT NULL UNIQUE,
  title VARCHAR(100) NOT NULL,
  category VARCHAR(20) NOT NULL,            -- 接地/解套/按价值行动/善意/留空间
  scenario_codes JSON,                      -- 适用情境 code 数组
  factor_codes JSON,                        -- 适用韧性因素数组
  content TEXT NOT NULL,                    -- 任务说明
  source_name VARCHAR(200) DEFAULT '',      -- 来源（如 WHO《压力之下，做重要的事》）
  source_level CHAR(1) DEFAULT 'B',         -- A 权威指南 / B 教材机构科普 / C 一般资料
  status VARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- DRAFT/PENDING/PUBLISHED/REJECTED
  reviewer_id BIGINT DEFAULT NULL,
  review_comment VARCHAR(500) DEFAULT '',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT NULL
);

-- 知识条目（M3 迁移图谱前的知识承载）
CREATE TABLE knowledge_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(30) NOT NULL UNIQUE,
  title VARCHAR(100) NOT NULL,
  category VARCHAR(50) DEFAULT '',
  content TEXT NOT NULL,
  scenario_codes JSON,
  source_name VARCHAR(200) DEFAULT '',
  source_level CHAR(1) DEFAULT 'B',
  status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
  reviewer_id BIGINT DEFAULT NULL,
  review_comment VARCHAR(500) DEFAULT '',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT NULL
);

-- 训练计划（一次梳理生成一份）
CREATE TABLE training_plan (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  session_id BIGINT NOT NULL UNIQUE,
  title VARCHAR(100) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE/COMPLETED/CLOSED
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 清单项（计划 × 任务 × 天）
CREATE TABLE plan_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_id BIGINT NOT NULL,
  task_id BIGINT NOT NULL,
  day_no INT NOT NULL,                      -- 第几天 1-7
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING/DONE/SKIPPED
  done_time DATETIME DEFAULT NULL,
  INDEX idx_plan (plan_id)
);

-- 训练记录（打卡）
CREATE TABLE training_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_item_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  content TEXT,                             -- 练习心得
  mood_before TINYINT,                      -- 练习前情绪自评 1-5
  mood_after TINYINT,                       -- 练习后情绪自评 1-5
  duration_min INT DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 计划整体反馈
CREATE TABLE plan_feedback (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_id BIGINT NOT NULL UNIQUE,
  rating TINYINT NOT NULL,                  -- 1-5
  comment VARCHAR(1000) DEFAULT '',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 规则配置（M4 占位表：雏形只读展示，最终版驱动规则推理）
CREATE TABLE rule_config (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(30) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  condition_json JSON,                      -- 条件表达（占位）
  priority INT NOT NULL DEFAULT 0,
  enabled TINYINT NOT NULL DEFAULT 1,
  remark VARCHAR(500) DEFAULT ''
);

-- 操作日志
CREATE TABLE operation_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  action VARCHAR(50) NOT NULL,              -- LOGIN / TASK_PUBLISH / TASK_REVIEW ...
  detail VARCHAR(1000) DEFAULT '',
  ip VARCHAR(50) DEFAULT '',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_time (create_time)
);
```

种子数据（`db/seed.sql`）：1 个 SYS_ADMIN（用户名 admin，密码首次登录后修改）、5 情境、每情境 2-3 场景与 4-6 问题选项、8-10 个 PUBLISHED 训练任务（含真实来源：WHO 五技术）、5-8 条 PUBLISHED 知识条目、2 条示例规则（仅展示）。**种子只经显式 SQL 脚本导入，不在代码运行时自动播种。**

## 5. 接口契约（约 50 个 REST，前缀 `/api`）

统一响应 `Result<T>{code,message,data,timestamp}`；分页 `PageResult<T>{records,total,page,size}`；鉴权 `Authorization: Bearer <JWT>`。

### 认证（公开）
| 方法 | 路径 | 说明 |
|---|---|---|
| POST | /auth/register | 学生注册 {username,password,realName,email?} |
| POST | /auth/login | {username,password} → {token,user} |
| GET | /auth/me | 当前用户 |
| PUT | /auth/password | {oldPassword,newPassword} |

### 情境（登录即可读）
| GET | /scenarios | 启用情境 + 场景 + 问题选项（一次带出，供梳理页） |

### 结构化梳理（登录用户）
| POST | /sessions | {scenarioId} 创建/复用 FILLING 会话 |
| GET | /sessions/mine | 我的会话列表 |
| GET | /sessions/{id} | 详情（仅本人） |
| PUT | /sessions/{id}/draft | {step, situationDesc?, problemIds?, thoughts?, emotionTags?, goalFactors?} 存草稿 |
| POST | /sessions/{id}/submit | FILLING→SUBMITTED |
| POST | /sessions/{id}/generate | SUBMITTED→GENERATED，生成训练计划（M4 占位实现） |

### 训练执行（登录用户）
| GET | /plans/mine | 我的计划 |
| GET | /plans/{id} | 计划详情含清单项与任务（仅本人） |
| POST | /plans/{id}/items/{itemId}/done | {content,moodBefore,moodAfter,durationMin} 打卡 |
| POST | /plans/{id}/feedback | {rating,comment} |

### 知识与任务（登录用户）
| GET | /knowledge?keyword=&page=&size= | 仅 PUBLISHED |
| GET | /tasks?keyword=&category=&page=&size= | 仅 PUBLISHED |

### 管理端 `/api/admin/**`（CONTENT_ADMIN/PSY_TEACHER/SYS_ADMIN 进入，方法级再细分）
| GET/POST/PUT/DELETE | /admin/users, /admin/users/{id} | 用户管理（SYS_ADMIN） |
| PUT | /admin/users/{id}/password | 重置密码 {newPassword}（SYS_ADMIN） |
| GET/POST/PUT/DELETE | /admin/scenarios(/{id}) | 情境 CRUD（CONTENT_ADMIN） |
| POST/PUT/DELETE | /admin/scenarios/{id}/scenes(/{sceneId}) | 场景维护 |
| POST/PUT/DELETE | /admin/scenarios/{id}/problems(/{problemId}) | 问题选项维护 |
| GET/POST/PUT | /admin/tasks(/{id}) | 任务管理（CONTENT_ADMIN） |
| POST | /admin/tasks/{id}/submit | DRAFT→PENDING（CONTENT_ADMIN） |
| POST | /admin/tasks/{id}/review | {approve,comment} PENDING→PUBLISHED/REJECTED（PSY_TEACHER） |
| POST | /admin/tasks/{id}/publish | DRAFT→PUBLISHED 直接发布（PSY_TEACHER，跳过送审） |
| POST | /admin/tasks/{id}/offline | PUBLISHED→DRAFT 下架（CONTENT_ADMIN/PSY_TEACHER） |
| 同上五条 | /admin/knowledge(/{id})... | 知识条目同构接口 |
| GET | /admin/rules | 规则只读列表（PSY_TEACHER 视角，占位） |
| GET | /admin/logs?page=&size=&action= | 操作日志（SYS_ADMIN） |

### 统计（COUNSELOR/SYS_ADMIN/PSY_TEACHER 可读，仅汇总）
| GET | /stats/summary | 总量 + 各情境分布 + 近 7 天趋势 + 任务使用排行 |

### 运维
| GET | /health | 存活检查（公开） |

角色注解：控制器用 `@PreAuthorize("hasRole('...')")`；学生端接口登录即可（任何角色都可自我训练，与「个体记录仅本人可见」不冲突）。

## 6. 关键状态机

```
梳理会话：FILLING（填写中，可反复存草稿）→ SUBMITTED（已提交）→ GENERATED（已生成推荐/计划）

内容（任务/知识）：DRAFT → PENDING → PUBLISHED（可下架回 DRAFT）
                       ↑__________REJECTED（驳回后可改回 DRAFT 再送审）

训练计划：ACTIVE → COMPLETED（全部清单项 DONE）→ 可 CLOSED
清单项：PENDING → DONE（打卡）｜SKIPPED
```

## 7. 目录结构

```
resilience-system/
├── DESIGN.md                  # 本文档
├── backend/                   # Spring Boot（包名 com.resilience）
│   └── src/main/resources/db/schema.sql, seed.sql
└── frontend/                  # Vue 3 + Vite
```

后端分层与模板一致：common / config / security / controller / service(+impl) / mapper / entity / dto / vo。

前端视图规划：
- 公共：LoginView、RegisterView
- 学生端（StudentLayout）：HomeView 情境选择 → AssessView 五步梳理 → PlanListView → PlanDetailView（清单+打卡+反馈）→ KnowledgeView（知识/任务浏览）→ ProfileView
- 管理端（AdminLayout）：DashboardView（统计）、ScenarioView、TaskManageView、KnowledgeManageView、UserManageView、RuleView（占位）、LogView

## 8. 雏形之后的路线（对齐开题进度）

1. 2026.12：补 M3——知识图谱初版（Neo4j + Spring Data Neo4j），知识/任务迁入图谱，保留 MySQL 业务表。
2. 2027.1：替换 `SimpleRuleRecommendService` 为「规则匹配 + Cypher 多跳召回 + 冲突消解 + 三段式解释」，规则由 `rule_config` 驱动。
3. Redis 缓存热点知识与梳理会话；JMeter 性能测试；单元测试覆盖规则与排序模块（目标 ≥60%）。
4. 合规要点持续保持：教育辅助声明与心理咨询渠道入口、个体记录仅本人可见、试用匿名编号。
