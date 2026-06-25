<template>
  <div class="phase-visual">
    <el-row :gutter="24">
      <el-col :span="12">
        <h4>前端组件结构</h4>
        <div class="component-tree">
          <div class="comp-root">
            <el-icon><Monitor /></el-icon>
            <span>App.vue</span>
          </div>
          <div class="comp-children">
            <div class="comp-item">
              <el-icon><HomeFilled /></el-icon>
              <span>HomeView.vue</span>
              <span class="comp-desc">首页 + 侧边导航</span>
            </div>
            <div class="comp-item">
              <el-icon><UserFilled /></el-icon>
              <span>CustomerList.vue</span>
              <span class="comp-desc">列表 + 分页 + 搜索</span>
            </div>
            <div class="comp-item sub">
              <el-icon><Edit /></el-icon>
              <span>新增/编辑弹窗 (el-dialog)</span>
            </div>
            <div class="comp-item sub">
              <el-icon><Delete /></el-icon>
              <span>删除确认 (MessageBox)</span>
            </div>
            <div class="comp-item">
              <el-icon><Connection /></el-icon>
              <span>customer.ts (API)</span>
              <span class="comp-desc">axios 封装</span>
            </div>
            <div class="comp-item">
              <el-icon><Link /></el-icon>
              <span>router/index.ts</span>
              <span class="comp-desc">路由配置</span>
            </div>
          </div>
        </div>
      </el-col>
      <el-col :span="12">
        <h4>页面功能预览</h4>
        <div class="page-preview">
          <div class="preview-header">
            <span class="preview-title">客户管理</span>
            <span class="preview-btn">+ 新增客户</span>
          </div>
          <div class="preview-table">
            <div class="preview-row preview-head">
              <span>ID</span>
              <span>姓名</span>
              <span>电话</span>
              <span>邮箱</span>
              <span>操作</span>
            </div>
            <div class="preview-row">
              <span>1</span>
              <span>张三</span>
              <span>13800138000</span>
              <span>zhangsan@example.com</span>
              <span class="preview-actions">
                <span class="action">编辑</span>
                <span class="action danger">删除</span>
              </span>
            </div>
            <div class="preview-row">
              <span>2</span>
              <span>李四</span>
              <span>13900139000</span>
              <span>lisi@example.com</span>
              <span class="preview-actions">
                <span class="action">编辑</span>
                <span class="action danger">删除</span>
              </span>
            </div>
          </div>
          <div class="preview-pagination">
            <span>&lt; Prev</span>
            <span class="page-num active">1</span>
            <span class="page-num">2</span>
            <span class="page-num">3</span>
            <span>Next &gt;</span>
          </div>
        </div>

        <h4 style="margin-top: 20px">技术栈</h4>
        <div class="tech-tags">
          <el-tag>Vue 3</el-tag>
          <el-tag>TypeScript</el-tag>
          <el-tag>Element Plus</el-tag>
          <el-tag>Pinia</el-tag>
          <el-tag>Vue Router</el-tag>
          <el-tag>Axios</el-tag>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { Monitor, HomeFilled, UserFilled, Edit, Delete, Connection, Link } from '@element-plus/icons-vue'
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
.component-tree {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
}
.comp-root {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
  color: #303133;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 8px;
}
.comp-children {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.comp-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: white;
  border-radius: 6px;
  font-size: 13px;
  color: #303133;
}
.comp-item.sub {
  margin-left: 24px;
  background: #fafafa;
  font-size: 12px;
  color: #606266;
}
.comp-desc {
  margin-left: auto;
  font-size: 11px;
  color: #909399;
}
.page-preview {
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}
.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 14px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
}
.preview-title {
  font-weight: 600;
  font-size: 13px;
}
.preview-btn {
  background: #409eff;
  color: white;
  padding: 4px 10px;
  border-radius: 4px;
  font-size: 11px;
}
.preview-table {
  padding: 8px;
}
.preview-row {
  display: grid;
  grid-template-columns: 40px 1fr 1fr 1fr 80px;
  gap: 8px;
  padding: 8px;
  font-size: 11px;
  border-bottom: 1px solid #f0f0f0;
}
.preview-head {
  font-weight: 600;
  color: #909399;
  background: #fafafa;
}
.preview-actions {
  display: flex;
  gap: 6px;
}
.action {
  color: #409eff;
  cursor: pointer;
}
.action.danger {
  color: #f56c6c;
}
.preview-pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  padding: 10px;
  font-size: 11px;
  color: #606266;
  border-top: 1px solid #e4e7ed;
}
.page-num {
  padding: 2px 8px;
  border-radius: 3px;
  cursor: pointer;
}
.page-num.active {
  background: #409eff;
  color: white;
}
.tech-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
