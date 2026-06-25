<template>
  <div class="auto-fix-workspace">
    <!-- 工作流程状态栏 -->
    <div class="workflow-status">
      <div class="status-step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
        <div class="step-icon">
          <el-icon v-if="currentStep > 1"><Check /></el-icon>
          <span v-else>1</span>
        </div>
        <div class="step-info">
          <div class="step-title">编译项目</div>
          <div class="step-desc">执行 Maven/npm 编译</div>
        </div>
      </div>
      
      <div class="status-line" :class="{ active: currentStep > 1 }"></div>
      
      <div class="status-step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
        <div class="step-icon">
          <el-icon v-if="currentStep > 2"><Check /></el-icon>
          <span v-else>2</span>
        </div>
        <div class="step-info">
          <div class="step-title">AI 分析</div>
          <div class="step-desc">诊断错误根因</div>
        </div>
      </div>
      
      <div class="status-line" :class="{ active: currentStep > 2 }"></div>
      
      <div class="status-step" :class="{ active: currentStep >= 3, completed: currentStep > 3 }">
        <div class="step-icon">
          <el-icon v-if="currentStep > 3"><Check /></el-icon>
          <span v-else>3</span>
        </div>
        <div class="step-info">
          <div class="step-title">自动修复</div>
          <div class="step-desc">应用 AI 修复</div>
        </div>
      </div>
      
      <div class="status-line" :class="{ active: currentStep > 3 }"></div>
      
      <div class="status-step" :class="{ active: currentStep >= 4 }">
        <div class="step-icon">
          <span>4</span>
        </div>
        <div class="step-info">
          <div class="step-title">验证结果</div>
          <div class="step-desc">重新编译确认</div>
        </div>
      </div>
    </div>

    <!-- 控制面板 -->
    <div class="control-panel">
      <el-card class="control-card">
        <div class="project-selector">
          <el-radio-group v-model="selectedProject">
            <el-radio-button label="backend">后端 (Maven)</el-radio-button>
            <el-radio-button label="frontend">前端 (npm)</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="action-buttons">
          <el-button 
            type="primary" 
            size="large"
            :loading="isCompiling"
            @click="startAutoFix"
            class="auto-fix-btn"
          >
            <el-icon v-if="!isCompiling"><MagicStick /></el-icon>
            {{ isCompiling ? '处理中...' : '一键自动修复' }}
          </el-button>
          
          <el-button 
            size="large"
            @click="compileOnly"
            :loading="isCompiling"
            :disabled="isCompiling"
          >
            仅编译
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 结果展示区 -->
    <div class="results-area">
      <!-- 编译结果 -->
      <el-card v-if="compileResult" class="result-card compile-result">
        <template #header>
          <div class="card-header">
            <span>
              <el-icon :color="compileResult.success ? '#67c23a' : '#f56c6c'">
                <CircleCheck v-if="compileResult.success" />
                <CircleClose v-else />
              </el-icon>
              编译结果
            </span>
            <span class="duration">耗时: {{ compileResult.duration }}ms</span>
          </div>
        </template>
        
        <div v-if="compileResult.success" class="success-message">
          <el-icon color="#67c23a" :size="48"><SuccessFilled /></el-icon>
          <h3>编译成功！</h3>
          <p>没有发现错误，可以继续开发</p>
        </div>
        
        <div v-else class="error-summary">
          <div class="summary-header">
            <el-icon color="#f56c6c" :size="32"><WarningFilled /></el-icon>
            <div>
              <h3>发现 {{ compileResult.errorCount }} 个错误</h3>
              <p>正在分析错误原因...</p>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 错误列表 -->
      <el-card v-if="compileResult && compileResult.errors.length > 0" class="result-card error-list">
        <template #header>
          <div class="card-header">
            <span>
              <el-icon color="#f56c6c"><DocumentDelete /></el-icon>
              错误详情
            </span>
            <el-tag type="danger">{{ compileResult.errors.length }} 个错误</el-tag>
          </div>
        </template>
        
        <div class="error-items">
          <div 
            v-for="(error, index) in compileResult.errors" 
            :key="index"
            class="error-item"
            :class="{ fixed: error.fixed }"
          >
            <div class="error-header">
              <el-tag size="small" type="danger">{{ error.type }}</el-tag>
              <span class="error-location">{{ error.location }}</span>
              <el-button 
                v-if="!error.fixed"
                type="primary" 
                size="small"
                :loading="fixingErrorIndex === index"
                @click="fixSingleError(index)"
              >
                AI 修复
              </el-button>
              <el-tag v-else type="success" size="small">已修复</el-tag>
            </div>
            <div class="error-message">{{ error.message }}</div>
            <div v-if="error.suggestion" class="error-suggestion">
              <el-icon color="#409eff"><InfoFilled /></el-icon>
              <span>{{ error.suggestion }}</span>
            </div>
          </div>
        </div>
      </el-card>

      <!-- AI 分析结果 -->
      <el-card v-if="compileResult && compileResult.aiSuggestion" class="result-card ai-analysis">
        <template #header>
          <div class="card-header">
            <span>
              <el-icon color="#409eff"><Cpu /></el-icon>
              AI 分析与修复建议
            </span>
          </div>
        </template>
        
        <div class="ai-content">
          <pre>{{ compileResult.aiSuggestion }}</pre>
        </div>
        
        <div class="ai-actions">
          <el-button type="primary" @click="applyAllFixes" :loading="isFixing">
            <el-icon><MagicStick /></el-icon>
            应用所有修复
          </el-button>
        </div>
      </el-card>

      <!-- 修复进度 -->
      <el-card v-if="isFixing" class="result-card fixing-progress">
        <template #header>
          <div class="card-header">
            <span>
              <el-icon color="#409eff" class="is-loading"><Loading /></el-icon>
              正在修复...
            </span>
          </div>
        </template>
        
        <el-progress 
          :percentage="fixProgress" 
          :status="fixProgress === 100 ? 'success' : undefined"
        />
        
        <div class="fix-log">
          <div v-for="(log, index) in fixLogs" :key="index" class="log-item">
            <el-icon :color="log.type === 'success' ? '#67c23a' : '#909399'">
              <Check v-if="log.type === 'success'" />
              <InfoFilled v-else />
            </el-icon>
            <span>{{ log.message }}</span>
          </div>
        </div>
      </el-card>

      <!-- 最终结果 -->
      <el-card v-if="finalResult" class="result-card final-result">
        <template #header>
          <div class="card-header">
            <span>
              <el-icon :color="finalResult.allFixed ? '#67c23a' : '#e6a23c'">
                <CircleCheck v-if="finalResult.allFixed" />
                <Warning v-else />
              </el-icon>
              最终结果
            </span>
          </div>
        </template>
        
        <div class="result-summary">
          <div class="result-stat">
            <div class="stat-value">{{ finalResult.foundErrors }}</div>
            <div class="stat-label">发现错误</div>
          </div>
          <div class="result-stat success">
            <div class="stat-value">{{ finalResult.fixedCount }}</div>
            <div class="stat-label">已修复</div>
          </div>
          <div class="result-stat error">
            <div class="stat-value">{{ finalResult.foundErrors - finalResult.fixedCount }}</div>
            <div class="stat-label">待处理</div>
          </div>
        </div>
        
        <el-alert
          :title="finalResult.message"
          :type="finalResult.allFixed ? 'success' : 'warning'"
          :closable="false"
        />
      </el-card>
    </div>

    <!-- 控制台输出 -->
    <el-card v-if="compileResult && compileResult.output" class="console-output">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><Monitor /></el-icon>
            编译输出
          </span>
          <el-button size="small" @click="copyOutput">复制</el-button>
        </div>
      </template>
      
      <pre class="output-content">{{ compileResult.output }}</pre>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Check,
  CircleCheck,
  CircleClose,
  WarningFilled,
  SuccessFilled,
  DocumentDelete,
  InfoFilled,
  Cpu,
  MagicStick,
  Loading,
  Warning,
  Monitor
} from '@element-plus/icons-vue'
import { compileApi } from '@/api/compile'
import type { CompileResult, ErrorInfo, FixResult, AutomateFixResult } from '@/api/compile'

// 状态
const selectedProject = ref<'backend' | 'frontend'>('backend')
const isCompiling = ref(false)
const isFixing = ref(false)
const fixingErrorIndex = ref<number | null>(null)
const currentStep = ref(0)
const fixProgress = ref(0)
const fixLogs = ref<Array<{ type: 'info' | 'success'; message: string }>>([])

// 结果
const compileResult = ref<CompileResult | null>(null)
const finalResult = ref<AutomateFixResult | null>(null)

// 一键自动修复
const startAutoFix = async () => {
  currentStep.value = 1
  isCompiling.value = true
  compileResult.value = null
  finalResult.value = null
  fixLogs.value = []
  fixProgress.value = 0
  
  try {
    // 步骤1: 编译
    ElMessage.info('开始编译...')
    const res = await compileApi.runCompile(selectedProject.value, 'compile')
    
    if (res.data.code === 200) {
      compileResult.value = res.data.data!
      currentStep.value = 2
      
      if (compileResult.value.success) {
        currentStep.value = 4
        ElMessage.success('编译成功！')
        return
      }
      
      // 步骤2: AI 分析（自动进行）
      ElMessage.info('正在分析错误...')
      await new Promise(resolve => setTimeout(resolve, 1000))
      currentStep.value = 3
      
      // 步骤3: 自动修复
      ElMessage.info('开始自动修复...')
      await performAutoFix()
      
      // 步骤4: 验证
      currentStep.value = 4
      await verifyFixes()
      
    } else {
      ElMessage.error(res.data.message || '编译失败')
    }
  } catch (error: any) {
    ElMessage.error('编译过程出错: ' + (error.message || '未知错误'))
  } finally {
    isCompiling.value = false
  }
}

// 仅编译
const compileOnly = async () => {
  isCompiling.value = true
  compileResult.value = null
  
  try {
    ElMessage.info('开始编译...')
    const res = await compileApi.runCompile(selectedProject.value, 'compile')
    
    if (res.data.code === 200) {
      compileResult.value = res.data.data!
      
      if (compileResult.value.success) {
        ElMessage.success('编译成功！')
      } else {
        ElMessage.warning(`发现 ${compileResult.value.errorCount} 个错误`)
      }
    }
  } catch (error: any) {
    ElMessage.error('编译失败: ' + (error.message || '未知错误'))
  } finally {
    isCompiling.value = false
  }
}

// 执行自动修复
const performAutoFix = async () => {
  isFixing.value = true
  fixProgress.value = 0
  
  if (!compileResult.value || compileResult.value.errors.length === 0) {
    isFixing.value = false
    return
  }
  
  const errors = compileResult.value.errors
  const totalErrors = errors.length
  let fixedCount = 0
  
  for (let i = 0; i < errors.length; i++) {
    fixProgress.value = Math.round((i / totalErrors) * 100)
    
    const error = errors[i]
    fixLogs.value.push({
      type: 'info',
      message: `正在修复: ${error.location} - ${error.message.substring(0, 50)}...`
    })
    
    try {
      const res = await compileApi.autoFix({
        project: selectedProject.value,
        filePath: error.location.split(':')[0],
        errorType: error.type,
        errorMessage: error.message,
        lineNumber: parseInt(error.location.split(':')[1]) || 0
      })
      
      if (res.data.code === 200 && res.data.data?.success) {
        error.fixed = true
        fixedCount++
        fixLogs.value.push({
          type: 'success',
          message: `✅ 已修复: ${error.location}`
        })
      } else {
        fixLogs.value.push({
          type: 'info',
          message: `⚠️ 跳过: ${error.location} (无法自动修复)`
        })
      }
    } catch (error: any) {
      fixLogs.value.push({
        type: 'info',
        message: `❌ 失败: ${error.message}`
      })
    }
  }
  
  fixProgress.value = 100
  isFixing.value = false
  
  ElMessage.success(`修复完成: ${fixedCount}/${totalErrors} 个错误已修复`)
}

// 修复单个错误
const fixSingleError = async (index: number) => {
  if (!compileResult.value) return
  
  fixingErrorIndex.value = index
  const error = compileResult.value.errors[index]
  
  try {
    const res = await compileApi.autoFix({
      project: selectedProject.value,
      filePath: error.location.split(':')[0],
      errorType: error.type,
      errorMessage: error.message,
      lineNumber: parseInt(error.location.split(':')[1]) || 0
    })
    
    if (res.data.code === 200 && res.data.data?.success) {
      error.fixed = true
      ElMessage.success('错误已修复')
    } else {
      ElMessage.error('修复失败')
    }
  } catch (error: any) {
    ElMessage.error('修复出错: ' + (error.message || '未知错误'))
  } finally {
    fixingErrorIndex.value = null
  }
}

// 应用所有修复
const applyAllFixes = async () => {
  try {
    await ElMessageBox.confirm(
      '将自动修复所有可修复的错误，是否继续？',
      '确认修复',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await performAutoFix()
  } catch {
    // 用户取消
  }
}

// 验证修复
const verifyFixes = async () => {
  ElMessage.info('验证修复结果...')
  
  try {
    const res = await compileApi.runCompile(selectedProject.value, 'compile')
    
    if (res.data.code === 200) {
      const result = res.data.data!
      finalResult.value = {
        success: result.success,
        allFixed: result.success,
        message: result.success 
          ? '所有错误已修复，编译通过！' 
          : `仍有 ${result.errorCount} 个错误未修复`,
        foundErrors: compileResult.value?.errorCount || 0,
        fixedCount: compileResult.value?.errors.filter(e => e.fixed).length || 0
      }
      
      if (result.success) {
        ElMessage.success('验证通过！所有错误已修复')
      } else {
        ElMessage.warning('部分错误未完全修复，请手动处理')
      }
    }
  } catch (error: any) {
    ElMessage.error('验证失败: ' + (error.message || '未知错误'))
  }
}

// 复制输出
const copyOutput = () => {
  if (compileResult.value?.output) {
    navigator.clipboard.writeText(compileResult.value.output)
    ElMessage.success('已复制到剪贴板')
  }
}
</script>

<style scoped>
.auto-fix-workspace {
  padding: 24px;
  max-width: 1400px;
  margin: 0 auto;
}

/* 工作流程状态 */
.workflow-status {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32px;
  padding: 24px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.status-step {
  display: flex;
  align-items: center;
  gap: 16px;
  opacity: 0.4;
  transition: all 0.3s ease;
}

.status-step.active {
  opacity: 1;
}

.status-step.completed .step-icon {
  background: #67c23a;
  border-color: #67c23a;
  color: white;
}

.step-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: #f5f7fa;
  border: 2px solid #dcdfe6;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 18px;
  color: #606266;
  transition: all 0.3s ease;
}

.status-step.active .step-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
}

.step-info {
  text-align: left;
}

.step-title {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
}

.step-desc {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.status-line {
  width: 80px;
  height: 2px;
  background: #dcdfe6;
  margin: 0 24px;
  transition: all 0.3s ease;
}

.status-line.active {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

/* 控制面板 */
.control-panel {
  margin-bottom: 24px;
}

.control-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.project-selector {
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  gap: 16px;
}

.auto-fix-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  font-weight: 600;
  padding: 20px 40px;
  font-size: 16px;
}

.auto-fix-btn:hover {
  background: linear-gradient(135deg, #5a70d9 0%, #6a4292 100%);
}

/* 结果展示区 */
.results-area {
  display: grid;
  gap: 24px;
}

.result-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
}

.card-header span {
  display: flex;
  align-items: center;
  gap: 8px;
}

.duration {
  font-size: 13px;
  color: #909399;
  font-weight: normal;
}

/* 成功消息 */
.success-message {
  text-align: center;
  padding: 48px 24px;
}

.success-message h3 {
  margin: 16px 0 8px;
  color: #67c23a;
}

.success-message p {
  color: #909399;
}

/* 错误摘要 */
.error-summary {
  padding: 24px;
}

.summary-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.summary-header h3 {
  margin: 0 0 4px;
  color: #f56c6c;
}

.summary-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

/* 错误列表 */
.error-items {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.error-item {
  padding: 16px;
  background: #fef0f0;
  border-radius: 8px;
  border-left: 4px solid #f56c6c;
  transition: all 0.3s ease;
}

.error-item.fixed {
  background: #f0f9ff;
  border-left-color: #67c23a;
}

.error-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.error-location {
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
  color: #606266;
  flex: 1;
}

.error-message {
  font-family: 'JetBrains Mono', monospace;
  font-size: 14px;
  color: #303133;
  margin-bottom: 8px;
}

.error-suggestion {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  color: #409eff;
  background: #ecf5ff;
  padding: 8px 12px;
  border-radius: 4px;
}

/* AI 分析 */
.ai-content {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;
}

.ai-content pre {
  white-space: pre-wrap;
  word-wrap: break-word;
  font-family: 'JetBrains Mono', monospace;
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
  margin: 0;
}

.ai-actions {
  text-align: center;
}

/* 修复进度 */
.fix-log {
  margin-top: 20px;
  max-height: 300px;
  overflow-y: auto;
}

.log-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
  border-bottom: 1px solid #f5f7fa;
}

.log-item:last-child {
  border-bottom: none;
}

/* 最终结果 */
.result-summary {
  display: flex;
  justify-content: center;
  gap: 48px;
  margin-bottom: 24px;
  padding: 24px;
  background: #f5f7fa;
  border-radius: 8px;
}

.result-stat {
  text-align: center;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.result-stat.success .stat-value {
  color: #67c23a;
}

.result-stat.error .stat-value {
  color: #f56c6c;
}

/* 控制台输出 */
.console-output {
  margin-top: 24px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.output-content {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 20px;
  border-radius: 8px;
  font-family: 'JetBrains Mono', monospace;
  font-size: 13px;
  line-height: 1.6;
  overflow-x: auto;
  max-height: 400px;
  overflow-y: auto;
  margin: 0;
}

@media (max-width: 768px) {
  .workflow-status {
    flex-direction: column;
    gap: 16px;
  }
  
  .status-line {
    width: 2px;
    height: 24px;
    margin: 0;
  }
  
  .action-buttons {
    flex-direction: column;
  }
}
</style>
