import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export interface AiConfig {
  id: string
  name: string
  provider: string
  model: string
  apiKey: string
  baseUrl: string
  temperature: number
  maxTokens: number
  createdAt: string
  lastTestedAt?: string
  lastTestResult?: 'success' | 'fail'
  lastTestMessage?: string
}

const STORAGE_KEY = 'agent-crud-ai-configs'
const ACTIVE_KEY = 'agent-crud-active-config-id'

function loadConfigs(): AiConfig[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? JSON.parse(raw) : []
  } catch {
    return []
  }
}

function saveConfigs(configs: AiConfig[]) {
  localStorage.setItem(STORAGE_KEY, JSON.stringify(configs))
}

function loadActiveId(): string {
  return localStorage.getItem(ACTIVE_KEY) || ''
}

function saveActiveId(id: string) {
  localStorage.setItem(ACTIVE_KEY, id)
}

export const useAiConfigStore = defineStore('aiConfig', () => {
  const configs = ref<AiConfig[]>(loadConfigs())
  const activeId = ref<string>(loadActiveId())

  const activeConfig = computed(() => {
    return configs.value.find(c => c.id === activeId.value) || configs.value[0] || null
  })

  function generateId(): string {
    return Date.now().toString(36) + Math.random().toString(36).substring(2, 8)
  }

  function addConfig(config: Omit<AiConfig, 'id' | 'createdAt'>): AiConfig {
    const newConfig: AiConfig = {
      ...config,
      id: generateId(),
      createdAt: new Date().toISOString()
    }
    configs.value.unshift(newConfig)
    saveConfigs(configs.value)
    if (!activeId.value) {
      activeId.value = newConfig.id
      saveActiveId(activeId.value)
    }
    return newConfig
  }

  function updateConfig(id: string, updates: Partial<AiConfig>) {
    const idx = configs.value.findIndex(c => c.id === id)
    if (idx !== -1) {
      configs.value[idx] = { ...configs.value[idx], ...updates }
      saveConfigs(configs.value)
    }
  }

  function removeConfig(id: string) {
    configs.value = configs.value.filter(c => c.id !== id)
    saveConfigs(configs.value)
    if (activeId.value === id) {
      activeId.value = configs.value[0]?.id || ''
      saveActiveId(activeId.value)
    }
  }

  function setActive(id: string) {
    activeId.value = id
    saveActiveId(activeId.value)
  }

  function updateTestResult(id: string, result: 'success' | 'fail', message: string) {
    const idx = configs.value.findIndex(c => c.id === id)
    if (idx !== -1) {
      configs.value[idx].lastTestedAt = new Date().toISOString()
      configs.value[idx].lastTestResult = result
      configs.value[idx].lastTestMessage = message
      saveConfigs(configs.value)
    }
  }

  return {
    configs,
    activeId,
    activeConfig,
    addConfig,
    updateConfig,
    removeConfig,
    setActive,
    updateTestResult
  }
})
