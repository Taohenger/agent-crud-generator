<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="12">
        <h4>Harness 架构</h4>
        <div class="architecture-box">
          <div class="arch-layer">
            <div class="arch-label">Task Layer</div>
            <div class="arch-items">
              <span class="arch-item">create-customer.md</span>
            </div>
          </div>
          <div class="arch-arrow">↓</div>
          <div class="arch-layer">
            <div class="arch-label">Agent Layer</div>
            <div class="arch-items">
              <span class="arch-item">AGENTS.md</span>
              <span class="arch-item">Repository Memory</span>
            </div>
          </div>
          <div class="arch-arrow">↓</div>
          <div class="arch-layer">
            <div class="arch-label">Skill Layer</div>
            <div class="arch-items">
              <span class="arch-item">generate-entity</span>
              <span class="arch-item">generate-backend</span>
              <span class="arch-item">generate-frontend</span>
              <span class="arch-item">build-check</span>
              <span class="arch-item">ui-check</span>
              <span class="arch-item">auto-fix</span>
            </div>
          </div>
          <div class="arch-arrow">↓</div>
          <div class="arch-layer">
            <div class="arch-label">Application</div>
            <div class="arch-items">
              <span class="arch-item">Backend</span>
              <span class="arch-item">Frontend</span>
              <span class="arch-item">Database</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <h4>目录结构</h4>
        <div class="dir-tree">
          <div class="dir-item">
            <el-icon><Folder /></el-icon>
            <span>docs/</span>
            <div class="dir-children">
              <div class="dir-child"><el-icon><Folder /></el-icon> architecture/</div>
              <div class="dir-child"><el-icon><Folder /></el-icon> adr/</div>
              <div class="dir-child"><el-icon><Folder /></el-icon> business/</div>
            </div>
          </div>
          <div class="dir-item">
            <el-icon><Folder /></el-icon>
            <span>skills/</span>
            <div class="dir-children">
              <div class="dir-child"><el-icon><Document /></el-icon> generate-entity/SKILL.md</div>
              <div class="dir-child"><el-icon><Document /></el-icon> generate-backend/SKILL.md</div>
              <div class="dir-child"><el-icon><Document /></el-icon> generate-frontend/SKILL.md</div>
              <div class="dir-child"><el-icon><Document /></el-icon> build-check/SKILL.md</div>
              <div class="dir-child"><el-icon><Document /></el-icon> ui-check/SKILL.md</div>
              <div class="dir-child"><el-icon><Document /></el-icon> auto-fix/SKILL.md</div>
            </div>
          </div>
          <div class="dir-item">
            <el-icon><Folder /></el-icon>
            <span>tasks/</span>
            <div class="dir-children">
              <div class="dir-child"><el-icon><Document /></el-icon> create-customer.md</div>
            </div>
          </div>
        </div>

        <h4 style="margin-top: 20px">ADR 记录</h4>
        <div class="adr-list">
          <el-card class="adr-card" :body-style="{ padding: '12px' }">
            <div class="adr-title">ADR-001: 技术栈选择</div>
            <div class="adr-desc">Spring Boot 2.7 + Vue 3 + MyBatis Plus</div>
          </el-card>
          <el-card class="adr-card" :body-style="{ padding: '12px' }">
            <div class="adr-title">ADR-002: Agent-First 架构</div>
            <div class="adr-desc">Task → Agent → Skill → Tool → 验证 → 反馈</div>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { Folder, Document } from '@element-plus/icons-vue'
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
.architecture-box {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
}
.arch-layer {
  background: white;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
  border: 1px solid #e4e7ed;
}
.arch-label {
  font-size: 13px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 8px;
}
.arch-items {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}
.arch-item {
  background: #ecf5ff;
  color: #409eff;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 12px;
}
.arch-arrow {
  text-align: center;
  color: #909399;
  font-size: 16px;
  margin: 4px 0;
}
.dir-tree {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
}
.dir-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #303133;
  font-weight: 600;
  margin-bottom: 4px;
}
.dir-children {
  margin-left: 24px;
  margin-top: 4px;
}
.dir-child {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #606266;
  padding: 3px 0;
}
.adr-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.adr-card {
  background: #fdf6ec;
  border-color: #f5dab1;
}
.adr-title {
  font-weight: 600;
  font-size: 13px;
  color: #e6a23c;
  margin-bottom: 4px;
}
.adr-desc {
  font-size: 12px;
  color: #606266;
}
</style>
