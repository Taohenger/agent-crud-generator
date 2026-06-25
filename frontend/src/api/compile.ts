/**
 * Agent-Native CRUD Generator
 * 
 * 项目级注释：AI驱动的全栈代码生成平台
 * 核心功能：自动化编译、错误处理和智能修复
 */

import api from './index'
import type { ApiResponse } from './index'

/**
 * 编译错误信息接口
 */
export interface ErrorInfo {
  location: string
  message: string
  type: string
  codeSnippet?: string
  suggestion?: string
  fixed?: boolean
}

/**
 * 编译警告信息接口
 */
export interface WarningInfo {
  location: string
  message: string
  level: string
}

/**
 * 编译结果接口
 */
export interface CompileResult {
  success: boolean
  taskId: string
  project: string
  compileType: string
  errors: ErrorInfo[]
  warnings: WarningInfo[]
  output: string
  duration: number
  errorCount: number
  warningCount: number
  aiSuggestion?: string
}

/**
 * 修复请求接口
 */
export interface FixRequest {
  project: string
  filePath: string
  errorType: string
  errorMessage: string
  lineNumber?: number
  codeSnippet?: string
}

/**
 * 修复结果接口
 */
export interface FixResult {
  success: boolean
  originalCode: string
  fixedCode: string
  explanation: string
  appliedChanges: string[]
  needsVerification: boolean
}

/**
 * 批量修复请求接口
 */
export interface BatchFixRequest {
  project: string
  errors: FixRequest[]
}

/**
 * 批量修复结果接口
 */
export interface BatchFixResult {
  success: boolean
  totalErrors: number
  successCount: number
  failCount: number
  results: FixResult[]
}

/**
 * 自动化修复结果接口
 */
export interface AutomateFixResult {
  success: boolean
  allFixed: boolean
  message: string
  foundErrors: number
  fixedCount: number
}

/**
 * 编译和自动修复 API
 */
export const compileApi = {
  /**
   * 执行编译
   * @param project 项目名称 (backend/frontend)
   * @param compileType 编译类型 (compile/test/build)
   */
  runCompile(project: string = 'backend', compileType: string = 'compile') {
    return api.post<ApiResponse<CompileResult>>('/compile/run', null, {
      params: { project, compileType }
    })
  },

  /**
   * 获取修复建议
   * @param errorType 错误类型
   * @param errorMessage 错误消息
   */
  getFixSuggestion(errorType: string, errorMessage: string) {
    return api.get<ApiResponse<string>>('/compile/suggestion', {
      params: { errorType, errorMessage }
    })
  },

  /**
   * 自动修复单个错误
   * @param request 修复请求
   */
  autoFix(request: FixRequest) {
    return api.post<ApiResponse<FixResult>>('/fix/auto', request)
  },

  /**
   * 批量修复错误
   * @param request 批量修复请求
   */
  batchFix(request: BatchFixRequest) {
    return api.post<ApiResponse<BatchFixResult>>('/fix/batch', request)
  },

  /**
   * 一键自动化修复
   * @param project 项目名称
   */
  automateFix(project: string = 'backend') {
    return api.post<ApiResponse<AutomateFixResult>>('/fix/automate', null, {
      params: { project }
    })
  }
}
