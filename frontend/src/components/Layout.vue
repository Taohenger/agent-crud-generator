<template>
  <div class="app-layout">
    <el-container class="layout-container">
      <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
        <div class="logo-area">
          <div class="logo-icon">
            <el-icon :size="24"><MagicStick /></el-icon>
          </div>
          <transition name="fade">
            <span v-show="!isCollapse" class="logo-text">Agent CRUD</span>
          </transition>
        </div>

        <el-menu
          :default-active="$route.path"
          router
          :collapse="isCollapse"
          :collapse-transition="false"
          class="layout-menu"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <template #title>首页</template>
          </el-menu-item>
          <el-menu-item index="/customer">
            <el-icon><UserFilled /></el-icon>
            <template #title>客户管理</template>
          </el-menu-item>
          <el-menu-item index="/agent">
            <el-icon><MagicStick /></el-icon>
            <template #title>AI 生成器</template>
          </el-menu-item>
          <el-menu-item index="/auto-fix">
            <el-icon><Tools /></el-icon>
            <template #title>自动修复</template>
          </el-menu-item>
          <el-menu-item index="/settings">
            <el-icon><Setting /></el-icon>
            <template #title>AI 配置</template>
          </el-menu-item>
          <el-menu-item index="/phases">
            <el-icon><View /></el-icon>
            <template #title>阶段可视化</template>
          </el-menu-item>
        </el-menu>

        <div class="aside-footer">
          <el-button
          text
          size="small"
          @click="toggleCollapse"
          class="collapse-btn"
        >
          <el-icon>
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <span v-show="!isCollapse">&nbsp;&nbsp;收起菜单</span>
        </el-button>
        </div>
      </el-aside>

      <el-container class="main-container">
        <el-header class="layout-header">
          <div class="header-left">
            <el-breadcrumb separator="/">
              <el-breadcrumb-item v-for="(item, index) in breadcrumbs" :key="index">
                {{ item }}
              </el-breadcrumb-item>
            </el-breadcrumb>
          </div>
          <div class="header-right">
            <el-tooltip content="AI 状态" placement="bottom">
              <div class="status-indicator" :class="aiStatus">
                <span class="status-dot"></span>
                <span class="status-text">AI {{ aiStatusText }}</span>
              </div>
            </el-tooltip>
          </div>
        </el-header>

        <el-main class="layout-main">
          <slot></slot>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import {
  HomeFilled,
  UserFilled,
  MagicStick,
  Setting,
  View,
  Expand,
  Fold
} from '@element-plus/icons-vue'
import { useAiConfigStore } from '@/stores/aiConfig'

const route = useRoute()
const store = useAiConfigStore()

const isCollapse = ref(false)

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const breadcrumbs = computed(() => {
  const path = route.path
  const map: Record<string, string[]> = {
    '/': ['首页'],
    '/customer': ['首页', '客户管理'],
    '/agent': ['首页', 'AI 生成器'],
    '/settings': ['首页', 'AI 配置'],
    '/phases': ['首页', '阶段可视化']
  }
  return map[path] || ['首页']
})

const aiStatus = computed(() => {
  if (!store.activeConfig) return 'disconnected'
  return store.activeConfig.lastTestResult === 'success' ? 'connected' : 'warning'
})

const aiStatusText = computed(() => {
  if (!store.activeConfig) return '未配置'
  return store.activeConfig.lastTestResult === 'success' ? '已连接' : '未验证'
})
</script>

<style scoped>
.app-layout {
  height: 100vh;
  width: 100%;
  overflow: hidden;
}

.layout-container {
  height: 100%;
}

.layout-aside {
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  overflow: hidden;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.logo-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.logo-text {
  color: #f1f5f9;
  font-weight: 700;
  font-size: 16px;
  letter-spacing: 0.5px;
  white-space: nowrap;
}

.layout-menu {
  border-right: none;
  background: transparent;
  flex: 1;
  padding-top: 12px 0;
}

.layout-menu :deep(.el-menu-item) {
  height: 48px;
  line-height: 48px;
  margin: 4px 12px;
  border-radius: 8px;
  color: #94a3b8;
  transition: all 0.2s ease;
}

.layout-menu :deep(.el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.06);
  color: #e2e8f0;
}

.layout-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(99, 102, 241, 0.2) 0%, transparent 100%);
  color: #818cf8;
  border-left: 3px solid #6366f1;
}

.layout-menu :deep(.el-menu-item.is-active)::before {
  display: none;
}

.aside-footer {
  padding: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
}

.collapse-btn {
  width: 100%;
  justify-content: center;
  color: #94a3b8;
  padding: 8px;
  border-radius: 6px;
}

.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #e2e8f0;
}

.main-container {
  display: flex;
  flex-direction: column;
  background: #f8fafc;
}

.layout-header {
  background: white;
  border-bottom: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  height: 60px;
  flex-shrink: 0;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 13px;
}

.status-indicator.connected {
  background: #ecfdf5;
  color: #059669;
}

.status-indicator.warning {
  background: #fffbeb;
  color: #d97706;
}

.status-indicator.disconnected {
  background: #f1f5f9;
  color: #64748b;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: currentColor;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.layout-main {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background: #f8fafc;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
