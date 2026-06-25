# 系统架构

## 整体架构

```
┌─────────────────────────────────────────────────────────────┐
│                        Agent CRUD Generator                  │
├─────────────────────────────────────────────────────────────┤
│  Task Layer                                                  │
│  ├── create-customer.md                                      │
│  └── ...                                                     │
├─────────────────────────────────────────────────────────────┤
│  Agent Layer                                                 │
│  ├── AGENTS.md (工作规范)                                     │
│  └── Repository Memory                                       │
├─────────────────────────────────────────────────────────────┤
│  Skill Layer                                                 │
│  ├── generate-entity                                         │
│  ├── generate-backend                                        │
│  ├── generate-frontend                                       │
│  ├── build-check                                             │
│  ├── ui-check                                                │
│  └── auto-fix                                                │
├─────────────────────────────────────────────────────────────┤
│  Application Layer                                           │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐       │
│  │   Backend    │  │   Frontend   │  │   Database   │       │
│  │  Spring Boot │  │   Vue 3      │  │   MySQL      │       │
│  └──────────────┘  └──────────────┘  └──────────────┘       │
└─────────────────────────────────────────────────────────────┘
```

## 数据流

```
User Input (YAML)
      ↓
Task Parser
      ↓
Agent (理解需求)
      ↓
Skill Dispatcher
      ↓
┌─────────────┬─────────────┐
↓             ↓             ↓
generate-  generate-   generate-
entity     backend     frontend
      ↓             ↓             ↓
   Entity      Backend     Frontend
   Code         Code        Code
      ↓             ↓             ↓
      └─────────────┴─────────────┘
                    ↓
              build-check
                    ↓
              ┌─────┴─────┐
              ↓           ↓
           Success     Failed
              ↓           ↓
         Deliver      auto-fix
                        ↓
                    Retry
```

## 模块关系

| 模块 | 职责 | 依赖 |
|------|------|------|
| Task | 需求描述 | 无 |
| Agent | 需求理解、调度 | Task, Skill |
| Skill | 能力封装 | Agent, Tool |
| Backend | 后端服务 | Skill, Database |
| Frontend | 前端页面 | Skill, Backend |
| Database | 数据存储 | Backend |
