# 心韧训练 · 基于知识图谱推理的心理韧性情境训练系统（雏形）

毕业设计项目，系统雏形阶段。完整设计见 [DESIGN.md](DESIGN.md)。

> 本系统为**教育辅助工具**，不提供心理测评、诊断或干预；系统页面内提示用户在需要时联系学校心理咨询中心。

## 技术栈

- 前端：Vue 3 + Vite + Element Plus + Pinia + ECharts
- 后端：Spring Boot 3.2.5 + Spring Security + MyBatis-Plus + JJWT + MySQL 8
- 后续规划：Neo4j（知识图谱）、Redis（缓存）——雏形阶段暂缓，推荐先用标签匹配兜底

## 快速启动

### 1. 数据库

```bash
mysql -u root -p -e "CREATE DATABASE resilience DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
mysql -u root -p resilience < backend/src/main/resources/db/schema.sql
mysql -u root -p resilience < backend/src/main/resources/db/seed.sql
```

### 2. 后端（端口 8080）

配置以下环境变量（**不要写进任何文件**）：

| 变量 | 说明 |
|---|---|
| `DB_HOST` / `DB_NAME` / `DB_USER` / `DB_PASSWORD` | 数据库连接 |
| `JWT_SECRET` | JWT 签名密钥，≥32 字节 |

```bash
cd backend
mvn spring-boot:run
```

### 3. 前端（端口 5173，已代理 /api → 8080）

```bash
cd frontend
npm install
npm run dev
```

浏览器打开 http://localhost:5173 。

### 管理员初始密码引导

seed.sql 里 admin 的密码是**无效占位串**（密码不进代码仓库），首次部署后用后端自带工具生成哈希并写入：

```bash
cd backend
mvn -q compile dependency:build-classpath -Dmdep.outputFile=target/cp.txt
java -cp "target/classes;$(cat target/cp.txt)" com.resilience.tools.BcryptTool '你的初始密码'
# 把输出的一行 $2a$10$... 哈希写入：
mysql -u root -p resilience -e "UPDATE sys_user SET password='<输出的哈希>' WHERE username='admin'"
```

登录后请立即在「个人中心」修改密码。其余 4 类管理角色由系统管理员登录后在「用户管理」里创建。

## 模块与阶段标记

| 模块 | 状态 |
|---|---|
| M1 用户与权限 / M2 结构化梳理 / M5 训练执行 / M6 情境与场景 / M7 内容管理 / M8 检索 / M9 统计 / M10 运维 | 雏形已实现 |
| M4 推荐与解释 | 接口已留，`SimpleRuleRecommendService` 标签匹配兜底（TODO(M3/M4) 接图谱推理） |
| M3 知识库与知识图谱 | 占位，2026.12 接 Neo4j |
