<template>
  <Layout>
    <div class="agent-page">
      <el-row :gutter="20">
        <el-col :span="10">
          <el-card class="config-card" shadow="never">
            <template #header>
              <div class="card-header">
                <div>
                  <h3 class="card-title">模块定义</h3>
                  <span class="card-subtitle">输入模块信息和字段定义</span>
                </div>
                <el-tag
                  v-if="activeConfig"
                  :type="activeConfig.lastTestResult === 'success' ? 'success' : 'warning'"
                  size="small"
                  effect="light"
                >
                  {{ activeConfig.lastTestResult === 'success' ? 'AI 已连接' : '未验证' }}
                </el-tag>
              </div>
            </template>

            <el-alert
              v-if="!activeConfig"
              title="请先配置 AI 连接"
              type="warning"
              show-icon
              :closable="false"
              style="margin-bottom: 20px"
            >
              <template #default>
              <el-button type="primary" size="small" @click="$router.push('/settings')">前往配置</el-button>
              </template>
            </el-alert>

            <el-form :model="form" label-width="100px">
              <el-form-item label="模块名称">
                <el-input
                  v-model="form.moduleName"
                  placeholder="如 Customer, Order, Product"
                  size="large"
                />
              </el-form-item>

              <el-form-item label="字段列表">
                <div class="field-list">
                  <div
                    v-for="(field, index) in form.fields"
                    :key="index"
                    class="field-item"
                  >
                    <el-input
                      v-model="field.name"
                      placeholder="字段名"
                      class="field-name"
                      size="small"
                    />
                    <el-select
                      v-model="field.type"
                      placeholder="类型"
                      class="field-type"
                      size="small"
                    >
                      <el-option label="Long" value="Long" />
                      <el-option label="String" value="String" />
                      <el-option label="Integer" value="Integer" />
                      <el-option label="Double" value="Double" />
                      <el-option label="BigDecimal" value="BigDecimal" />
                      <el-option label="Boolean" value="Boolean" />
                      <el-option label="Date" value="Date" />
                      <el-option label="LocalDateTime" value="LocalDateTime" />
                    </el-select>
                    <el-button
                      type="danger"
                      text
                      size="small"
                      @click="removeField(index)"
                      :disabled="form.fields.length <= 1"
                    >
                      <el-icon><Delete /></el-icon>
                    </el-button>
                  </div>
                  <el-button type="primary" link @click="addField" class="add-field-btn">
                    <el-icon><Plus /></el-icon>
                    &nbsp;添加字段
                  </el-button>
                </div>
              </el-form-item>

              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  :loading="generating"
                  :disabled="!activeConfig"
                  @click="handleGenerate"
                  class="generate-btn"
                >
                  <el-icon v-if="!generating"><MagicStick /></el-icon>
                  &nbsp;{{ generating ? '生成中...' : 'AI 生成 CRUD 模块' }}
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>

        <el-col :span="14">
          <el-card class="result-card" shadow="never">
            <template #header>
              <div class="card-header">
                <div>
                  <h3 class="card-title">生成结果</h3>
                  <span class="card-subtitle">查看生成的代码文件</span>
                </div>
                <el-button
                  v-if="generateResult"
                  size="small"
                  @click="handleCopyAll"
                >
                  <el-icon><CopyDocument /></el-icon>
                  &nbsp;复制全部
                </el-button>
              </div>
            </template>

            <div v-if="!generateResult && !generateError" class="empty-state">
              <el-empty description="在左侧配置模块信息，点击生成按钮开始">
                <template #image>
                  <div class="empty-icon">
                    <el-icon :size="64" color="#cbd5e1"><MagicStick /></el-icon>
                  </div>
                </template>
              </el-empty>
            </div>

            <div v-else-if="generateError" class="error-state">
              <el-alert :title="generateError" type="error" show-icon :closable="false" />
            </div>

            <el-tabs v-else v-model="activeTab" class="result-tabs">
              <el-tab-pane label="Entity" name="entity">
                <pre class="code-block"><code>{{ generateResult.code?.entity }}</code></pre>
              </el-tab-pane>
              <el-tab-pane label="Mapper" name="mapper">
                <pre class="code-block"><code>{{ generateResult.code?.mapper }}</code></pre>
              </el-tab-pane>
              <el-tab-pane label="Service" name="service">
                <pre class="code-block"><code>{{ generateResult.code?.service }}</code></pre>
              </el-tab-pane>
              <el-tab-pane label="ServiceImpl" name="serviceImpl">
                <pre class="code-block"><code>{{ generateResult.code?.serviceImpl }}</code></pre>
              </el-tab-pane>
              <el-tab-pane label="Controller" name="controller">
                <pre class="code-block"><code>{{ generateResult.code?.controller }}</code></pre>
              </el-tab-pane>
              <el-tab-pane label="Vue 页面" name="frontendList">
                <pre class="code-block"><code>{{ generateResult.code?.frontendList }}</code></pre>
              </el-tab-pane>
              <el-tab-pane label="API 接口" name="frontendApi">
                <pre class="code-block"><code>{{ generateResult.code?.frontendApi }}</code></pre>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import {
  MagicStick,
  Delete,
  Plus,
  CopyDocument
} from '@element-plus/icons-vue'
import Layout from '@/components/Layout.vue'
import api from '@/api/index'
import { useAiConfigStore } from '@/stores/aiConfig'

const store = useAiConfigStore()
const activeConfig = computed(() => store.activeConfig)

const generating = ref(false)
const activeTab = ref('entity')
const generateResult = ref<any>(null)
const generateError = ref('')

const form = reactive({
  moduleName: '',
  fields: [
    { name: 'id', type: 'Long' },
    { name: 'name', type: 'String' }
  ] as { name: string; type: string }[]
})

const addField = () => {
  form.fields.push({ name: '', type: 'String' })
}

const removeField = (index: number) => {
  if (form.fields.length > 1) {
    form.fields.splice(index, 1)
  }
}

const handleGenerate = async () => {
  if (!form.moduleName) {
    ElMessage.warning('请输入模块名称')
    return
  }
  const validFields = form.fields.filter(f => f.name && f.type)
  if (validFields.length === 0) {
    ElMessage.warning('请至少添加一个有效字段')
    return
  }
  if (!activeConfig.value) {
    ElMessage.warning('请先在 AI 配置页面配置 API Key')
    return
  }

  generating.value = true
  generateResult.value = null
  generateError.value = ''

  try {
    const fields: Record<string, string> = {}
    validFields.forEach(f => {
      fields[f.name] = f.type
    })

    const res = await api.post('/agent/generate', {
      moduleName: form.moduleName,
      fields,
      aiConfig: {
        provider: activeConfig.value.provider,
        model: activeConfig.value.model,
        apiKey: activeConfig.value.apiKey,
        baseUrl: activeConfig.value.baseUrl
      }
    })

    if (res.data.success) {
      generateResult.value = res.data
      ElMessage.success('代码生成成功')
    } else {
      generateError.value = res.data.error || '生成失败'
      ElMessage.error('代码生成失败')
    }
  } catch (error: any) {
    generateError.value = error.message || '请求失败，请检查后端服务'
    ElMessage.error('请求失败')
  } finally {
    generating.value = false
  }
}

const handleCopyAll = () => {
  if (!generateResult.value?.code) return
  const code = generateResult.value.code
  const allCode = Object.entries(code)
    .map(([key, value]) => `// ===== ${key} =====\n${value}`)
    .join('\n\n')
  navigator.clipboard.writeText(allCode)
  ElMessage.success('已复制全部代码')
}
</script>

<style scoped>
.agent-page {
  max-width: 1400px;
  margin: 0 auto;
}

.config-card,
.result-card {
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.card-subtitle {
  font-size: 12px;
  color: #64748b;
  display: block;
  margin-top: 2px;
}

.field-list {
  width: 100%;
}

.field-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 10px;
}

.field-name {
  flex: 1;
}

.field-type {
  width: 140px;
}

.add-field-btn {
  margin-top: 4px;
}

.generate-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  font-weight: 500;
}

.empty-state {
  padding: 60px 0;
}

.empty-icon {
  margin-bottom: 16px;
}

.error-state {
  margin-top: 20px;
}

.result-tabs {
  margin-top: -10px;
}

.code-block {
  background: #0f172a;
  color: #e2e8f0;
  padding: 20px;
  border-radius: 8px;
  overflow-x: auto;
  font-size: 13px;
  line-height: 1.6;
  max-height: 520px;
  overflow-y: auto;
  margin: 0;
  font-family: 'JetBrains Mono', 'Fira Code', Consolas, monospace;
}

.code-block code {
  font-family: inherit;
}
</style>
