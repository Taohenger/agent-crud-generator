<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="14">
        <h4>后端 CRUD 类关系</h4>
        <div class="class-diagram">
          <div class="class-box entity">
            <div class="class-name">Customer (Entity)</div>
            <div class="class-fields">
              - id: Long<br/>
              - name: String<br/>
              - phone: String<br/>
              - email: String
            </div>
          </div>
          <div class="relation-arrow">◄——</div>
          <div class="class-box mapper">
            <div class="class-name">CustomerMapper</div>
            <div class="class-extends">extends BaseMapper&lt;Customer&gt;</div>
          </div>
          <div class="relation-arrow">◄——</div>
          <div class="class-box service">
            <div class="class-name">CustomerService</div>
            <div class="class-extends">extends IService&lt;Customer&gt;</div>
          </div>
          <div class="relation-arrow">◄——</div>
          <div class="class-box service-impl">
            <div class="class-name">CustomerServiceImpl</div>
            <div class="class-extends">extends ServiceImpl&lt;Mapper, Customer&gt;</div>
            <div class="class-impl">implements CustomerService</div>
          </div>
          <div class="relation-arrow use">——uses——►</div>
          <div class="class-box controller">
            <div class="class-name">CustomerController</div>
            <div class="class-annotations">@RestController<br/>@RequestMapping("/api/customer")</div>
            <div class="class-methods">
              + GET / (list)<br/>
              + GET /page (page)<br/>
              + GET /{id} (get)<br/>
              + POST / (save)<br/>
              + PUT / (update)<br/>
              + DELETE /{id} (delete)
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="10">
        <h4>API 接口列表</h4>
        <div class="api-list">
          <div class="api-item get">
            <span class="api-method">GET</span>
            <span class="api-path">/api/customer</span>
            <span class="api-desc">查询全部</span>
          </div>
          <div class="api-item get">
            <span class="api-method">GET</span>
            <span class="api-path">/api/customer/page</span>
            <span class="api-desc">分页查询</span>
          </div>
          <div class="api-item get">
            <span class="api-method">GET</span>
            <span class="api-path">/api/customer/{id}</span>
            <span class="api-desc">根据 ID 查询</span>
          </div>
          <div class="api-item post">
            <span class="api-method">POST</span>
            <span class="api-path">/api/customer</span>
            <span class="api-desc">新增</span>
          </div>
          <div class="api-item put">
            <span class="api-method">PUT</span>
            <span class="api-path">/api/customer</span>
            <span class="api-desc">修改</span>
          </div>
          <div class="api-item delete">
            <span class="api-method">DELETE</span>
            <span class="api-path">/api/customer/{id}</span>
            <span class="api-desc">删除</span>
          </div>
        </div>

        <h4 style="margin-top: 20px">测试状态</h4>
        <div class="test-status">
          <div class="test-item">
            <el-icon><CircleCheck /></el-icon>
            <span>CustomerControllerTest</span>
            <el-tag type="success" size="small">通过</el-tag>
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
.class-diagram {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.class-box {
  border-radius: 6px;
  padding: 10px 14px;
  font-size: 12px;
  line-height: 1.6;
}
.class-name {
  font-weight: 700;
  font-size: 13px;
  margin-bottom: 4px;
}
.class-fields {
  color: #606266;
}
.class-extends {
  color: #909399;
  font-size: 11px;
}
.class-impl {
  color: #e6a23c;
  font-size: 11px;
}
.class-annotations {
  color: #67c23a;
  font-size: 11px;
}
.class-methods {
  color: #606266;
  margin-top: 4px;
}
.entity {
  background: #fde2e2;
  border: 1px solid #f89898;
}
.mapper {
  background: #e0eaff;
  border: 1px solid #a0c4ff;
}
.service {
  background: #fff3e0;
  border: 1px solid #ffcc80;
}
.service-impl {
  background: #fce4ec;
  border: 1px solid #f48fb1;
}
.controller {
  background: #e8f5e9;
  border: 1px solid #a5d6a7;
}
.relation-arrow {
  text-align: center;
  color: #909399;
  font-size: 13px;
}
.relation-arrow.use {
  color: #409eff;
}
.api-list {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.api-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 10px;
  border-radius: 4px;
  background: white;
  font-size: 12px;
}
.api-method {
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 10px;
  font-weight: 700;
  color: white;
  min-width: 44px;
  text-align: center;
}
.get .api-method { background: #67c23a; }
.post .api-method { background: #409eff; }
.put .api-method { background: #e6a23c; }
.delete .api-method { background: #f56c6c; }
.api-path {
  font-family: monospace;
  color: #303133;
  font-weight: 600;
}
.api-desc {
  color: #909399;
  font-size: 11px;
  margin-left: auto;
}
.test-status {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px;
}
.test-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #303133;
}
.test-item .el-icon {
  color: #67c23a;
}
</style>
