<template>
  <Layout>
    <div class="settings-page">
      <el-row :gutter="20">
        <el-col :span="14">
          <el-card class="form-card" shadow="never">
            <template #header>
              <div class="card-header">
                <div>
                  <h3 class="card-title">{{ isEditing ? '编辑配置' : '新建配置' }}</h3>
                  <span class="card-subtitle">配置 AI 提供商和模型参数</span>
                </div>
                <el-button v-if="isEditing" link @click="resetForm">取消编辑</el-button>
              </div>
            </template>

            <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
              <el-form-item label="配置名称" prop="name">
                <el-input v-model="form.name" placeholder="给配置起个名字，如 生产环境-OpenAI" size="large" />
              </el-form-item>

              <el-form-item label="AI 提供商" prop="provider">
                <el-select v-model="form.provider" placeholder="选择提供商" size="large" style="width: 100%" @change="onProviderChange">
                  <el-option v-for="p in providers" :key="p.value" :value="p.value">
                    <div style="display:flex;align-items:center;gap:10px">
                      <div class="provider-icon" :class="p.value">
                        <span>{{ p.label.charAt(0) }}</span>
                      </div>
                      <div>
                        <div style="font-weight:600;color:#1e293b">{{ p.label }}</div>
                        <div style="font-size:12px;color:#64748b">{{ p.desc }}</div>
                      </div>
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>

              <el-row :gutter="12">
                <el-col :span="12">
                  <el-form-item label="模型" prop="model">
                    <el-input v-model="form.model" placeholder="模型名称" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="Base URL" prop="baseUrl">
                    <el-input v-model="form.baseUrl" placeholder="API 地址" />
                  </el-form-item>
                </el-col>
              </el-row>

              <el-form-item label="API Key" prop="apiKey">
                <el-input v-model="form.apiKey" type="password" placeholder="输入 API Key" show-password />
              </el-form-item>

              <el-form-item label="Temperature">
                <el-slider v-model="form.temperature" :min="0" :max="2" :step="0.1" show-input />
              </el-form-item>

              <el-form-item label="Max Tokens">
                <el-input-number v-model="form.maxTokens" :min="256" :max="128000" :step="256" style="width: 100%" />
              </el-form-item>

              <el-form-item>
                <el-button type="primary" size="large" @click="saveConfig">
                  {{ isEditing ? '保存修改' : '保存配置' }}
                </el-button>
                <el-button size="large" :loading="testing" @click="testConnection">
                  <el-icon><Connection /></el-icon>
                  &nbsp;测试连接
                </el-button>
                <el-button v-if="isEditing" type="danger" size="large" @click="handleDelete">
                  删除
                </el-button>
              </el-form-item>
            </el-form>

            <el-alert
              v-if="testResult"
              :title="testResult.success ? '连接成功' : '连接失败'"
              :type="testResult.success ? 'success' : 'error'"
              :description="testResult.message"
              show-icon
              :closable="false"
              style="margin-top: 16px"
            />
          </el-card>
        </el-col>

        <el-col :span="10">
          <el-card class="list-card" shadow="never">
            <template #header>
              <div class="card-header">
                <div>
                  <h3 class="card-title">已保存的配置</h3>
                  <span class="card-subtitle">共 {{ store.configs.length }} 个配置</span>
                </div>
                <el-tag type="info" effect="light">{{ store.configs.length }}</el-tag>
              </div>
            </template>

            <div v-if="store.configs.length === 0" class="empty-state">
              <el-empty description="暂无配置" :image-size="60" />
            </div>

            <div v-else class="config-list">
              <div
                v-for="config in store.configs"
                :key="config.id"
                class="config-item"
                :class="{ active: config.id === store.activeId }"
                @click="loadConfig(config.id)"
              >
                <div class="config-item-header">
                  <div class="config-name-row">
                    <span class="config-name">{{ config.name }}</span>
                    <el-tag size="small" :type="config.lastTestResult === 'success' ? 'success' : 'info'" effect="light">
                      {{ config.provider }}
                    </el-tag>
                  </div>
                  <div
                    class="status-dot"
                    :class="config.lastTestResult === 'success' ? 'online' : 'offline'"
                  ></div>
                </div>
                <div class="config-item-meta">
                  <span class="config-model">{{ config.model }}</span>
                  <span class="config-date">{{ formatDate(config.createdAt) }}</span>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="active-section">
              <span class="active-label">当前激活</span>
              <div v-if="store.activeConfig" class="active-info">
                <el-tag type="success" effect="dark">{{ store.activeConfig.name }}</el-tag>
              </div>
              <span v-else class="no-active">未选择</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Connection } from '@element-plus/icons-vue'
import Layout from '@/components/Layout.vue'
import api from '@/api/index'
import { useAiConfigStore } from '@/stores/aiConfig'
import type { AiConfig } from '@/stores/aiConfig'

const store = useAiConfigStore()
const formRef = ref<FormInstance>()
const isEditing = ref(false)
const editingId = ref('')
const testing = ref(false)
const testResult = ref<any>(null)

const providers = [
  { value: 'openai', label: 'OpenAI', desc: 'GPT-4o / GPT-4 / GPT-3.5' },
  { value: 'claude', label: 'Claude', desc: 'claude-sonnet / opus / haiku' },
  { value: 'deepseek', label: 'DeepSeek', desc: 'deepseek-coder / deepseek-chat' },
  { value: 'zhipu', label: '智谱 GLM', desc: 'glm-4 / glm-4-flash' },
  { value: 'moonshot', label: 'Moonshot', desc: 'moonshot-v1-8k / v1-32k' }
]

const form = reactive({
  name: '',
  provider: 'openai',
  model: 'gpt-4o',
  apiKey: '',
  baseUrl: 'https://api.openai.com',
  temperature: 0.2,
  maxTokens: 4096
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
  provider: [{ required: true, message: '请选择提供商', trigger: 'change' }],
  model: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  apiKey: [{ required: true, message: '请输入 API Key', trigger: 'blur' }],
  baseUrl: [{ required: true, message: '请输入 Base URL', trigger: 'blur' }]
}

const providerDefaults: Record<string, { model: string; baseUrl: string }> = {
  openai: { model: 'gpt-4o', baseUrl: 'https://api.openai.com' },
  claude: { model: 'claude-sonnet-4-20250514', baseUrl: 'https://api.anthropic.com' },
  deepseek: { model: 'deepseek-coder', baseUrl: 'https://api.deepseek.com' },
  zhipu: { model: 'glm-4', baseUrl: 'https://open.bigmodel.cn/api/paas/v4' },
  moonshot: { model: 'moonshot-v1-8k', baseUrl: 'https://api.moonshot.cn/v1' }
}

const onProviderChange = (provider: string) => {
  const defaults = providerDefaults[provider]
  if (defaults) {
    form.model = defaults.model
    form.baseUrl = defaults.baseUrl
  }
}

const resetForm = () => {
  isEditing.value = false
  editingId.value = ''
  form.name = ''
  form.provider = 'openai'
  form.model = 'gpt-4o'
  form.apiKey = ''
  form.baseUrl = 'https://api.openai.com'
  form.temperature = 0.2
  form.maxTokens = 4096
  testResult.value = null
}

const loadConfig = (id: string) => {
  const config = store.configs.find(c => c.id === id)
  if (config) {
    isEditing.value = true
    editingId.value = id
    form.name = config.name
    form.provider = config.provider
    form.model = config.model
    form.apiKey = config.apiKey
    form.baseUrl = config.baseUrl
    form.temperature = config.temperature
    form.maxTokens = config.maxTokens
    testResult.value = null
    store.setActive(id)
  }
}

const saveConfig = async () => {
  if (!formRef.value) return
  await formRef.value.validate((valid) => {
    if (!valid) return

    if (isEditing.value && editingId.value) {
      store.updateConfig(editingId.value, {
        name: form.name,
        provider: form.provider,
        model: form.model,
        apiKey: form.apiKey,
        baseUrl: form.baseUrl,
        temperature: form.temperature,
        maxTokens: form.maxTokens
      })
      ElMessage.success('配置已更新')
    } else {
      const newConfig = store.addConfig({
        name: form.name,
        provider: form.provider,
        model: form.model,
        apiKey: form.apiKey,
        baseUrl: form.baseUrl,
        temperature: form.temperature,
        maxTokens: form.maxTokens
      })
      store.setActive(newConfig.id)
      isEditing.value = true
      editingId.value = newConfig.id
      ElMessage.success('配置已保存')
    }
  })
}

const testConnection = async () => {
  if (!form.apiKey) {
    ElMessage.warning('请先填写 API Key')
    return
  }

  testing.value = true
  testResult.value = null

  try {
    const res = await api.post('/agent/test-connection', {
      provider: form.provider,
      model: form.model,
      apiKey: form.apiKey,
      baseUrl: form.baseUrl
    })

    testResult.value = res.data

    const targetId = isEditing.value ? editingId.value : null
    if (targetId) {
      store.updateTestResult(
        targetId,
        res.data.success ? 'success' : 'fail',
        res.data.message
      )
    }

    if (res.data.success) {
      ElMessage.success('连接成功')
    } else {
      ElMessage.error('连接失败')
    }
  } catch (error: any) {
    testResult.value = {
      success: false,
      message: '请求失败，请检查后端服务是否启动'
    }
    ElMessage.error('测试请求失败')
  } finally {
    testing.value = false
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('确认删除此配置？', '提示', { type: 'warning' })
    store.removeConfig(editingId.value)
    resetForm()
    ElMessage.success('配置已删除')
  } catch {
    // 取消删除
  }
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  return d.toLocaleDateString() + ' ' + d.toLocaleTimeString().slice(0, 5)
}

onMounted(() => {
  if (store.activeConfig) {
    loadConfig(store.activeConfig.id)
  }
})
</script>

<style scoped>
.settings-page {
  max-width: 1200px;
  margin: 0 auto;
}

.form-card,
.list-card {
  border-radius: 12px;
  border: 1px solid #e2e8f0;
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

.provider-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: white;
  font-size: 14px;
}

.provider-icon.openai {
  background: linear-gradient(135deg, #10a37f 0%, #1a7f64 100%);
}

.provider-icon.claude {
  background: linear-gradient(135deg, #cc785c 0%, #a855f7 100%);
}

.provider-icon.deepseek {
  background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
}

.provider-icon.zhipu {
  background: linear-gradient(135deg, #3b82f6 0%, #1d4ed8 100%);
}

.provider-icon.moonshot {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.empty-state {
  padding: 40px 0;
}

.config-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  max-height: 420px;
  overflow-y: auto;
  padding-right: 4px;
}

.config-item {
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.config-item:hover {
  border-color: #6366f1;
  background: #f5f3ff;
}

.config-item.active {
  border-color: #6366f1;
  background: #eef2ff;
}

.config-item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.config-name-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.config-name {
  font-weight: 600;
  font-size: 14px;
  color: #1e293b;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.status-dot.online {
  background: #10b981;
  box-shadow: 0 0 8px rgba(16, 185, 129, 0.5);
}

.status-dot.offline {
  background: #94a3b8;
}

.config-item-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #64748b;
}

.active-section {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 4px;
}

.active-label {
  font-size: 14px;
  color: #475569;
  font-weight: 500;
}

.no-active {
  font-size: 13px;
  color: #94a3b8;
}
</style>
