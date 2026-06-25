<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="12">
        <h4>Entity 生成流程</h4>
        <div class="flow-box">
          <div class="flow-step">
            <div class="flow-num">1</div>
            <div class="flow-content">
              <div class="flow-title">输入 YAML</div>
              <pre class="flow-code">Customer:
  - id: Long
  - name: String
  - phone: String
  - email: String</pre>
            </div>
          </div>
          <div class="flow-arrow">→</div>
          <div class="flow-step">
            <div class="flow-num">2</div>
            <div class="flow-content">
              <div class="flow-title">AI 理解 + 生成</div>
              <div class="flow-desc">generate-entity Skill 调用 LLM<br/>生成 Java Entity 代码</div>
            </div>
          </div>
          <div class="flow-arrow">→</div>
          <div class="flow-step">
            <div class="flow-num">3</div>
            <div class="flow-content">
              <div class="flow-title">输出 Entity</div>
              <pre class="flow-code">@Data
@TableName("customer")
public class Customer {
  @TableId(type = IdType.AUTO)
  private Long id;
  private String name;
  private String phone;
  private String email;
}</pre>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <h4>生成结果</h4>
        <div class="result-box">
          <div class="result-item">
            <el-icon><CircleCheck /></el-icon>
            <span>Customer.java 生成成功</span>
            <el-tag type="success" size="small">编译通过</el-tag>
          </div>
          <div class="result-item">
            <el-icon><CircleCheck /></el-icon>
            <span>Lombok @Data 注解</span>
            <el-tag type="info" size="small">自动添加</el-tag>
          </div>
          <div class="result-item">
            <el-icon><CircleCheck /></el-icon>
            <span>MyBatis Plus @TableName</span>
            <el-tag type="info" size="small">自动添加</el-tag>
          </div>
          <div class="result-item">
            <el-icon><CircleCheck /></el-icon>
            <span>@TableId 主键注解</span>
            <el-tag type="info" size="small">自动添加</el-tag>
          </div>
        </div>

        <h4 style="margin-top: 20px">MVP 闭环验证</h4>
        <div class="mvp-flow">
          <div class="mvp-step done">Task 输入</div>
          <div class="mvp-arrow">→</div>
          <div class="mvp-step done">Skill 调用</div>
          <div class="mvp-arrow">→</div>
          <div class="mvp-step done">AI 生成</div>
          <div class="mvp-arrow">→</div>
          <div class="mvp-step done">代码输出</div>
          <div class="mvp-arrow">→</div>
          <div class="mvp-step done">编译验证</div>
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
.flow-box {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
}
.flow-step {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  background: white;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 8px;
  border: 1px solid #e4e7ed;
}
.flow-num {
  width: 28px;
  height: 28px;
  background: #409eff;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 600;
  flex-shrink: 0;
}
.flow-title {
  font-weight: 600;
  font-size: 13px;
  margin-bottom: 6px;
}
.flow-code {
  background: #1e1e1e;
  color: #4ec9b0;
  padding: 8px;
  border-radius: 4px;
  font-size: 11px;
  font-family: monospace;
  margin: 0;
  overflow-x: auto;
}
.flow-desc {
  font-size: 12px;
  color: #606266;
  line-height: 1.6;
}
.flow-arrow {
  text-align: center;
  color: #409eff;
  font-size: 18px;
  margin: 4px 0;
}
.result-box {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.result-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: #303133;
}
.result-item .el-icon {
  color: #67c23a;
}
.mvp-flow {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.mvp-step {
  padding: 8px 14px;
  border-radius: 20px;
  font-size: 12px;
  background: #f5f7fa;
  color: #909399;
}
.mvp-step.done {
  background: #f0f9eb;
  color: #67c23a;
  font-weight: 600;
}
.mvp-arrow {
  color: #c0c4cc;
  font-size: 14px;
}
</style>
