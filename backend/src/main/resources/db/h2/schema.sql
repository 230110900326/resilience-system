-- =====================================================================
-- 基于知识图谱推理的心理韧性情境训练系统 —— 数据库结构（雏形 13 表）
-- 依据 DESIGN.md 第 4 节 DDL，MySQL 8，utf8mb4
-- 仅通过显式脚本导入执行，不在应用启动时自动运行
-- =====================================================================

DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS scenario;
DROP TABLE IF EXISTS scene;
DROP TABLE IF EXISTS problem_item;
DROP TABLE IF EXISTS assess_session;
DROP TABLE IF EXISTS training_task;
DROP TABLE IF EXISTS knowledge_item;
DROP TABLE IF EXISTS training_plan;
DROP TABLE IF EXISTS plan_item;
DROP TABLE IF EXISTS training_record;
DROP TABLE IF EXISTS plan_feedback;
DROP TABLE IF EXISTS rule_config;
DROP TABLE IF EXISTS operation_log;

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
  problem_ids TEXT,                         -- 第 2 步：选中的问题表现 id 数组
  thoughts TEXT,                            -- 第 3 步：想法与情绪
  emotion_tags TEXT,                        -- 第 3 步：情绪标签数组
  goal_factors TEXT,                        -- 第 4 步：目标因素 ["目标专注",...]
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT NULL,
  submit_time DATETIME DEFAULT NULL
);

-- 训练任务（WHO 五技术分类 + 韧性五因素标签 + 来源分级）
CREATE TABLE training_task (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  code VARCHAR(30) NOT NULL UNIQUE,
  title VARCHAR(100) NOT NULL,
  category VARCHAR(20) NOT NULL,            -- 接地/解套/按价值行动/善意/留空间
  scenario_codes TEXT,                      -- 适用情境 code 数组
  factor_codes TEXT,                        -- 适用韧性因素数组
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
  scenario_codes TEXT,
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
  done_time DATETIME DEFAULT NULL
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
  condition_json TEXT,                      -- 条件表达（占位）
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
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user ON assess_session (user_id);
CREATE INDEX idx_plan ON plan_item (plan_id);
CREATE INDEX idx_time ON operation_log (create_time);
