<template>
  <Layout>
    <div class="home-page">
      <!-- 欢迎横幅 -->
      <el-row :gutter="24" class="hero-section">
        <el-col :span="16">
          <div class="hero-card">
            <div class="hero-content">
              <el-tag type="primary" effect="dark" size="large" round class="hero-badge">
                <el-icon><MagicStick /></el-icon>
                &nbsp;AI-Powered
              </el-tag>
              <h1 class="hero-title">Agent CRUD Generator</h1>
              <p class="hero-desc">
                基于 Harness Engineering 的 AI 驱动代码生成平台
                <br />
                输入模块定义，一键生成完整前后端 CRUD 代码
              </p>
              <div class="hero-actions">
                <el-button type="primary" size="large" @click="$router.push('/agent')">
                  <el-icon><MagicStick /></el-icon>
                  &nbsp;开始生成
                </el-button>
                <el-button size="large" @click="$router.push('/customer')">
                  查看示例
                </el-button>
              </div>
            </div>
            <div class="hero-decoration">
              <div class="deco-circle c1"></div>
              <div class="deco-circle c2"></div>
              <div class="deco-circle c3"></div>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="quick-card stat-vertical">
            <div class="stat-item">
              <div class="stat-icon purple">
                <el-icon :size="28"><Box /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">1</div>
                <div class="stat-label">已生成模块</div>
              </div>
            </div>
            <el-divider />
            <div class="stat-item">
              <div class="stat-icon blue">
                <el-icon :size="28"><Document /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">500+</div>
                <div class="stat-label">代码行数</div>
              </div>
            </div>
            <el-divider />
            <div class="stat-item">
              <div class="stat-icon green">
                <el-icon :size="28"><Cpu /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">6</div>
                <div class="stat-label">Agent 技能</div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 功能卡片 -->
      <h2 class="section-title">核心能力</h2>
      <el-row :gutter="20">
        <el-col :span="8" v-for="(feature, idx) in features" :key="idx">
          <el-card class="feature-card" :body-style="{ padding: '24px' }">
            <div class="feature-icon" :class="feature.color">
              <el-icon :size="28">
                <component :is="feature.icon" />
              </el-icon>
            </div>
            <h3 class="feature-title">{{ feature.title }}</h3>
            <p class="feature-desc">{{ feature.desc }}</p>
          </el-card>
        </el-col>
      </el-row>

      <!-- 技术栈 -->
      <h2 class="section-title">技术栈</h2>
      <el-row :gutter="16">
        <el-col :span="6" v-for="(tech, idx) in techStack" :key="idx">
          <el-card class="tech-card" :body-style="{ padding: '20px' }">
            <div class="tech-name">{{ tech.name }}</div>
            <div class="tech-tag">{{ tech.tag }}</div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import {
  MagicStick,
  Box,
  Document,
  Cpu,
  Connection,
  Setting,
  Refresh,
  View
} from '@element-plus/icons-vue'
import Layout from '@/components/Layout.vue'

const features = [
  {
    icon: MagicStick,
    title: 'AI 代码生成',
    desc: '基于大语言模型，智能生成完整 CRUD 代码',
    color: 'purple'
  },
  {
    icon: Connection,
    title: '多模型支持',
    desc: '支持 OpenAI / Claude / DeepSeek / 智谱 / Moonshot',
    color: 'blue'
  },
  {
    icon: Refresh,
    title: '自动修复',
    desc: '构建失败自动分析错误并尝试修复',
    color: 'green'
  }
]

const techStack = [
  { name: 'Spring Boot', tag: 'Backend' },
  { name: 'MyBatis Plus', tag: 'ORM' },
  { name: 'Vue 3', tag: 'Frontend' },
  { name: 'Element Plus', tag: 'UI' }
]
</script>

<style scoped>
.home-page {
  max-width: 1200px;
  margin: 0 auto;
}

.hero-section {
  margin-bottom: 32px;
}

.hero-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 48px 40px;
  color: white;
  position: relative;
  overflow: hidden;
  min-height: 280px;
  display: flex;
  align-items: center;
}

.hero-content {
  position: relative;
  z-index: 2;
}

.hero-badge {
  margin-bottom: 16px;
  background: rgba(255, 255, 255, 0.2);
  border: none;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px 0;
  line-height: 1.2;
}

.hero-desc {
  font-size: 15px;
  opacity: 0.9;
  line-height: 1.8;
  margin: 0 0 24px 0;
}

.hero-actions {
  display: flex;
  gap: 12px;
}

.hero-actions .el-button--primary {
  background: white;
  color: #667eea;
  border: none;
}

.hero-actions .el-button--primary:hover {
  background: rgba(255, 255, 255, 0.9);
  color: #667eea;
}

.hero-decoration {
  position: absolute;
  right: 0;
  top: 0;
  width: 50%;
  height: 100%;
  pointer-events: none;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.c1 {
  width: 200px;
  height: 200px;
  right: -60px;
  top: -80px;
}

.c2 {
  width: 120px;
  height: 120px;
  right: 80px;
  bottom: -40px;
}

.c3 {
  width: 60px;
  height: 60px;
  right: 180px;
  top: 40px;
}

.quick-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  height: 100%;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-icon.purple {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.blue {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.green {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1e293b;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: #64748b;
  margin-top: 4px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #1e293b;
  margin: 32px 0 20px 0;
  padding-left: 12px;
  border-left: 4px solid #6366f1;
}

.feature-card {
  border-radius: 12px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.feature-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.feature-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 16px;
}

.feature-icon.purple {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.feature-icon.blue {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.feature-icon.green {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.feature-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 8px 0;
}

.feature-desc {
  font-size: 14px;
  color: #64748b;
  line-height: 1.6;
  margin: 0;
}

.tech-card {
  border-radius: 12px;
  text-align: center;
  transition: all 0.3s ease;
}

.tech-card:hover {
  border-color: #6366f1;
}

.tech-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 6px;
}

.tech-tag {
  font-size: 12px;
  color: #6366f1;
  background: #eef2ff;
  display: inline-block;
  padding: 2px 10px;
  border-radius: 10px;
}
</style>
