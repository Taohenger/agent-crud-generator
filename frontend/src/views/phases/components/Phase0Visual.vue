<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="12">
        <h4>项目目录结构</h4>
        <div class="tree-box">
          <pre class="tree-text">
agent-crud-generator/
├── .git/                          # Git 仓库
├── backend/                       # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/
│       └── com/agentcrud/backend/
│           ├── BackendApplication.java
│           └── controller/
│               └── HealthController.java
├── frontend/                      # Vue3 前端
│   ├── package.json
│   ├── vite.config.ts
│   └── src/
│       ├── main.ts
│       ├── App.vue
│       └── router/index.ts
├── skills/                        # Agent Skills
├── tasks/                         # Agent Tasks
├── docs/                          # 文档
└── outputs/                       # 生成输出
          </pre>
        </div>
      </el-col>
      <el-col :span="12">
        <h4>技术栈</h4>
        <div class="stack-grid">
          <div class="stack-card">
            <div class="stack-icon">☕</div>
            <div class="stack-name">Spring Boot 2.7</div>
            <div class="stack-desc">后端框架</div>
          </div>
          <div class="stack-card">
            <div class="stack-icon">🗄️</div>
            <div class="stack-name">MyBatis Plus</div>
            <div class="stack-desc">数据访问</div>
          </div>
          <div class="stack-card">
            <div class="stack-icon">🗃️</div>
            <div class="stack-name">MySQL 8.0</div>
            <div class="stack-desc">数据库</div>
          </div>
          <div class="stack-card">
            <div class="stack-icon">⚡</div>
            <div class="stack-name">Vue 3</div>
            <div class="stack-desc">前端框架</div>
          </div>
          <div class="stack-card">
            <div class="stack-icon">🔷</div>
            <div class="stack-name">TypeScript</div>
            <div class="stack-desc">类型安全</div>
          </div>
          <div class="stack-card">
            <div class="stack-icon">🎨</div>
            <div class="stack-name">Element Plus</div>
            <div class="stack-desc">UI 组件库</div>
          </div>
        </div>

        <h4 style="margin-top: 20px">启动状态</h4>
        <div class="status-list">
          <div class="status-item success">
            <el-icon><CircleCheck /></el-icon>
            <span>Git 仓库已初始化</span>
          </div>
          <div class="status-item success">
            <el-icon><CircleCheck /></el-icon>
            <span>Spring Boot 工程就绪</span>
          </div>
          <div class="status-item success">
            <el-icon><CircleCheck /></el-icon>
            <span>Vue3 工程就绪</span>
          </div>
          <div class="status-item success">
            <el-icon><CircleCheck /></el-icon>
            <span>MySQL 配置完成</span>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { CircleCheck } from '@element-plus/icons-vue'
</script>

<style scoped>
.phase-visual {
  padding: 8px 0;
}
h4 {
  margin: 0 0 12px;
  font-size: 15px;
  color: #303133;
  border-left: 4px solid #409eff;
  padding-left: 8px;
}
.tree-box {
  background: #1e1e1e;
  border-radius: 8px;
  padding: 16px;
}
.tree-text {
  margin: 0;
  color: #4ec9b0;
  font-family: 'SF Mono', Monaco, monospace;
  font-size: 12px;
  line-height: 1.8;
  white-space: pre;
}
.stack-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}
.stack-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px;
  text-align: center;
  transition: all 0.2s;
}
.stack-card:hover {
  background: #ecf5ff;
  transform: translateY(-2px);
}
.stack-icon {
  font-size: 24px;
  margin-bottom: 4px;
}
.stack-name {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}
.stack-desc {
  font-size: 11px;
  color: #909399;
}
.status-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.status-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 13px;
}
.status-item.success {
  background: #f0f9eb;
  color: #67c23a;
}
</style>
