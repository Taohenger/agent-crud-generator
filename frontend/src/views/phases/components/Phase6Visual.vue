<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="12">
        <h4>Feedback Loop 循环</h4>
        <div class="loop-diagram">
          <div class="loop-center">
            <div class="loop-core">
              <el-icon><Refresh /></el-icon>
              <span>Auto-Fix<br/>Skill</span>
            </div>
          </div>
          <div class="loop-steps">
            <div class="loop-step" style="--angle: 0deg">
              <div class="loop-badge">1</div>
              <div class="loop-label">生成代码</div>
            </div>
            <div class="loop-step" style="--angle: 72deg">
              <div class="loop-badge">2</div>
              <div class="loop-label">编译构建</div>
            </div>
            <div class="loop-step" style="--angle: 144deg">
              <div class="loop-badge">3</div>
              <div class="loop-label">检测错误</div>
            </div>
            <div class="loop-step" style="--angle: 216deg">
              <div class="loop-badge">4</div>
              <div class="loop-label">分析原因</div>
            </div>
            <div class="loop-step" style="--angle: 288deg">
              <div class="loop-badge">5</div>
              <div class="loop-label">自动修复</div>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <h4>修复策略</h4>
        <div class="fix-strategies">
          <div class="fix-item">
            <el-tag type="warning" size="small">缺少 import</el-tag>
            <span class="fix-arrow">→</span>
            <span class="fix-solution">自动分析并添加缺失的 import</span>
          </div>
          <div class="fix-item">
            <el-tag type="warning" size="small">类型不匹配</el-tag>
            <span class="fix-arrow">→</span>
            <span class="fix-solution">类型转换或修改字段类型</span>
          </div>
          <div class="fix-item">
            <el-tag type="warning" size="small">语法错误</el-tag>
            <span class="fix-arrow">→</span>
            <span class="fix-solution">根据上下文修复语法</span>
          </div>
          <div class="fix-item">
            <el-tag type="warning" size="small">缺少依赖</el-tag>
            <span class="fix-arrow">→</span>
            <span class="fix-solution">添加 Maven/Gradle 依赖</span>
          </div>
        </div>

        <h4 style="margin-top: 20px">修复流程示例</h4>
        <div class="fix-example">
          <div class="fix-step error">
            <el-icon><Close /></el-icon>
            <span>Build Failed: cannot find symbol 'QueryWrapper'</span>
          </div>
          <div class="fix-step ai">
            <el-icon><MagicStick /></el-icon>
            <span>AI 分析: 未使用的 import，已移除</span>
          </div>
          <div class="fix-step success">
            <el-icon><CircleCheck /></el-icon>
            <span>Build Success!</span>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { Refresh, Close, MagicStick, CircleCheck } from '@element-plus/icons-vue'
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
.loop-diagram {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  height: 320px;
}
.loop-center {
  position: relative;
  z-index: 2;
}
.loop-core {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #409eff 0%, #36cfc9 100%);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 12px;
  font-weight: 600;
  text-align: center;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}
.loop-core .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}
.loop-steps {
  position: absolute;
  width: 260px;
  height: 260px;
}
.loop-step {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: rotate(var(--angle)) translateX(130px) rotate(calc(-1 * var(--angle)));
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}
.loop-badge {
  width: 28px;
  height: 28px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}
.loop-label {
  font-size: 11px;
  color: #606266;
  white-space: nowrap;
}
.fix-strategies {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.fix-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: white;
  border-radius: 6px;
  font-size: 12px;
}
.fix-arrow {
  color: #409eff;
  font-weight: 600;
}
.fix-solution {
  color: #606266;
}
.fix-example {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.fix-step {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
}
.fix-step.error {
  background: #fef0f0;
  color: #f56c6c;
}
.fix-step.ai {
  background: #fdf6ec;
  color: #e6a23c;
}
.fix-step.success {
  background: #f0f9eb;
  color: #67c23a;
}
</style>
