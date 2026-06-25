# Agent-Native CRUD Generator

基于 Harness Engineering 的 AI 自动生成 CRUD 项目。

## 项目结构

```
agent-crud-generator/
├── backend/          # Spring Boot 后端工程
├── frontend/         # Vue3 前端工程
├── skills/           # Agent Skills
│   ├── generate-entity/
│   ├── generate-backend/
│   ├── generate-frontend/
│   ├── build-check/
│   ├── ui-check/
│   └── auto-fix/
├── tasks/            # Agent Tasks
├── docs/             # 文档
│   ├── architecture/
│   ├── adr/
│   └── business/
└── outputs/          # 生成输出
```

## 技术栈

### 后端
- Spring Boot 2.7.x
- MyBatis Plus 3.5.x
- MySQL 8.0
- Lombok

### 前端
- Vue 3
- TypeScript
- Vite
- Element Plus
- Pinia
- Vue Router
- Axios

## 快速开始

### 后端启动
```bash
cd backend
mvn spring-boot:run
```

### 前端启动
```bash
cd frontend
npm install
npm run dev
```

## 开发阶段

| 阶段 | 内容 | 状态 |
|------|------|------|
| Phase 0 | Project Bootstrap | 进行中 |
| Phase 1 | Harness Foundation | 待开始 |
| Phase 2 | Generate Entity Agent | 待开始 |
| Phase 3 | Backend CRUD Agent | 待开始 |
| Phase 4 | Frontend CRUD Agent | 待开始 |
| Phase 5 | Validation Agent | 待开始 |
| Phase 6 | Auto Fix Agent | 待开始 |
| Phase 7 | End-to-End Workflow | 待开始 |
