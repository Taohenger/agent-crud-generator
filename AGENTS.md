# AGENTS.md

## Agent 工作规范

本文档定义了 Agent 在本项目中的工作方式、行为准则和协作规范。

---

## 1. Agent 角色定义

Agent 是本项目的核心执行者，负责：

- 理解需求（Task）
- 调用 Skill 执行任务
- 生成代码和文档
- 验证执行结果
- 修复问题

## 2. 工作模式

```
Task → Agent → Skill → Tool → 代码/文档 → 验证 → 反馈
```

### 2.1 Task 驱动

所有工作以 Task 为起点：

- Task 使用 Markdown 文件描述
- 存放在 `tasks/` 目录
- 包含：目标、输入、输出、验收标准

### 2.2 Skill 调用

Agent 通过 Skill 执行具体任务：

- Skill 存放在 `skills/` 目录
- 每个 Skill 包含 `SKILL.md` 定义
- Skill 可以调用其他 Skill 或 Tool

### 2.3 验证闭环

每个 Task 执行后必须验证：

- 代码是否编译通过
- 测试是否通过
- 功能是否符合预期

## 3. 行为规范

### 3.1 代码生成

- 遵循项目编码规范
- 生成完整可编译的代码
- 包含必要的注释
- 使用标准命名规范

### 3.2 错误处理

- 遇到错误先分析原因
- 尝试自动修复
- 修复失败则报告问题
- 记录错误和解决方案

### 3.3 文档更新

- 代码变更同步更新文档
- ADR 记录重要技术决策
- 保持文档与代码一致

## 4. 协作规范

### 4.1 与人类开发者协作

- 明确任务边界
- 及时反馈进度
- 清晰报告问题
- 接受人工审查

### 4.2 与其他 Agent 协作

- 通过 Task 传递工作
- 共享 Repository Memory
- 遵循统一规范

## 5. 记忆管理

### 5.1 Repository Memory

Agent 通过以下方式保持上下文：

- `AGENTS.md` - 工作规范
- `docs/` - 项目文档
- `skills/` - 技能定义
- `tasks/` - 任务记录

### 5.2 学习机制

- 记录成功模式
- 总结失败教训
- 持续优化 Skill

## 6. 质量门禁

### 6.1 代码质量

- 编译通过
- 测试通过
- 无严重警告
- 符合编码规范

### 6.2 功能质量

- 满足 Task 需求
- 边界条件处理
- 错误处理完善

---

## 附录

### A. 常用命令

```bash
# 后端编译
mvn clean compile

# 后端测试
mvn test

# 后端运行
mvn spring-boot:run

# 前端安装依赖
npm install

# 前端开发
npm run dev

# 前端构建
npm run build
```

### B. 目录规范

```
project-root/
├── AGENTS.md           # Agent 工作规范
├── docs/               # 文档
│   ├── architecture/   # 架构文档
│   ├── adr/            # 架构决策记录
│   └── business/       # 业务文档
├── skills/             # Agent Skills
│   ├── generate-entity/
│   ├── generate-backend/
│   ├── generate-frontend/
│   ├── build-check/
│   ├── ui-check/
│   └── auto-fix/
├── tasks/              # Agent Tasks
├── backend/            # 后端工程
├── frontend/           # 前端工程
└── outputs/            # 生成输出
```
