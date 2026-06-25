package com.agentcrud.backend.controller;

import com.agentcrud.backend.ai.AgentResult;
import com.agentcrud.backend.ai.AgentService;
import com.agentcrud.backend.ai.AiService;
import com.agentcrud.backend.ai.ConnectionTestResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Agent API 控制器
 *
 * 提供 AI 驱动的代码生成接口
 * 前端通过此接口触发 Agent 工作流
 */
@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private static final Logger log = LoggerFactory.getLogger(AgentController.class);

    @Autowired
    private AgentService agentService;

    @Autowired
    private AiService aiService;

    /**
     * 触发 Agent 工作流 - 生成完整 CRUD 模块
     *
     * 请求示例:
     * POST /api/agent/generate
     * {
     *   "moduleName": "Customer",
     *   "fields": {
     *     "id": "Long",
     *     "name": "String",
     *     "phone": "String",
     *     "email": "String"
     *   }
     * }
     */
    @PostMapping("/generate")
    public Map<String, Object> generate(@RequestBody Map<String, Object> request) {
        String moduleName = (String) request.get("moduleName");
        @SuppressWarnings("unchecked")
        Map<String, String> fields = (Map<String, String>) request.get("fields");

        log.info("Agent generate request: module={}, fields={}", moduleName, fields);

        if (moduleName == null || moduleName.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "moduleName 不能为空");
            return error;
        }

        if (fields == null || fields.isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "fields 不能为空");
            return error;
        }

        AgentResult result = agentService.executeWorkflow(moduleName, fields);

        Map<String, Object> response = new HashMap<>();
        response.put("success", result.isSuccess());
        response.put("taskName", result.getTaskName());

        if (result.isSuccess()) {
            Map<String, String> code = new HashMap<>();
            code.put("entity", result.getEntityCode());
            code.put("mapper", result.getMapperCode());
            code.put("service", result.getServiceCode());
            code.put("serviceImpl", result.getServiceImplCode());
            code.put("controller", result.getControllerCode());
            code.put("frontendList", result.getFrontendListCode());
            code.put("frontendApi", result.getFrontendApiCode());
            response.put("code", code);
        } else {
            response.put("error", result.getErrorMessage());
            if (result.getFixResult() != null) {
                response.put("fixResult", result.getFixResult());
            }
        }

        return response;
    }

    /**
     * 检查 AI 服务状态
     */
    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> status = new HashMap<>();
        status.put("service", "agent-crud-ai");
        status.put("status", "UP");
        status.put("timestamp", System.currentTimeMillis());
        return status;
    }

    /**
     * 测试 AI 连接
     *
     * POST /api/agent/test-connection
     * {
     *   "provider": "openai",
     *   "model": "gpt-4o",
     *   "apiKey": "sk-xxx",
     *   "baseUrl": "https://api.openai.com"
     * }
     */
    @PostMapping("/test-connection")
    public Map<String, Object> testConnection(@RequestBody Map<String, String> request) {
        String provider = request.getOrDefault("provider", "openai");
        String model = request.getOrDefault("model", "gpt-4o");
        String apiKey = request.get("apiKey");
        String baseUrl = request.getOrDefault("baseUrl", "https://api.openai.com");

        log.info("Test connection request - provider: {}, model: {}", provider, model);

        Map<String, Object> response = new HashMap<>();

        if (apiKey == null || apiKey.isEmpty()) {
            response.put("success", false);
            response.put("message", "API Key 不能为空");
            return response;
        }

        ConnectionTestResult result = aiService.testConnection(provider, model, apiKey, baseUrl);

        response.put("success", result.isSuccess());
        response.put("provider", result.getProvider());
        response.put("model", result.getModel());
        response.put("httpCode", result.getHttpCode());
        response.put("message", result.getMessage());
        response.put("timestamp", System.currentTimeMillis());

        return response;
    }
}
