<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="12">
        <h4>验证流程</h4>
        <div class="validate-flow">
          <div class="v-step">
            <div class="v-icon">📝</div>
            <div class="v-title">build-check</div>
            <div class="v-desc">后端编译 + 测试</div>
            <div class="v-cmd">mvn clean compile</div>
            <div class="v-cmd">mvn test</div>
          </div>
          <div class="v-arrow">↓</div>
          <div class="v-step">
            <div class="v-icon">🔨</div>
            <div class="v-title">前端构建</div>
            <div class="v-desc">npm run build</div>
          </div>
          <div class="v-arrow">↓</div>
          <div class="v-step">
            <div class="v-icon">🖥️</div>
            <div class="v-title">ui-check</div>
            <div class="v-desc">页面可访问性检查</div>
          </div>
          <div class="v-arrow">↓</div>
          <div class="v-step">
            <div class="v-icon">📊</div>
            <div class="v-title">生成报告</div>
            <div class="v-desc">build-report.md</div>
            <div class="v-desc">ui-report.md</div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <h4>测试覆盖</h4>
        <div class="test-coverage">
          <div class="cov-item">
            <span class="cov-name">CustomerControllerTest</span>
            <el-progress :percentage="100" status="success" :stroke-width="8" />
          </div>
          <div class="cov-item">
            <span class="cov-name">Health Check</span>
            <el-progress :percentage="100" status="success" :stroke-width="8" />
          </div>
          <div class="cov-item">
            <span class="cov-name">Create Customer</span>
            <el-progress :percentage="100" status="success" :stroke-width="8" />
          </div>
          <div class="cov-item">
            <span class="cov-name">List Customers</span>
            <el-progress :percentage="100" status="success" :stroke-width="8" />
          </div>
        </div>

        <h4 style="margin-top: 20px">验证脚本</h4>
        <div class="script-list">
          <div class="script-item">
            <el-icon><Document /></el-icon>
            <span>skills/build-check/build-check.sh</span>
            <el-tag type="success" size="small">可执行</el-tag>
          </div>
          <div class="script-item">
            <el-icon><Document /></el-icon>
            <span>skills/ui-check/ui-check.sh</span>
            <el-tag type="success" size="small">可执行</el-tag>
          </div>
          <div class="script-item">
            <el-icon><Document /></el-icon>
            <span>run-workflow.sh</span>
            <el-tag type="success" size="small">可执行</el-tag>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { Document } from '@element-plus/icons-vue'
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
.validate-flow {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.v-step {
  background: white;
  border-radius: 8px;
  padding: 14px 20px;
  text-align: center;
  width: 200px;
  border: 1px solid #e4e7ed;
}
.v-icon {
  font-size: 24px;
  margin-bottom: 6px;
}
.v-title {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}
.v-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}
.v-cmd {
  font-family: monospace;
  font-size: 11px;
  color: #67c23a;
  background: #f0f9eb;
  padding: 2px 6px;
  border-radius: 3px;
  margin-top: 4px;
  display: inline-block;
}
.v-arrow {
  color: #c0c4cc;
  font-size: 18px;
}
.test-coverage {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.cov-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.cov-name {
  font-size: 12px;
  color: #606266;
}
.script-list {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.script-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #303133;
  padding: 6px 10px;
  background: white;
  border-radius: 4px;
}
.script-item .el-icon {
  color: #409eff;
}
</style>
