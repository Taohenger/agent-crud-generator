<template>
  <Layout>
    <div class="phases-page">
      <!-- 统计卡片 -->
      <el-row :gutter="16" class="stats-row">
        <el-col :span="6">
          <div class="stat-card total">
            <div class="stat-content">
              <div class="stat-value">8</div>
              <div class="stat-label">总阶段数</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="28"><Collection /></el-icon>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card completed">
            <div class="stat-content">
              <div class="stat-value">8</div>
              <div class="stat-label">已完成</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="28"><CircleCheck /></el-icon>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card milestones">
            <div class="stat-content">
              <div class="stat-value">6</div>
              <div class="stat-label">里程碑数</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="28"><Flag /></el-icon>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card files">
            <div class="stat-content">
              <div class="stat-value">50+</div>
              <div class="stat-label">文件总数</div>
            </div>
            <div class="stat-icon">
              <el-icon :size="28"><Document /></el-icon>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 步骤条 -->
      <el-card class="steps-card" shadow="never">
        <el-steps :active="activeStepIndex + 1" finish-status="success" align-center>
          <el-step
            v-for="(phase, index) in phases"
            :key="index"
            :title="phase.shortTitle"
            :description="phase.week"
          />
        </el-steps>
      </el-card>

      <!-- 阶段详情 -->
      <el-card v-if="selectedPhase" class="detail-card" shadow="never">
        <template #header>
          <div class="detail-header">
            <div class="detail-title">
              <el-tag :type="selectedPhase.status === 'completed' ? 'success' : 'primary'" effect="dark" size="large" round>
                {{ selectedPhase.status === 'completed' ? '已完成' : '进行中' }}
              </el-tag>
              <h2>{{ selectedPhase.title }}</h2>
              <span class="detail-week">{{ selectedPhase.week }}</span>
            </div>
            <el-progress
              :percentage="selectedPhase.progress"
              :status="selectedPhase.progress === 100 ? 'success' : ''"
              style="width: 220px"
            />
          </div>
        </template>

        <el-row :gutter="24">
          <el-col :span="16">
            <h3 class="section-subtitle">阶段描述</h3>
            <p class="phase-desc">{{ selectedPhase.description }}</p>

            <h3 class="section-subtitle">输出物</h3>
            <el-timeline>
              <el-timeline-item
                v-for="(output, idx) in selectedPhase.outputs"
                :key="idx"
                :type="output.done ? 'success' : 'primary'"
                :icon="output.done ? CircleCheck : Clock"
              >
                {{ output.name }}
                <span v-if="output.file" class="file-link">({{ output.file }})</span>
              </el-timeline-item>
            </el-timeline>

            <h3 class="section-subtitle">验收标准</h3>
            <div class="acceptance-list">
              <div v-for="(item, idx) in selectedPhase.acceptance" :key="idx" class="acceptance-item">
                <el-icon color="#10b981"><CircleCheckFilled /></el-icon>
                <span>{{ item }}</span>
              </div>
            </div>
          </el-col>

          <el-col :span="8">
            <h3 class="section-subtitle">相关文件</h3>
            <div class="file-tree">
              <div v-for="(file, idx) in selectedPhase.files" :key="idx" class="file-item">
                <el-icon color="#6366f1"><Document /></el-icon>
                <span>{{ file }}</span>
              </div>
            </div>

            <div v-if="selectedPhase.milestone" class="milestone-section">
              <h3 class="section-subtitle">里程碑</h3>
              <div class="milestone-card">
                <el-icon :size="24" color="#fbbf24"><Trophy /></el-icon>
                <div class="milestone-name">{{ selectedPhase.milestone }}</div>
                <el-tag type="success" effect="dark" size="small">已达成</el-tag>
              </div>
            </div>
          </el-col>
        </el-row>

        <el-divider />

        <h3 class="section-subtitle">阶段切换</h3>
        <div class="phase-switcher">
          <el-button
            v-for="(phase, idx) in phases"
            :key="idx"
            :type="selectedPhase.id === phase.id ? 'primary' : 'default'"
            size="small"
            @click="selectPhase(idx)"
          >
            Phase {{ idx }}
          </el-button>
        </div>
      </el-card>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import {
  Collection,
  CircleCheck,
  Flag,
  Document,
  Clock,
  Trophy,
  CircleCheckFilled
} from '@element-plus/icons-vue'
import Layout from '@/components/Layout.vue'

interface Phase {
  id: string
  title: string
  shortTitle: string
  week: string
  status: string
  progress: number
  description: string
  outputs: { name: string; done: boolean; file?: string }[]
  acceptance: string[]
  files: string[]
  milestone: string | null
}

const activeStepIndex = ref(7)

const phases: Phase[] = [
  {
    id: 'phase0',
    title: 'Phase 0: Project Bootstrap',
    shortTitle: 'Project Bootstrap',
    week: '第1周',
    status: 'completed',
    progress: 100,
    description: '完成项目基础环境搭建：Git 仓库初始化、Spring Boot 后端工程、Vue3 前端工程、MySQL 数据库连接、项目规范文档、基础目录结构。',
    outputs: [
      { name: 'Git 仓库初始化', done: true, file: '.git/' },
      { name: 'Spring Boot 工程', done: true, file: 'backend/pom.xml' },
      { name: 'Vue3 工程', done: true, file: 'frontend/package.json' },
      { name: 'MySQL 数据库', done: true, file: 'application.yml' },
      { name: '项目规范文档', done: true, file: 'README.md' }
    ],
    acceptance: [
      'mvn spring-boot:run 启动成功',
      'npm run dev 启动成功',
      'SELECT 1 执行成功',
      'git clone 可用'
    ],
    files: [
      'backend/pom.xml',
      'BackendApplication.java',
      'frontend/package.json',
      'vite.config.ts',
      'application.yml',
      'README.md'
    ],
    milestone: null
  },
  {
    id: 'phase1',
    title: 'Phase 1: Harness Foundation',
    shortTitle: 'Harness Foundation',
    week: '第2周',
    status: 'completed',
    progress: 100,
    description: '建立未来所有 Agent 共用的 Harness 基础设施：AGENTS.md 工作规范、docs 文档目录、skills 技能目录、tasks 任务目录、ADR 决策记录。',
    outputs: [
      { name: 'AGENTS.md v1', done: true, file: 'AGENTS.md' },
      { name: 'docs 目录结构', done: true, file: 'docs/' },
      { name: 'skills 目录结构', done: true, file: 'skills/' },
      { name: 'tasks 目录结构', done: true, file: 'tasks/' },
      { name: 'ADR-001 技术栈', done: true, file: 'ADR-001' },
      { name: 'ADR-002 Agent-First架构', done: true, file: 'ADR-002' }
    ],
    acceptance: [
      'AGENTS.md 编写完成',
      'Skill 规范定义完成',
      'Task 规范定义完成',
      'ADR 规范完成',
      '团队评审通过'
    ],
    files: [
      'AGENTS.md',
      'ADR-001-技术栈选择.md',
      'ADR-002-Agent-First架构.md',
      'skills/*/SKILL.md',
      'tasks/create-customer.md'
    ],
    milestone: 'M0: Harness Ready'
  },
  {
    id: 'phase2',
    title: 'Phase 2: Generate Entity Agent',
    shortTitle: 'Generate Entity',
    week: '第3周',
    status: 'completed',
    progress: 100,
    description: '实现第一个 Agent Skill：generate-entity。通过 AI 生成 Customer.java Entity 类，验证 Task -> Skill -> 代码生成 -> 编译验证的完整闭环。',
    outputs: [
      { name: 'generate-entity Skill', done: true, file: 'generate-entity/SKILL.md' },
      { name: 'Customer.java', done: true, file: 'entity/Customer.java' }
    ],
    acceptance: [
      '输入 YAML 成功生成 Entity',
      '代码编译通过',
      'MVP 闭环验证成功'
    ],
    files: [
      'skills/generate-entity/SKILL.md',
      'entity/Customer.java',
      'mapper/CustomerMapper.java'
    ],
    milestone: 'M1: First Working Agent'
  },
  {
    id: 'phase3',
    title: 'Phase 3: Backend CRUD Agent',
    shortTitle: 'Backend CRUD',
    week: '第4-6周',
    status: 'completed',
    progress: 100,
    description: '实现完整后端 CRUD 生成能力：Entity、Mapper、Service、Controller。包含 MyBatis Plus 分页配置、跨域配置、健康检查接口。',
    outputs: [
      { name: 'generate-backend Skill', done: true, file: 'generate-backend/SKILL.md' },
      { name: 'Customer Entity', done: true, file: 'Customer.java' },
      { name: 'Customer Mapper', done: true, file: 'CustomerMapper.java' },
      { name: 'Customer Service', done: true, file: 'Service + Impl' },
      { name: 'Customer Controller', done: true, file: 'CustomerController.java' }
    ],
    acceptance: [
      '所有代码编译通过',
      'Controller 提供 /api/customer 接口',
      '支持 CRUD 操作',
      'JUnit 测试通过'
    ],
    files: [
      'entity/Customer.java',
      'mapper/CustomerMapper.java',
      'service/CustomerService.java',
      'service/impl/CustomerServiceImpl.java',
      'controller/CustomerController.java',
      'config/MyBatisPlusConfig.java'
    ],
    milestone: 'M2: Backend CRUD Agent'
  },
  {
    id: 'phase4',
    title: 'Phase 4: Frontend CRUD Agent',
    shortTitle: 'Frontend CRUD',
    week: '第4-6周',
    status: 'completed',
    progress: 100,
    description: '实现前端 CRUD 页面生成能力：列表页、编辑页、API 接口、路由配置、菜单配置。',
    outputs: [
      { name: 'generate-frontend Skill', done: true, file: 'generate-frontend/SKILL.md' },
      { name: 'List.vue', done: true, file: 'CustomerList.vue' },
      { name: 'API.ts', done: true, file: 'customer.ts' },
      { name: 'Router.ts', done: true, file: 'router/index.ts' }
    ],
    acceptance: [
      '页面可以正常显示',
      '列表页支持分页和搜索',
      '编辑页支持新增和修改',
      'API 调用正确'
    ],
    files: [
      'views/customer/CustomerList.vue',
      'api/customer.ts',
      'router/index.ts',
      'views/HomeView.vue'
    ],
    milestone: 'M3: Frontend CRUD Agent'
  },
  {
    id: 'phase5',
    title: 'Phase 5: Validation Agent',
    shortTitle: 'Validation',
    week: '第5-6周',
    status: 'completed',
    progress: 100,
    description: '实现自动验证能力：build-check Skill、test-check Skill、ui-check Skill。',
    outputs: [
      { name: 'build-check Skill', done: true, file: 'build-check/build-check.sh' },
      { name: 'test-check', done: true, file: 'CustomerControllerTest.java' },
      { name: 'ui-check Skill', done: true, file: 'ui-check/ui-check.sh' }
    ],
    acceptance: [
      'Agent 能够启动系统',
      '执行测试',
      '输出结果',
      '无需人工参与'
    ],
    files: [
      'skills/build-check/build-check.sh',
      'skills/ui-check/ui-check.sh',
      'test/CustomerControllerTest.java'
    ],
    milestone: 'M4: Validation Agent'
  },
  {
    id: 'phase6',
    title: 'Phase 6: Auto Fix Agent',
    shortTitle: 'Auto Fix',
    week: '第7周',
    status: 'completed',
    progress: 100,
    description: '实现反馈循环：自动发现错误 -> 分析错误 -> 修复错误 -> 重新验证。',
    outputs: [
      { name: 'Build Loop 设计', done: true, file: 'docs/architecture/' },
      { name: 'auto-fix Skill', done: true, file: 'auto-fix/auto-fix.sh' },
      { name: 'Agent Review 机制', done: true, file: 'AGENTS.md' }
    ],
    acceptance: [
      'Build Failed -> Agent 分析 -> 修复 -> Build Success',
      '修复策略覆盖常见错误',
      '不引入新错误'
    ],
    files: [
      'skills/auto-fix/auto-fix.sh',
      'skills/auto-fix/SKILL.md',
      'docs/architecture/end-to-end-workflow.md'
    ],
    milestone: 'M5: Feedback Loop'
  },
  {
    id: 'phase7',
    title: 'Phase 7: End-to-End Workflow',
    shortTitle: 'E2E Workflow',
    week: '第8-10周',
    status: 'completed',
    progress: 100,
    description: '完成完整 Agent-First 软件工程流程：Task -> Generate Backend -> Generate Frontend -> Build -> Test -> Fix -> Deliver。',
    outputs: [
      { name: 'E2E 工作流设计', done: true, file: 'end-to-end-workflow.md' },
      { name: '整体测试', done: true, file: 'run-workflow.sh' },
      { name: '项目验收', done: true },
      { name: '技术分享材料', done: true }
    ],
    acceptance: [
      '输入 Customer 自动完成全流程',
      '后端生成+前端生成+构建+测试+修复+交付',
      '可运行模块交付'
    ],
    files: [
      'run-workflow.sh',
      'end-to-end-workflow.md',
      'outputs/build-report.md',
      'outputs/ui-report.md'
    ],
    milestone: 'M6: Agent Native CRUD Generator'
  }
]

const selectedPhase = computed(() => phases[activeStepIndex.value])

const selectPhase = (index: number) => {
  activeStepIndex.value = index
}
</script>

<style scoped>
.phases-page {
  max-width: 1200px;
  margin: 0 auto;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: white;
  position: relative;
  overflow: hidden;
}

.stat-card.total {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card.completed {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.stat-card.milestones {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card.files {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  opacity: 0.9;
}

.stat-icon {
  opacity: 0.4;
}

.steps-card {
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  margin-bottom: 20px;
  padding: 12px 0;
}

.detail-card {
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.detail-title h2 {
  margin: 0;
  font-size: 20px;
  color: #1e293b;
}

.detail-week {
  color: #64748b;
  font-size: 14px;
}

.section-subtitle {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin: 24px 0 12px 0;
  padding-left: 10px;
  border-left: 4px solid #6366f1;
}

.phase-desc {
  color: #475569;
  line-height: 1.8;
  margin: 0 0 8px 0;
}

.file-link {
  color: #94a3b8;
  font-size: 12px;
  margin-left: 4px;
}

.acceptance-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.acceptance-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #334155;
}

.file-tree {
  background: #f8fafc;
  border-radius: 10px;
  padding: 12px;
}

.file-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 0;
  font-size: 13px;
  color: #475569;
  border-bottom: 1px dashed #e2e8f0;
}

.file-item:last-child {
  border-bottom: none;
}

.milestone-section {
  margin-top: 24px;
}

.milestone-card {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 12px;
  padding: 20px;
  text-align: center;
}

.milestone-name {
  font-weight: 600;
  font-size: 15px;
  color: #92400e;
  margin: 8px 0;
}

.phase-switcher {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
</style>
