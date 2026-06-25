<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="24">
        <h4>完整 End-to-End 工作流</h4>
        <div class="e2e-flow">
          <div class="e2e-step">
            <div class="e2e-icon">📝</div>
            <div class="e2e-title">Task</div>
            <div class="e2e-desc">create-customer.md</div>
          </div>
          <div class="e2e-arrow">→</div>
          <div class="e2e-step">
            <div class="e2e-icon">🤖</div>
            <div class="e2e-title">Agent</div>
            <div class="e2e-desc">理解需求</div>
          </div>
          <div class="e2e-arrow">→</div>
          <div class="e2e-step">
            <div class="e2e-icon">⚙️</div>
            <div class="e2e-title">Generate Backend</div>
            <div class="e2e-desc">Entity + Mapper + Service + Controller</div>
          </div>
          <div class="e2e-arrow">→</div>
          <div class="e2e-step">
            <div class="e2e-icon">🎨</div>
            <div class="e2e-title">Generate Frontend</div>
            <div class="e2e-desc">Vue 页面 + API + 路由</div>
          </div>
          <div class="e2e-arrow">→</div>
          <div class="e2e-step">
            <div class="e2e-icon">🔨</div>
            <div class="e2e-title">Build</div>
            <div class="e2e-desc">编译 + 构建</div>
          </div>
          <div class="e2e-arrow">→</div>
          <div class="e2e-step">
            <div class="e2e-icon">🧪</div>
            <div class="e2e-title">Test</div>
            <div class="e2e-desc">单元测试 + UI 测试</div>
          </div>
          <div class="e2e-arrow">→</div>
          <div class="e2e-step">
            <div class="e2e-icon">🔧</div>
            <div class="e2e-title">Fix</div>
            <div class="e2e-desc">自动修复错误</div>
          </div>
          <div class="e2e-arrow">→</div>
          <div class="e2e-step deliver">
            <div class="e2e-icon">🚀</div>
            <div class="e2e-title">Deliver</div>
            <div class="e2e-desc">可运行模块</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="24" style="margin-top: 20px">
      <el-col :span="12">
        <h4>里程碑达成</h4>
        <div class="milestone-list">
          <div class="ms-item done">
            <el-icon><CircleCheck /></el-icon>
            <div class="ms-info">
              <div class="ms-name">M0: Harness Ready</div>
              <div class="ms-desc">规范体系建立完成</div>
            </div>
          </div>
          <div class="ms-item done">
            <el-icon><CircleCheck /></el-icon>
            <div class="ms-info">
              <div class="ms-name">M1: First Working Agent</div>
              <div class="ms-desc">首个 Skill 验证成功</div>
            </div>
          </div>
          <div class="ms-item done">
            <el-icon><CircleCheck /></el-icon>
            <div class="ms-info">
              <div class="ms-name">M2: Backend CRUD Agent</div>
              <div class="ms-desc">后端完整 CRUD 生成</div>
            </div>
          </div>
          <div class="ms-item done">
            <el-icon><CircleCheck /></el-icon>
            <div class="ms-info">
              <div class="ms-name">M3: Frontend CRUD Agent</div>
              <div class="ms-desc">前端页面生成</div>
            </div>
          </div>
          <div class="ms-item done">
            <el-icon><CircleCheck /></el-icon>
            <div class="ms-info">
              <div class="ms-name">M4: Validation Agent</div>
              <div class="ms-desc">自动验证能力</div>
            </div>
          </div>
          <div class="ms-item done">
            <el-icon><CircleCheck /></el-icon>
            <div class="ms-info">
              <div class="ms-name">M5: Feedback Loop</div>
              <div class="ms-desc">自动修复能力</div>
            </div>
          </div>
          <div class="ms-item done">
            <el-icon><CircleCheck /></el-icon>
            <div class="ms-info">
              <div class="ms-name">M6: Agent Native CRUD Generator</div>
              <div class="ms-desc">完整工作流交付</div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <h4>项目统计</h4>
        <div class="stats-grid">
          <div class="stat-box">
            <div class="stat-num">7</div>
            <div class="stat-text">Phase 全部完成</div>
          </div>
          <div class="stat-box">
            <div class="stat-num">6</div>
            <div class="stat-text">里程碑达成</div>
          </div>
          <div class="stat-box">
            <div class="stat-num">49</div>
            <div class="stat-text">文件生成</div>
          </div>
          <div class="stat-box">
            <div class="stat-num">5</div>
            <div class="stat-text">Git 提交</div>
          </div>
          <div class="stat-box">
            <div class="stat-num">5</div>
            <div class="stat-text">AI 提供商支持</div>
          </div>
          <div class="stat-box">
            <div class="stat-num">6</div>
            <div class="stat-text">Agent Skills</div>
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
.e2e-flow {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 6px;
  overflow-x: auto;
}
.e2e-step {
  background: white;
  border-radius: 8px;
  padding: 12px 10px;
  text-align: center;
  min-width: 90px;
  border: 1px solid #e4e7ed;
  flex-shrink: 0;
}
.e2e-step.deliver {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: white;
  border: none;
}
.e2e-icon {
  font-size: 24px;
  margin-bottom: 6px;
}
.e2e-title {
  font-weight: 600;
  font-size: 12px;
}
.e2e-desc {
  font-size: 10px;
  color: #909399;
  margin-top: 4px;
}
.e2e-step.deliver .e2e-desc {
  color: rgba(255,255,255,0.8);
}
.e2e-arrow {
  color: #c0c4cc;
  font-size: 16px;
  flex-shrink: 0;
}
.milestone-list {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.ms-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: white;
  border-radius: 6px;
}
.ms-item .el-icon {
  color: #67c23a;
  font-size: 20px;
}
.ms-name {
  font-weight: 600;
  font-size: 13px;
  color: #303133;
}
.ms-desc {
  font-size: 11px;
  color: #909399;
}
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}
.stat-box {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  text-align: center;
}
.stat-num {
  font-size: 28px;
  font-weight: 700;
  color: #409eff;
  line-height: 1;
  margin-bottom: 6px;
}
.stat-text {
  font-size: 12px;
  color: #606266;
}
</style>
